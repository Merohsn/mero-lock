package app.mero.lock

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var status: TextView
    private lateinit var bubbleSwitch: Switch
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

        root.addView(Ui.title(this, getString(R.string.app_name)))
        root.addView(Ui.body(this, getString(R.string.tagline)))

        status = Ui.body(this, "")
        val statusCard = Ui.column(this)
        statusCard.addView(status)
        statusCard.addView(Ui.body(this, getString(R.string.samsung_steps)))
        statusCard.addView(Button(this).apply {
            text = getString(R.string.open_app_info)
            setOnClickListener { startActivity(Locker.appInfoIntent(this@MainActivity)) }
        })
        statusCard.addView(Button(this).apply {
            text = getString(R.string.open_accessibility)
            setOnClickListener { startActivity(Locker.accessibilityIntent()) }
        })
        root.addView(Ui.card(this, statusCard))

        root.addView(Button(this).apply {
            text = getString(R.string.lock_now)
            setOnClickListener {
                if (!Locker.lock(this@MainActivity)) {
                    status.text = getString(R.string.accessibility_off)
                }
            }
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { topMargin = Ui.dp(this@MainActivity, 16) })

        bubbleSwitch = Switch(this).apply {
            text = getString(R.string.bubble_switch)
            isChecked = prefs.bubbleEnabled
            setOnCheckedChangeListener { _, checked -> setBubble(checked) }
        }
        val bubbleCard = Ui.column(this)
        bubbleCard.addView(bubbleSwitch)
        root.addView(Ui.card(this, bubbleCard))

        root.addView(Button(this).apply {
            text = getString(R.string.settings)
            setOnClickListener {
                startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
            }
        }, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { topMargin = Ui.dp(this@MainActivity, 16) })
    }

    override fun onResume() {
        super.onResume()
        status.text = getString(
            if (Locker.isReady(this)) R.string.path_accessibility else R.string.path_none,
        )
        bubbleSwitch.isChecked = prefs.bubbleEnabled
    }

    private fun setBubble(enabled: Boolean) {
        if (enabled && !android.provider.Settings.canDrawOverlays(this)) {
            startActivity(
                Intent(
                    android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    android.net.Uri.parse("package:$packageName"),
                ),
            )
            prefs.bubbleEnabled = false
            bubbleSwitch.isChecked = false
            return
        }
        prefs.bubbleEnabled = enabled
        BubbleService.setRunning(this, enabled)
    }
}
