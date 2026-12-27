package com.desktopultra.app

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.drawable.AnimatedVectorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * Animated launch screen: the Desktop Ultra mark draws itself in (trim-path
 * animation), pulses, and the neon halo rotates behind it. It forwards to the
 * lock screen (or straight to the browser when the lock is off).
 */
class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val logo = findViewById<ImageView>(R.id.splash_logo)
        val ring = findViewById<ImageView>(R.id.splash_ring)
        val title = findViewById<TextView>(R.id.splash_title)
        val subtitle = findViewById<TextView>(R.id.splash_subtitle)

        // Animated vector logo (draw-in + infinite pulse).
        val animated = ContextCompat.getDrawable(this, R.drawable.ic_logo_animated)
        if (animated is AnimatedVectorDrawable) {
            logo.setImageDrawable(animated)
            animated.start()
        } else {
            logo.setImageResource(R.drawable.ic_launcher_foreground)
        }

        // Entrance: fade + scale up.
        logo.alpha = 0f
        logo.scaleX = 0.62f
        logo.scaleY = 0.62f
        logo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(650)
            .setInterpolator(DecelerateInterpolator())
            .start()

        title.alpha = 0f
        title.translationY = 26f
        title.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(220)
            .setDuration(560)
            .start()

        subtitle.alpha = 0f
        subtitle.animate().alpha(1f).setStartDelay(430).setDuration(520).start()

        // Rotating neon halo.
        ObjectAnimator.ofFloat(ring, View.ROTATION, 0f, 360f).apply {
            duration = 2600
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            start()
        }

        handler.postDelayed({ goNext() }, 1150)
    }

    private fun goNext() {
        if (isFinishing || isDestroyed) return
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
