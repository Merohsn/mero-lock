package app.mero.lock

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var status: TextView
    private lateinit var adminButton: Button
    private lateinit var bubbleSwitch: Switch
    private lateinit var overlayHint: TextView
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
        adminButton = Button(this)
        val adminCard = Ui.column(this)
        adminCard.addView(status)
        adminCard.addView(adminButton)
        root.addView(Ui.card(this, adminCard))

        val lockButton = Button(this).apply {
            text = getString(R.string.lock_now)
            setOnClickListener { lockNow() }
        }
        root.addView(lockButton, LinearLayout.LayoutParams(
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
        overlayHint = Ui.body(this, getString(R.string.overlay_needed))
        bubbleCard.addView(overlayHint)
        root.addView(Ui.card(this, bubbleCard))

        val pathCard = Ui.column(this)
        pathCard.addView(Ui.body(this, getString(
            when (Locker.path(this)) {
                Locker.Path.ACCESSIBILITY -> R.string.path_accessibility
                Locker.Path.ADMIN -> R.string.path_admin
                else -> R.string.path_none
            },
        )))
        pathCard.addView(Button(this).apply {
            text = getString(R.string.open_accessibility)
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })
        root.addView(Ui.card(this, pathCard))

        if (!Locker.isDeviceSecure(this)) {
            val secureCard = Ui.column(this)
            secureCard.addView(Ui.body(this, getString(R.string.no_secure_lock)))
            secureCard.addView(Button(this).apply {
                text = getString(R.string.open_screen_lock)
                setOnClickListener {
                    startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
                }
            })
            root.addView(Ui.card(this, secureCard))
        }

        val settingsButton = Button(this).apply {
            text = getString(R.string.settings)
            setOnClickListener {
                startActivity(Intent(this@MainActivity, SettingsActivity::class.java))
            }
        }
        root.addView(settingsButton, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
        ).apply { topMargin = Ui.dp(this@MainActivity, 16) })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val admin = Locker.isAdminActive(this)
        status.text = getString(
            if (admin) R.string.admin_on else R.string.admin_off,
        )
        adminButton.text = getString(if (admin) R.string.admin_manage else R.string.admin_enable)
        adminButton.setOnClickListener {
            if (admin) {
                startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS))
            } else {
                startActivity(Locker.adminIntent(this))
            }
        }
        val canOverlay = Settings.canDrawOverlays(this)
        overlayHint.visibility = if (prefs.bubbleEnabled && !canOverlay) View.VISIBLE else View.GONE
        overlayHint.setOnClickListener {
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
            )
        }
        bubbleSwitch.isChecked = prefs.bubbleEnabled
    }

    private fun setBubble(enabled: Boolean) {
        if (enabled && !Settings.canDrawOverlays(this)) {
            startActivity(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
            )
            prefs.bubbleEnabled = false
            bubbleSwitch.isChecked = false
            return
        }
        prefs.bubbleEnabled = enabled
        BubbleService.setRunning(this, enabled)
        refresh()
    }

    private fun lockNow() {
        if (!Locker.lock(this)) {
            startActivity(Locker.adminIntent(this))
        }
    }
}
