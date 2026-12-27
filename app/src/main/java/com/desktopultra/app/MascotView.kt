package com.desktopultra.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import android.animation.ValueAnimator
import android.view.animation.LinearInterpolator

/**
 * **DU-Bot** — the Desktop Ultra mascot.
 *
 * A hand-drawn (canvas) character that actually has feelings: it blinks, bobs,
 * looks around, and shows a different face for every state of the browser.
 *
 *   IDLE      → calm, slow bob, occasional blink
 *   HAPPY     → smiling arcs, blushing cheeks, little hop
 *   LOADING   → scanning eyes + orbiting dots (used by the loading overlay)
 *   THINKING  → one squinted eye, thought dots
 *   SURPRISED → wide eyes, round mouth
 *   ERROR     → X eyes, frown (used when a page fails to load)
 *
 * Everything is vector: one view, no bitmap, works at any size.
 */
class MascotView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    enum class Emotion { IDLE, HAPPY, LOADING, THINKING, SURPRISED, ERROR }

    var emotion: Emotion = Emotion.IDLE
        set(value) {
            field = value
            invalidate()
        }

    private var phase = 0f

    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val visorPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val head = RectF()
    private val visor = RectF()
    private val mouth = Path()

    private val animator = ValueAnimator.ofFloat(0f, 1f).apply {
        duration = 2600
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener {
            phase = it.animatedValue as Float
            invalidate()
        }
    }

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!animator.isStarted) animator.start()
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    /** Convenience: change the face from anywhere. */
    fun react(value: Emotion) {
        emotion = value
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val size = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val bob = when (emotion) {
            Emotion.HAPPY -> -kotlin.math.abs(kotlin.math.sin(phase * Math.PI.toFloat())) * size * 0.03f
            Emotion.LOADING -> kotlin.math.sin(phase * Math.PI.toFloat() * 2f) * size * 0.015f
            else -> kotlin.math.sin(phase * Math.PI.toFloat()) * size * 0.012f
        }

        val headW = size * 0.70f
        val headH = size * 0.62f
        val headCy = cy - size * 0.02f + bob
        head.set(cx - headW / 2f, headCy - headH / 2f, cx + headW / 2f, headCy + headH / 2f)
        val radius = headW * 0.30f

        // --- soft neon ground glow -------------------------------------------
        glowPaint.shader = android.graphics.RadialGradient(
            cx, headCy + headH * 0.62f, headW * 0.62f,
            intArrayOf(0x554F7CFF, 0x0005070E),
            floatArrayOf(0f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, headCy + headH * 0.55f, headW * 0.62f, glowPaint)

        // --- antenna ---------------------------------------------------------
        val antennaTop = head.top - size * 0.16f
        strokePaint.color = 0xFF9FB4D6.toInt()
        strokePaint.strokeWidth = size * 0.018f
        canvas.drawLine(cx, head.top + size * 0.01f, cx, antennaTop, strokePaint)
        val pulse = 0.65f + 0.35f * kotlin.math.sin(phase * Math.PI.toFloat() * 2f)
        fillPaint.color = Color.argb((255 * pulse).toInt(), 255, 122, 69)
        canvas.drawCircle(cx, antennaTop, size * 0.045f, fillPaint)
        fillPaint.color = 0x33FF7A45
        canvas.drawCircle(cx, antennaTop, size * 0.085f, fillPaint)

        // --- head ------------------------------------------------------------
        bodyPaint.shader = LinearGradient(
            head.left, head.top, head.right, head.bottom,
            intArrayOf(0xFF4F7CFF.toInt(), 0xFF8A6BFF.toInt(), 0xFFA16BFF.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRoundRect(head, radius, radius, bodyPaint)

        strokePaint.color = 0x44FFFFFF
        strokePaint.strokeWidth = size * 0.012f
        canvas.drawRoundRect(head, radius, radius, strokePaint)

        // --- visor -----------------------------------------------------------
        visor.set(
            head.left + headW * 0.11f,
            head.top + headH * 0.17f,
            head.right - headW * 0.11f,
            head.bottom - headH * 0.20f
        )
        visorPaint.color = 0xFF09111F.toInt()
        canvas.drawRoundRect(visor, visor.height() * 0.34f, visor.height() * 0.34f, visorPaint)
        strokePaint.color = 0x22FFFFFF
        strokePaint.strokeWidth = size * 0.008f
        canvas.drawRoundRect(visor, visor.height() * 0.34f, visor.height() * 0.34f, strokePaint)

        drawFace(canvas, size)
        drawAccessories(canvas, size, cx, headCy, headW)
    }

    // ---------------------------------------------------------------------------------------
    // Face
    // ---------------------------------------------------------------------------------------

    private fun drawFace(canvas: Canvas, size: Float) {
        val eyeY = visor.centerY() + visor.height() * 0.02f
        val eyeW = visor.width() * 0.17f
        val eyeH = visor.height() * 0.42f
        val leftX = visor.left + visor.width() * 0.24f
        val rightX = visor.right - visor.width() * 0.24f

        // blink: quick close/open cycle every ~3.1 s
        val cycle = SystemClock.uptimeMillis() % 3100L
        val blink = if (cycle < 140L) {
            val p = cycle / 140f
            (0.10f + kotlin.math.abs(kotlin.math.cos(p * Math.PI.toFloat())) * 0.90f)
        } else 1f

        val eyeColor = 0xFFB9ECFF.toInt()
        fillPaint.color = eyeColor
        strokePaint.color = eyeColor

        when (emotion) {
            Emotion.HAPPY -> {
                // happy eyes: upward arcs
                drawEyeArc(canvas, leftX, eyeY, eyeW, size, true)
                drawEyeArc(canvas, rightX, eyeY, eyeW, size, true)
            }
            Emotion.ERROR -> {
                drawXEye(canvas, leftX, eyeY, eyeW, size)
                drawXEye(canvas, rightX, eyeY, eyeW, size)
            }
            Emotion.SURPRISED -> {
                val r = eyeW * 1.15f
                canvas.drawCircle(leftX, eyeY, r, fillPaint)
                canvas.drawCircle(rightX, eyeY, r, fillPaint)
                fillPaint.color = 0xFF09111F.toInt()
                canvas.drawCircle(leftX, eyeY, r * 0.42f, fillPaint)
                canvas.drawCircle(rightX, eyeY, r * 0.42f, fillPaint)
                fillPaint.color = eyeColor
            }
            Emotion.LOADING -> {
                // scanning eyes
                val shift = kotlin.math.sin(phase * Math.PI.toFloat() * 2f) * eyeW * 0.5f
                val hgt = eyeH * 0.72f
                canvas.drawRoundRect(
                    RectF(
                        leftX - eyeW / 2f + shift, eyeY - hgt / 2f,
                        leftX + eyeW / 2f + shift, eyeY + hgt / 2f
                    ),
                    eyeW / 2f, eyeW / 2f, fillPaint
                )
                canvas.drawRoundRect(
                    RectF(
                        rightX - eyeW / 2f + shift, eyeY - hgt / 2f,
                        rightX + eyeW / 2f + shift, eyeY + hgt / 2f
                    ),
                    eyeW / 2f, eyeW / 2f, fillPaint
                )
            }
            Emotion.THINKING -> {
                // one normal eye, one squint
                val hgt = eyeH * blink
                canvas.drawRoundRect(
                    RectF(leftX - eyeW / 2f, eyeY - hgt / 2f, leftX + eyeW / 2f, eyeY + hgt / 2f),
                    eyeW / 2f, eyeW / 2f, fillPaint
                )
                val squint = eyeH * 0.28f
                canvas.drawRoundRect(
                    RectF(
                        rightX - eyeW / 2f, eyeY - squint / 2f,
                        rightX + eyeW / 2f, eyeY + squint / 2f
                    ),
                    eyeW / 2f, eyeW / 2f, fillPaint
                )
            }
            Emotion.IDLE -> {
                val hgt = eyeH * blink
                canvas.drawRoundRect(
                    RectF(leftX - eyeW / 2f, eyeY - hgt / 2f, leftX + eyeW / 2f, eyeY + hgt / 2f),
                    eyeW / 2f, eyeW / 2f, fillPaint
                )
                canvas.drawRoundRect(
                    RectF(
                        rightX - eyeW / 2f, eyeY - hgt / 2f,
                        rightX + eyeW / 2f, eyeY + hgt / 2f
                    ),
                    eyeW / 2f, eyeW / 2f, fillPaint
                )
            }
        }

        drawMouth(canvas, size, eyeY)
    }

    private fun drawEyeArc(canvas: Canvas, x: Float, y: Float, eyeW: Float, size: Float, up: Boolean) {
        strokePaint.color = 0xFFB9ECFF.toInt()
        strokePaint.strokeWidth = size * 0.022f
        val r = eyeW * 0.75f
        val rect = RectF(x - r, y - r, x + r, y + r)
        canvas.drawArc(rect, if (up) 200f else 20f, 140f, false, strokePaint)
    }

    private fun drawXEye(canvas: Canvas, x: Float, y: Float, eyeW: Float, size: Float) {
        strokePaint.color = 0xFFFF8B8B.toInt()
        strokePaint.strokeWidth = size * 0.022f
        val r = eyeW * 0.55f
        canvas.drawLine(x - r, y - r, x + r, y + r, strokePaint)
        canvas.drawLine(x + r, y - r, x - r, y + r, strokePaint)
    }

    private fun drawMouth(canvas: Canvas, size: Float, eyeY: Float) {
        val my = visor.bottom - visor.height() * 0.16f
        val cx = visor.centerX()
        mouth.reset()
        strokePaint.strokeWidth = size * 0.020f
        strokePaint.color = 0xFFB9ECFF.toInt()
        fillPaint.color = 0xFFB9ECFF.toInt()

        when (emotion) {
            Emotion.HAPPY -> {
                mouth.moveTo(cx - size * 0.075f, my - size * 0.012f)
                mouth.quadTo(cx, my + size * 0.055f, cx + size * 0.075f, my - size * 0.012f)
                canvas.drawPath(mouth, strokePaint)
            }
            Emotion.SURPRISED -> {
                canvas.drawOval(
                    RectF(
                        cx - size * 0.035f, my - size * 0.025f,
                        cx + size * 0.035f, my + size * 0.045f
                    ),
                    strokePaint
                )
            }
            Emotion.ERROR -> {
                mouth.moveTo(cx - size * 0.062f, my + size * 0.028f)
                mouth.quadTo(cx, my - size * 0.030f, cx + size * 0.062f, my + size * 0.028f)
                canvas.drawPath(mouth, strokePaint)
            }
            Emotion.THINKING -> {
                canvas.drawCircle(cx + size * 0.01f, my + size * 0.005f, size * 0.018f, fillPaint)
            }
            Emotion.LOADING -> {
                mouth.moveTo(cx - size * 0.045f, my)
                mouth.lineTo(cx + size * 0.045f, my)
                canvas.drawPath(mouth, strokePaint)
            }
            Emotion.IDLE -> {
                mouth.moveTo(cx - size * 0.045f, my - size * 0.005f)
                mouth.quadTo(cx, my + size * 0.026f, cx + size * 0.045f, my - size * 0.005f)
                canvas.drawPath(mouth, strokePaint)
            }
        }

        if (emotion == Emotion.HAPPY) {
            // blush
            fillPaint.color = 0x55FF7A45
            canvas.drawCircle(visor.left + visor.width() * 0.10f, my - size * 0.005f, size * 0.030f, fillPaint)
            canvas.drawCircle(visor.right - visor.width() * 0.10f, my - size * 0.005f, size * 0.030f, fillPaint)
        }
    }

    /** Orbiting dots (loading) / thought bubbles (thinking) / clean otherwise. */
    private fun drawAccessories(canvas: Canvas, size: Float, cx: Float, cy: Float, headW: Float) {
        when (emotion) {
            Emotion.LOADING -> {
                val orbit = headW * 0.82f
                for (i in 0 until 3) {
                    val angle = phase * Math.PI.toFloat() * 2f + i * (Math.PI.toFloat() * 2f / 3f)
                    val x = cx + kotlin.math.cos(angle) * orbit
                    val y = cy + kotlin.math.sin(angle) * orbit * 0.55f
                    val alpha = (120 + i * 55).coerceAtMost(255)
                    fillPaint.color = Color.argb(alpha, 91, 140, 255)
                    canvas.drawCircle(x, y, size * 0.022f, fillPaint)
                }
            }
            Emotion.THINKING -> {
                val bx = cx + headW * 0.42f
                val by = cy - headW * 0.44f
                fillPaint.color = 0xCCEAF0FF.toInt()
                canvas.drawCircle(bx, by, size * 0.020f, fillPaint)
                canvas.drawCircle(bx + size * 0.045f, by - size * 0.035f, size * 0.028f, fillPaint)
                canvas.drawCircle(bx + size * 0.105f, by - size * 0.080f, size * 0.038f, fillPaint)
            }
            else -> {
            }
        }
    }
}
