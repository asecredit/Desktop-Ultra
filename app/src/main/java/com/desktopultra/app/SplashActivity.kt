package com.desktopultra.app

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * Creative animated launch screen.
 *
 * Timeline (ms):
 *   0    halo fades in and starts breathing
 *   120  the logo mark springs in (fade + overshoot scale) and keeps a slow pulse
 *   200  the neon ring fades in and starts rotating
 *   420  "DESKTOP ULTRA" slides up with wide letter-spacing
 *   560  tagline fades in
 *   1700 forward to the lock screen / browser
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
        val ring = findViewById<View>(R.id.splash_ring)
        val logo = findViewById<View>(R.id.splash_logo)
        val title = findViewById<TextView>(R.id.splash_title)
        val subtitle = findViewById<View>(R.id.splash_subtitle)
        val progress = findViewById<View>(R.id.splash_progress)

        // --- initial state -------------------------------------------------
        halo.alpha = 0f
        halo.scaleX = 0.7f
        halo.scaleY = 0.7f

        ring.alpha = 0f
        ring.scaleX = 0.72f
        ring.scaleY = 0.72f

        logo.alpha = 0f
        logo.scaleX = 0.55f
        logo.scaleY = 0.55f
        logo.rotation = -12f

        title.alpha = 0f
        title.translationY = 26f
        title.letterSpacing = 0.6f

        subtitle.alpha = 0f
        subtitle.translationY = 12f

        progress.alpha = 0f

        // --- halo: fade + breathe -----------------------------------------
        halo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(760)
            .setInterpolator(DecelerateInterpolator())
            .withEndAction { breathe(halo) }
            .start()

        // --- ring: fade in then rotate forever ----------------------------
        ring.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(200)
            .setDuration(700)
            .setInterpolator(DecelerateInterpolator())
            .start()

        ObjectAnimator.ofFloat(ring, View.ROTATION, 0f, 360f).apply {
            duration = 3400
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            start()
        }

        // --- logo: spring in, then a slow heartbeat ------------------------
        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .rotation(0f)
            .setStartDelay(120)
            .setDuration(720)
            .setInterpolator(OvershootInterpolator(1.5f))
            .withEndAction { heartbeat(logo) }
            .start()

        // --- wordmark + tagline -------------------------------------------
        title.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(420)
            .setDuration(560)
            .setInterpolator(DecelerateInterpolator())
            .start()
        ObjectAnimator.ofFloat(title, "letterSpacing", 0.6f, 0.26f).apply {
            startDelay = 420
            duration = 700
            start()
        }

        subtitle.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(580)
            .setDuration(520)
            .start()

        progress.animate().alpha(1f).setStartDelay(700).setDuration(300).start()

        handler.postDelayed({ goNext() }, 1750)
    }

    /** Slow scale pulse, so the mark keeps living while the app starts. */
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

    private fun heartbeat(view: View) {
        view.animate()
            .scaleX(1.05f)
            .scaleY(1.05f)
            .setDuration(720)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(720)
                    .withEndAction { heartbeat(view) }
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
