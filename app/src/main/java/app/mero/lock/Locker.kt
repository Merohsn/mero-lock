package app.mero.lock

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

object Locker {
    private fun dpm(context: Context): DevicePolicyManager =
        context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager

    private fun component(context: Context): ComponentName =
        ComponentName(context.applicationContext, LockAdminReceiver::class.java)

    fun isAdminActive(context: Context): Boolean =
        runCatching { dpm(context).isAdminActive(component(context)) }.getOrDefault(false)

    /** Locks the screen through the device administrator. Returns false when the admin is not on. */
    fun lock(context: Context): Boolean {
        if (!isAdminActive(context)) return false
        return runCatching {
            dpm(context).lockNow()
            true
        }.getOrDefault(false)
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
