package app.mero.lock

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate

object ThemeManager {
    private fun isSystemDark(context: Context): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    /**
     * Applies the chosen accent and theme. The styles are generated at build time, one per accent
     * per mode, so the whole surface takes the accent instead of a few tinted buttons.
     */
    fun apply(activity: Activity) {
        val prefs = Prefs(activity)
        val mode = when (prefs.themeMode) {
            1 -> "Light"
            2 -> "Dark"
            3 -> "Amoled"
            else -> if (isSystemDark(activity)) "Dark" else "Light"
        }
        val accent = prefs.accentIndex.coerceIn(0, Palette.colors.size - 1)
        val name = "Theme.MeroLock.$mode.A$accent"
        val id = activity.resources.getIdentifier(name, "style", activity.packageName)
        activity.setTheme(if (id != 0) id else R.style.Theme_MeroLock_Light)
    }

    /** Keeps the system night mode in step with the choice, so system dialogs match. */
    fun applyNightMode(prefs: Prefs) {
        when (prefs.themeMode) {
            1 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            2, 3 -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            else -> AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
        }
    }
}
