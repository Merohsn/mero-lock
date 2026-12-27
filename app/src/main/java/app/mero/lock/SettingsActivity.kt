package app.mero.lock

import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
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
        val labels = listOf(
            R.string.theme_system,
            R.string.theme_light,
            R.string.theme_dark,
            R.string.theme_amoled,
        )
        labels.forEachIndexed { index, label ->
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
        val lockCard = Ui.column(this)
        val accessibilityOn = LockAccessibilityService.isEnabled(this)
        lockCard.addView(Ui.body(this, getString(
            if (accessibilityOn) R.string.accessibility_on else R.string.accessibility_off,
        )))
        lockCard.addView(Ui.body(this, getString(R.string.accessibility_why)))
        lockCard.addView(android.widget.Button(this).apply {
            text = getString(R.string.open_accessibility)
            setOnClickListener {
                startActivity(Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })
        root.addView(Ui.card(this, lockCard))

        val adminCard = Ui.column(this)
        adminCard.addView(Ui.body(this, getString(
            if (Locker.isAdminActive(this)) R.string.admin_fallback_on else R.string.admin_fallback_off,
        )))
        adminCard.addView(Ui.body(this, getString(R.string.admin_fallback_why)))
        adminCard.addView(android.widget.Button(this).apply {
            text = getString(if (Locker.isAdminActive(this@SettingsActivity)) R.string.admin_manage else R.string.admin_enable)
            setOnClickListener {
                if (Locker.isAdminActive(this@SettingsActivity)) {
                    startActivity(Intent(android.provider.Settings.ACTION_SECURITY_SETTINGS))
                } else {
                    startActivity(Locker.adminIntent(this@SettingsActivity))
                }
            }
        })
        root.addView(Ui.card(this, adminCard))

        root.addView(Ui.heading(this, getString(R.string.bubble)))
        val bubbleSwitch = Switch(this).apply {
            text = getString(R.string.bubble_switch)
            isChecked = prefs.bubbleEnabled
            setTypeface(Typeface.create("sans-serif", Typeface.BOLD))
            setOnCheckedChangeListener { _, checked ->
                prefs.bubbleEnabled = checked
                BubbleService.setRunning(this@SettingsActivity, checked)
            }
        }
        val bubbleCard = Ui.column(this)
        bubbleCard.addView(bubbleSwitch)
        bubbleCard.addView(slider(R.string.bubble_size, 36, 88, prefs.bubbleSizeDp) { size ->
            prefs.bubbleSizeDp = size
            restartBubble()
        })
        bubbleCard.addView(slider(R.string.bubble_opacity, 20, 100, prefs.bubbleOpacity) { opacity ->
            prefs.bubbleOpacity = opacity
            restartBubble()
        })
        bubbleCard.addView(slider(R.string.bubble_confirm, 0, 1500, prefs.confirmDelayMs) {
            prefs.confirmDelayMs = it
        })
        root.addView(Ui.card(this, bubbleCard))

        root.addView(Ui.heading(this, getString(R.string.about)))
        val about = Ui.column(this)
        about.addView(Ui.body(this, getString(R.string.developer)))
        val email = Ui.body(this, getString(R.string.contact_email)).apply {
            setOnClickListener {
                startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:amrhassan23@yahoo.com")))
            }
        }
        about.addView(email)
        about.addView(Ui.body(this, getString(R.string.contact_handle)))
        root.addView(Ui.card(this, about))
    }

    private fun restartBubble() {
        if (!prefs.bubbleEnabled) return
        BubbleService.setRunning(this, false)
        BubbleService.setRunning(this, true)
    }

    private fun accentGrid(): GridLayout {
        val grid = GridLayout(this).apply { columnCount = 6 }
        Palette.colors.forEachIndexed { index, color ->
            val swatch = View(this).apply {
                val size = Ui.dp(this@SettingsActivity, 40)
                layoutParams = GridLayout.LayoutParams().apply {
                    width = size
                    height = size
                    setMargins(Ui.dp(this@SettingsActivity, 6), Ui.dp(this@SettingsActivity, 6), Ui.dp(this@SettingsActivity, 6), Ui.dp(this@SettingsActivity, 6))
                }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(color)
                    if (index == prefs.accentIndex) {
                        setStroke(Ui.dp(this@SettingsActivity, 4), Ui.attrColor(this@SettingsActivity, android.R.attr.textColorPrimary))
                    }
                }
                setOnClickListener {
                    prefs.accentIndex = index
                    recreate()
                }
            }
            grid.addView(swatch)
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
        val bar = SeekBar(this).apply {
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
        }
        row.addView(bar)
        return row
    }
}
