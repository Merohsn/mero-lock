package app.mero.lock

import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = Prefs(this)
        ThemeManager.apply(this)
        super.onCreate(savedInstanceState)

        val root = Ui.column(this)
        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
        val pad = Ui.dp(this, 24)
        root.setPadding(pad, pad, pad, pad)

        root.addView(Ui.title(this, getString(R.string.settings)))

        root.addView(Ui.heading(this, getString(R.string.theme)))
        val themes = RadioGroup(this).apply { orientation = RadioGroup.VERTICAL }
        listOf(
            R.string.theme_system,
            R.string.theme_light,
            R.string.theme_dark,
            R.string.theme_amoled,
        ).forEachIndexed { index, label ->
            val radio = RadioButton(this).apply {
                id = View.generateViewId()
                text = getString(label)
                setTypeface(Typeface.create("sans-serif", Typeface.BOLD))
                isChecked = prefs.themeMode == index
            }
            themes.addView(radio)
            radio.setOnCheckedChangeListener { _, checked ->
                if (checked) {
                    prefs.themeMode = index
                    ThemeManager.applyNightMode(prefs)
                    recreate()
                }
            }
        }
        root.addView(Ui.card(this, themes))

        root.addView(Ui.heading(this, getString(R.string.accent)))
        root.addView(accentGrid())

        root.addView(Ui.heading(this, getString(R.string.locking)))
        root.addView(accessibilityCard())

        root.addView(Ui.heading(this, getString(R.string.bubble)))
        val bubbleCard = Ui.column(this)
        bubbleCard.addView(Switch(this).apply {
            text = getString(R.string.bubble_switch)
            setTypeface(Typeface.create("sans-serif", Typeface.BOLD))
            isChecked = prefs.bubbleEnabled
            setOnCheckedChangeListener { _, checked ->
                prefs.bubbleEnabled = checked
                BubbleService.setRunning(this@SettingsActivity, checked)
            }
        })
        bubbleCard.addView(slider(R.string.bubble_size, 36, 88, prefs.bubbleSizeDp) { size ->
            prefs.bubbleSizeDp = size
            restartBubble()
        })
        bubbleCard.addView(slider(R.string.bubble_opacity, 20, 100, prefs.bubbleOpacity) { opacity ->
            prefs.bubbleOpacity = opacity
            restartBubble()
        })
        bubbleCard.addView(slider(R.string.bubble_confirm, 0, 1500, prefs.confirmDelayMs) { delay ->
            prefs.confirmDelayMs = delay
        })
        root.addView(Ui.card(this, bubbleCard))

        root.addView(Ui.heading(this, getString(R.string.about)))
        val about = Ui.column(this)
        about.addView(Ui.body(this, getString(R.string.developer)))
        about.addView(Ui.body(this, getString(R.string.contact_email)).apply {
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:amrhassan23@yahoo.com")))
            }
        })
        about.addView(Ui.body(this, getString(R.string.contact_handle)))
        root.addView(Ui.card(this, about))

        root.addView(Ui.heading(this, getString(R.string.turn_off_all)))
        val offCard = Ui.column(this)
        offCard.addView(Ui.body(this, getString(R.string.turn_off_all_why)))
        offCard.addView(Button(this).apply {
            text = getString(R.string.turn_off_all)
            setOnClickListener {
                BubbleService.setRunning(this@SettingsActivity, false)
                LockAccessibilityService.shutdown()
                prefs.clearAll()
                Toast.makeText(this@SettingsActivity, R.string.turned_off, Toast.LENGTH_LONG).show()
                finish()
            }
        })
        root.addView(Ui.card(this, offCard))
    }

    private fun accessibilityCard(): LinearLayout {
        val card = Ui.column(this)
        val on = LockAccessibilityService.isEnabled(this)
        card.addView(Ui.body(this, getString(if (on) R.string.accessibility_on else R.string.accessibility_off)))
        card.addView(Ui.body(this, getString(R.string.accessibility_why)))
        if (!on) {
            card.addView(Ui.body(this, getString(R.string.samsung_steps)))
            card.addView(Button(this).apply {
                text = getString(R.string.open_app_info)
                setOnClickListener { startActivity(Locker.appInfoIntent(this@SettingsActivity)) }
            })
        }
        card.addView(Button(this).apply {
            text = getString(R.string.open_accessibility)
            setOnClickListener { startActivity(Locker.accessibilityIntent()) }
        })
        if (!Locker.isDeviceSecure(this)) {
            card.addView(Ui.body(this, getString(R.string.no_secure_lock)))
            card.addView(Button(this).apply {
                text = getString(R.string.open_screen_lock)
                setOnClickListener { startActivity(Locker.screenLockIntent()) }
            })
        }
        return card
    }

    private fun restartBubble() {
        if (!prefs.bubbleEnabled) return
        BubbleService.setRunning(this, false)
        BubbleService.setRunning(this, true)
    }

    private fun accentGrid(): GridLayout {
        val grid = GridLayout(this).apply { columnCount = 6 }
        Palette.colors.forEachIndexed { index, color ->
            grid.addView(View(this).apply {
                val size = Ui.dp(this@SettingsActivity, 40)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = size
                    height = size
                    setMargins(
                        Ui.dp(this@SettingsActivity, 6), Ui.dp(this@SettingsActivity, 6),
                        Ui.dp(this@SettingsActivity, 6), Ui.dp(this@SettingsActivity, 6),
                    )
                }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                    if (index == prefs.accentIndex) {
                        setStroke(
                            Ui.dp(this@SettingsActivity, 4),
                            Ui.attrColor(this@SettingsActivity, android.R.attr.textColorPrimary),
                        )
                    }
                }
                setOnClickListener {
                    prefs.accentIndex = index
                    recreate()
                }
            })
        }
        return grid
    }

    private fun slider(labelRes: Int, min: Int, max: Int, value: Int, onChange: (Int) -> Unit): LinearLayout {
        val row = Ui.column(this)
        val label = Ui.body(this, "")
        fun paint(v: Int) {
            label.text = when (labelRes) {
                R.string.bubble_size -> getString(R.string.bubble_size_value, v)
                R.string.bubble_opacity -> getString(R.string.bubble_opacity_value, v)
                else -> getString(R.string.bubble_confirm_value, v)
            }
        }
        paint(value)
        row.addView(label)
        row.addView(SeekBar(this).apply {
            this.max = max - min
            progress = value - min
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val v = progress + min
                    paint(v)
                    if (fromUser) onChange(v)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        })
        return row
    }
}
