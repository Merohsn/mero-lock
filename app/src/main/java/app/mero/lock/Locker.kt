package app.mero.lock

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings

/**
 * Locking has one route: the accessibility service, which performs the same action the power button
 * does. There is deliberately no device administrator here, so Mero Lock can never hold the app on
 * the phone or stand between him and an uninstall.
 */
object Locker {

    fun isReady(context: Context): Boolean = LockAccessibilityService.isEnabled(context)

    /** Locks the screen. Returns false when accessibility is not on, so the caller can say so. */
    fun lock(context: Context): Boolean = LockAccessibilityService.lockScreen()

    /** True when the phone has a PIN, pattern or password, which fingerprint unlock needs. */
    fun isDeviceSecure(context: Context): Boolean {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        return keyguard.isDeviceSecure
    }

    fun accessibilityIntent(): Intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)

    fun appInfoIntent(context: Context): Intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        android.net.Uri.parse("package:${context.packageName}"),
    )

    fun screenLockIntent(): Intent = Intent(Settings.ACTION_SECURITY_SETTINGS)
}
