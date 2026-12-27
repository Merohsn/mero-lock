package app.mero.lock

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent

/**
 * The default way Mero Lock turns the screen off: the same action the power button uses, through
 * accessibility. Because it is not the device administrator, the phone keeps trusting his fingerprint
 * and he can unlock the way he always does. It does nothing else at all.
 */
class LockAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        private var instance: LockAccessibilityService? = null

        fun lockScreen(): Boolean {
            val service = instance ?: return false
            return runCatching { service.performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN) }.getOrDefault(false)
        }

        /** Turns the service off again, so a reinstall or uninstall is never blocked by us. */
        fun shutdown() {
            val service = instance ?: return
            runCatching { service.disableSelf() }
            instance = null
        }

        /** Whether he has switched the service on in the phone's accessibility settings. */
        fun isEnabled(context: Context): Boolean {
            val expected = ComponentName(context, LockAccessibilityService::class.java)
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ) ?: return false
            val splitter = TextUtils.SimpleStringSplitter(':')
            splitter.setString(enabled)
            while (splitter.hasNext()) {
                val name = ComponentName.unflattenFromString(splitter.next())
                if (name != null && name == expected) return true
            }
            return false
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit
}
