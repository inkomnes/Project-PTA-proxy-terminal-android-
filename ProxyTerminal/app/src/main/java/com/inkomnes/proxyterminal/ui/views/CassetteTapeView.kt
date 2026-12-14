package com.inkomnes.proxyterminal.ui.views

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import kotlin.math.cos
import kotlin.math.sin

class CassetteTapeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Palet Warna Retro Cassette Futurism (ZZZ Style)
    private val colorBody = Color.parseColor("#181A20")
    private val colorBorder = Color.parseColor("#FF5E1A") // Electric Orange
    private val colorLabelBg = Color.parseColor("#E8E6DF") // Off-white retro sticker
    private val colorLabelStripe = Color.parseColor("#D4FF00") // Cyber Lime
    private val colorWindow = Color.parseColor("#0D0E12")
    private val colorTape = Color.parseColor("#3E2723")
    private val colorSpool = Color.parseColor("#F5F5F5")
    private val colorTextDark = Color.parseColor("#121316")
    private val colorScrew = Color.parseColor("#5A6070")

    private val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorBody
        style = Paint.Style.FILL
    }

    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorBorder
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorLabelBg
        style = Paint.Style.FILL
    }

    private val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorLabelStripe
        style = Paint.Style.FILL
    }

    private val windowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorWindow
        style = Paint.Style.FILL
    }

    private val tapePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorTape
        style = Paint.Style.FILL
    }

    private val spoolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorSpool
        style = Paint.Style.FILL
    }

    private val gearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorBorder
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val screwPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorScrew
        style = Paint.Style.FILL
    }

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorTextDark
        textSize = 26f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }

    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = colorTextDark
        textSize = 20f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
    }

    private var rotationAngle = 0f
    private var tapeAnimator: ValueAnimator? = null

    private val bodyRect = RectF()
    private val labelRect = RectF()
    private val stripeRect = RectF()
    private val windowRect = RectF()
    private val trapezoidRect = RectF()

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        startSpinning()
    }

    override fun onDetachedFromWindow() {
        stopSpinning()
        super.onDetachedFromWindow()
    }

    fun startSpinning() {
        if (tapeAnimator?.isRunning == true) return
        tapeAnimator = ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 4000L // 1 putaran penuh tiap 4 detik
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { animation ->
                rotationAngle = animation.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    fun stopSpinning() {
        tapeAnimator?.cancel()
        tapeAnimator = null
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val w = width.toFloat()
        val h = height.toFloat()
        val pad = 8f

        // 1. Bodi Utama Kaset
        bodyRect.set(pad, pad, w - pad, h - pad)
        canvas.drawRoundRect(bodyRect, 24f, 24f, bodyPaint)
        canvas.drawRoundRect(bodyRect, 24f, 24f, borderPaint)

        // 2. Baut Sudut Kaset (4 sudut)
        val screwOffset = 22f
        val screwRadius = 6f
        canvas.drawCircle(pad + screwOffset, pad + screwOffset, screwRadius, screwPaint)
        canvas.drawCircle(w - pad - screwOffset, pad + screwOffset, screwRadius, screwPaint)
        canvas.drawCircle(pad + screwOffset, h - pad - screwOffset, screwRadius, screwPaint)
        canvas.drawCircle(w - pad - screwOffset, h - pad - screwOffset, screwRadius, screwPaint)

        // 3. Stiker Label Retro di Tengah-Atas
        val labelLeft = w * 0.12f
        val labelRight = w * 0.88f
        val labelTop = h * 0.13f
        val labelBottom = h * 0.72f
        labelRect.set(labelLeft, labelTop, labelRight, labelBottom)
        canvas.drawRoundRect(labelRect, 12f, 12f, labelPaint)

        // Strip Cyber Lime di bagian atas stiker
        stripeRect.set(labelLeft, labelTop, labelRight, labelTop + (labelBottom - labelTop) * 0.28f)
        canvas.drawRoundRect(stripeRect, 12f, 12f, stripePaint)

        // Teks pada Stiker Kaset
        titlePaint.textSize = h * 0.085f
        subPaint.textSize = h * 0.065f
        canvas.drawText("SIDE A // PROXY-OS TAPE", labelLeft + 20f, labelTop + (labelBottom - labelTop) * 0.21f, titlePaint)
        canvas.drawText("SYS.LOG [90 MIN]", labelRight - subPaint.measureText("SYS.LOG [90 MIN]") - 20f, labelTop + (labelBottom - labelTop) * 0.21f, subPaint)

        // 4. Jendela Transparan Gulungan Pita
        val winLeft = w * 0.22f
        val winRight = w * 0.78f
        val winTop = labelTop + (labelBottom - labelTop) * 0.36f
        val winBottom = labelBottom - 16f
        windowRect.set(winLeft, winTop, winRight, winBottom)
        canvas.drawRoundRect(windowRect, 14f, 14f, windowPaint)

        // 5. Dua Gulungan Pita & Roda Gigi Berputar (Kiri & Kanan)
        val centerY = (winTop + winBottom) / 2f
        val leftSpoolX = w * 0.34f
        val rightSpoolX = w * 0.66f
        val winHeight = winBottom - winTop

        // Gulungan pita coklat (kiri lebih tebal dari kanan untuk efek realistis)
        canvas.drawCircle(leftSpoolX, centerY, winHeight * 0.42f, tapePaint)
        canvas.drawCircle(rightSpoolX, centerY, winHeight * 0.33f, tapePaint)

        // Roda gigi spool berputar
        drawSpoolGear(canvas, leftSpoolX, centerY, winHeight * 0.24f, rotationAngle)
        drawSpoolGear(canvas, rightSpoolX, centerY, winHeight * 0.24f, rotationAngle * 1.25f)

        // 6. Bagian Trapesium Bawah Kaset (Head Slot)
        val trapLeft = w * 0.26f
        val trapRight = w * 0.74f
        val trapTop = h * 0.78f
        val trapBottom = h - pad
        trapezoidRect.set(trapLeft, trapTop, trapRight, trapBottom)
        canvas.drawRoundRect(trapezoidRect, 10f, 10f, windowPaint)
        canvas.drawRoundRect(trapezoidRect, 10f, 10f, borderPaint)

        // Lubang mekanik bawah
        canvas.drawCircle(trapLeft + 34f, (trapTop + trapBottom) / 2f, 8f, screwPaint)
        canvas.drawCircle(trapRight - 34f, (trapTop + trapBottom) / 2f, 8f, screwPaint)
    }

    private fun drawSpoolGear(canvas: Canvas, cx: Float, cy: Float, radius: Float, angleDeg: Float) {
        // Lingkaran tengah spool
        canvas.drawCircle(cx, cy, radius, spoolPaint)
        canvas.drawCircle(cx, cy, radius * 0.55f, windowPaint)

        // 6 Gigi roda kaset yang berputar
        val teethCount = 6
        for (i in 0 until teethCount) {
            val rad = Math.toRadians((angleDeg + i * (360.0 / teethCount)))
            val startX = cx + cos(rad).toFloat() * (radius * 0.55f)
            val startY = cy + sin(rad).toFloat() * (radius * 0.55f)
            val endX = cx + cos(rad).toFloat() * (radius * 0.92f)
            val endY = cy + sin(rad).toFloat() * (radius * 0.92f)
            canvas.drawLine(startX, startY, endX, endY, gearPaint)
        }
    }
}