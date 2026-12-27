package app.mero.lock

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView

/**
 * The floating bubble. It lives over other apps, drags anywhere, and locks the screen on a tap.
 * It hides itself while the screen is off or locked and while a call is in progress.
 */
class BubbleService : Service() {

    companion object {
        const val ACTION_START = "app.mero.lock.START_BUBBLE"
        const val ACTION_STOP = "app.mero.lock.STOP_BUBBLE"
        private const val CHANNEL = "bubble"
        private const val NOTIFICATION_ID = 41

        fun setRunning(context: Context, running: Boolean) {
            val intent = Intent(context, BubbleService::class.java)
                .setAction(if (running) ACTION_START else ACTION_STOP)
            if (running) context.startForegroundService(intent) else context.stopService(intent)
        }
    }

    private lateinit var windowManager: WindowManager
    private var bubble: FrameLayout? = null
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var prefs: Prefs
    private val handler = Handler(Looper.getMainLooper())
    private var hiddenForCall = false

    private val watchVisibility = object : Runnable {
        override fun run() {
            updateVisibility()
            handler.postDelayed(this, 2000)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startForeground(NOTIFICATION_ID, notification())
        if (Settings.canDrawOverlays(this)) {
            show()
        } else {
            stopSelf()
            return
        }
        handler.post(watchVisibility)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (bubble == null && Settings.canDrawOverlays(this)) show()
        return START_STICKY
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        bubble?.let { runCatching { windowManager.removeView(it) } }
        bubble = null
        super.onDestroy()
    }

    private fun notification(): Notification {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL,
                getString(R.string.bubble_channel),
                NotificationManager.IMPORTANCE_MIN,
            )
            manager.createNotificationChannel(channel)
        }
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val settings = PendingIntent.getActivity(
            this,
            1,
            Intent(this, SettingsActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_lock_tile)
            .setContentTitle(getString(R.string.bubble_running))
            .setContentIntent(open)
            .addAction(0, getString(R.string.settings), settings)
            .setOngoing(true)
            .build()
    }

    private fun accent(): Int = Palette.color(prefs.accentIndex)

    private fun show() {
        val size = Ui.dp(this, prefs.bubbleSizeDp)
        val glyph = ImageView(this).apply {
            setImageResource(R.drawable.ic_lock_tile)
            layoutParams = FrameLayout.LayoutParams(size / 2, size / 2, Gravity.CENTER)
        }
        val view = FrameLayout(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(accent())
            }
            alpha = prefs.bubbleOpacity / 100f
            addView(glyph)
        }
        params = WindowManager.LayoutParams(
            size,
            size,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = resources.displayMetrics.widthPixels - size - Ui.dp(this@BubbleService, 12)
            y = resources.displayMetrics.heightPixels / 2
        }
        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false
        view.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x
                    startY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (kotlin.math.abs(dx) > Ui.dp(this, 6) || kotlin.math.abs(dy) > Ui.dp(this, 6)) {
                        moved = true
                    }
                    params.x = startX + dx
                    params.y = startY + dy
                    runCatching { windowManager.updateViewLayout(view, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) tap(view)
                    true
                }
                else -> false
            }
        }
        runCatching { windowManager.addView(view, params) }
        bubble = view
    }

    private fun tap(view: View) {
        val delay = prefs.confirmDelayMs
        if (delay <= 0) {
            Locker.lock(this)
            return
        }
        // A short confirm: the bubble pulses so an accidental tap can be let go, then the screen locks.
        view.animate().scaleX(0.85f).scaleY(0.85f).setDuration(120).withEndAction {
            view.animate().scaleX(1f).scaleY(1f).setDuration(delay.toLong()).withEndAction {
                Locker.lock(this)
            }.start()
        }.start()
    }

    private fun updateVisibility() {
        val keyguard = getSystemService(KeyguardManager::class.java)
        val audio = getSystemService(AudioManager::class.java)
        val inCall = audio.mode == AudioManager.MODE_IN_CALL ||
            audio.mode == AudioManager.MODE_IN_COMMUNICATION
        val locked = keyguard?.isKeyguardLocked == true
        val shouldHide = inCall || locked
        val view = bubble ?: return
        val wanted = if (shouldHide) View.GONE else View.VISIBLE
        if (view.visibility != wanted) view.visibility = wanted
        hiddenForCall = shouldHide
    }
}
