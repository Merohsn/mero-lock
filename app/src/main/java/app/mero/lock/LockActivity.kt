package app.mero.lock

import android.app.Activity
import android.os.Bundle

/**
 * What the home screen icon opens: nothing on screen, just a lock. The activity is transparent,
 * locks the screen and finishes, so tapping the icon is a one-tap lock. The settings live behind a
 * long press on the icon and behind the bubble notification.
 */
class LockActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        if (!prefs.seenIntro) {
            // First run: show the screen with the administrator state and the lock guidance once,
            // so he is never left guessing why a tap did nothing.
            prefs.seenIntro = true
            startActivity(android.content.Intent(this, MainActivity::class.java))
            finish()
            return
        }
        if (Locker.lock(this)) {
            finish()
            return
        }
        // The administrator is not on yet, so the first tap has to explain itself.
        startActivity(Locker.adminIntent(this))
        finish()
    }
}
