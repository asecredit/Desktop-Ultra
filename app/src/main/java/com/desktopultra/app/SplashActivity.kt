package com.desktopultra.app

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Animated launch screen, 2027 edition.
 *
 * The old logo + rotating ring is replaced by **DU-Bot**, the app mascot, who
 * wakes up, looks surprised, smiles at you and then hands over to the browser.
 *
 *   0 ms    halo fades in, bot pops in (surprised)
 *   520 ms  bot relaxes into a happy smile, cheeks blush, it hops
 *   700 ms  "DESKTOP ULTRA" slides up with wide letter-spacing
 *   860 ms  tagline fades in
 *   1750 ms forward to the lock screen / browser
 */
class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private var routed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
        setContentView(R.layout.activity_splash)

        val halo = findViewById<View>(R.id.splash_halo)
        val mascot = findViewById<MascotView>(R.id.splash_mascot)
        val title = findViewById<TextView>(R.id.splash_title)
        val subtitle = findViewById<View>(R.id.splash_subtitle)
        val progress = findViewById<View>(R.id.splash_progress)

        // --- initial state -------------------------------------------------
        halo.alpha = 0f
        halo.scaleX = 0.7f
        halo.scaleY = 0.7f

        mascot.alpha = 0f
        mascot.scaleX = 0.5f
        mascot.scaleY = 0.5f
        mascot.emotion = MascotView.Emotion.SURPRISED

        title.alpha = 0f
        title.translationY = 26f
        title.letterSpacing = 0.6f

        subtitle.alpha = 0f
        subtitle.translationY = 12f
        progress.alpha = 0f

        // --- halo ----------------------------------------------------------
        halo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(760)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction { breathe(halo) }
            .start()

        // --- the character wakes up ---------------------------------------
        mascot.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(620)
            .setInterpolator(DecelerateInterpolator())
            .start()

        mascot.postDelayed({ mascot.emotion = MascotView.Emotion.HAPPY }, 520)
        mascot.postDelayed({ mascot.emotion = MascotView.Emotion.IDLE }, 1500)

        // --- wordmark + tagline -------------------------------------------
        title.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(700)
            .setDuration(560)
            .setInterpolator(DecelerateInterpolator())
            .start()
        ObjectAnimator.ofFloat(title, "letterSpacing", 0.6f, 0.26f).apply {
            startDelay = 700
            duration = 700
            start()
        }

        subtitle.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(860)
            .setDuration(520)
            .start()

        progress.animate().alpha(1f).setStartDelay(900).setDuration(300).start()

        handler.postDelayed({ goNext() }, 1750)
    }

    /** Slow scale pulse on the halo so the scene keeps breathing. */
    private fun breathe(view: View) {
        view.animate()
            .scaleX(1.14f)
            .scaleY(1.14f)
            .alpha(0.72f)
            .setDuration(1500)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction {
                view.animate()
                    .scaleX(0.92f)
                    .scaleY(0.92f)
                    .alpha(1f)
                    .setDuration(1500)
                    .withEndAction { breathe(view) }
                    .start()
            }
            .start()
    }

    private fun goNext() {
        if (routed || isFinishing || isDestroyed) return
        routed = true
        startActivity(Intent(this, LockActivity::class.java))
        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
