package app.mero.lock

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.app.KeyguardManager
import android.content.Intent

object Locker {
    private fun dpm(context: Context): DevicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

    private fun component(context: Context): ComponentName =
        ComponentName(context.applicationContext, LockAdminReceiver::class.java)

    fun isAdminActive(context: Context): Boolean =
        runCatching { dpm(context).isAdminActive(component(context)) }.getOrDefault(false)

    /** Which route a lock would take right now. */
    enum class Path { ACCESSIBILITY, ADMIN, NONE }

    fun path(context: Context): Path = when {
        LockAccessibilityService.isEnabled(context) -> Path.ACCESSIBILITY
        isAdminActive(context) -> Path.ADMIN
        else -> Path.NONE
    }

    /**
     * Locks the screen. Accessibility is the default route because it does exactly what the power
     * button does, so his fingerprint keeps working. The administrator is only a fallback, and it is
     * honest about the cost: the phone will ask for the PIN, not the fingerprint.
     */
    fun lock(context: Context): Boolean {
        if (LockAccessibilityService.lockScreen()) return true
        if (!isAdminActive(context)) return false
        return runCatching {
            dpm(context).lockNow()
            true
        }.getOrDefault(false)
    }

    /** True when the phone has a PIN, pattern or password, which fingerprint unlock needs. */
    fun isDeviceSecure(context: Context): Boolean {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        return keyguard.isDeviceSecure
    }

    /** The system screen where he grants the device administrator, in the system's own words. */
    fun adminIntent(context: Context): Intent =
        Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
            .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, component(context))
            .putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                context.getString(R.string.admin_explanation),
            )
}
