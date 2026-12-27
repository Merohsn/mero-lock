package app.mero.lock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Settings

/** Brings the bubble back when the phone is unlocked again, if it is switched on. */
class ScreenReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_USER_PRESENT) return
        val prefs = Prefs(context)
        if (prefs.bubbleEnabled && Settings.canDrawOverlays(context)) {
            BubbleService.setRunning(context, true)
        }
    }
}
