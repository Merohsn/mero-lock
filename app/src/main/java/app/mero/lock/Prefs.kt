package app.mero.lock

import android.content.Context
import android.content.SharedPreferences

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.applicationContext.getSharedPreferences("mero_lock", Context.MODE_PRIVATE)

    var bubbleEnabled: Boolean
        get() = sp.getBoolean("bubble_enabled", false)
        set(value) = sp.edit().putBoolean("bubble_enabled", value).apply()

    var bubbleSizeDp: Int
        get() = sp.getInt("bubble_size", 56)
        set(value) = sp.edit().putInt("bubble_size", value).apply()

    var bubbleOpacity: Int
        get() = sp.getInt("bubble_opacity", 90)
        set(value) = sp.edit().putInt("bubble_opacity", value).apply()

    var confirmDelayMs: Int
        get() = sp.getInt("confirm_delay", 0)
        set(value) = sp.edit().putInt("confirm_delay", value).apply()

    /** On by default: every lock asks for the fingerprint or PIN again. */
    var requireAuth: Boolean
        get() = sp.getBoolean("require_auth", true)
        set(value) = sp.edit().putBoolean("require_auth", value).apply()

    /** Set once the app has shown its first-run guidance. */
    var seenIntro: Boolean
        get() = sp.getBoolean("seen_intro", false)
        set(value) = sp.edit().putBoolean("seen_intro", value).apply()

    var accentIndex: Int
        get() = sp.getInt("accent", 0)
        set(value) = sp.edit().putInt("accent", value).apply()

    /** Puts the app back to a fresh state, so nothing of ours survives in the phone. */
    fun clearAll() {
        sp.edit().clear().apply()
    }

    /** 0 follows the system, 1 light, 2 dark, 3 AMOLED. */
    var themeMode: Int
        get() = sp.getInt("theme_mode", 0)
        set(value) = sp.edit().putInt("theme_mode", value).apply()
}
