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

    /**
     * Locks the screen through the device administrator. Returns false when the admin is not on.
     *
     * With "require unlock every time" on, the strong-auth timeout is set to zero first, which tells
     * the phone to stop trusting Smart Lock and any earlier authentication the moment it locks, so
     * coming back in asks for the fingerprint or PIN instead of a swipe.
     */
    fun lock(context: Context): Boolean {
        if (!isAdminActive(context)) return false
        val requireAuth = Prefs(context).requireAuth
        return runCatching {
            val manager = dpm(context)
            if (requireAuth) {
                manager.setRequiredStrongAuthTimeout(component(context), 0L)
            }
            manager.lockNow()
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
