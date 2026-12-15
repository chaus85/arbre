package com.example.redfilter

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.view.View

class RedOverlayView(context: Context) : View(context) {

    private val multiplyPaint = Paint().apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
    }

    // redStrength : 0f (aucun filtre) à 1f (coupe vert et bleu -> rouge pur)
    var redStrength: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
            invalidate()
        }

    // dimLevel : 0f (lumière max) à 0.85f (assombrissement)
    var dimLevel: Float = 0.25f
        set(value) {
            field = value.coerceIn(0f, 0.85f)
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Facteur multiplicatif : 255 = pas de coupé, 0 = canal coupé
        val greenAndBlue = ((1f - redStrength) * 255f).toInt().coerceIn(0, 255)
        val brightnessFactor = ((1f - dimLevel) * 255f).toInt().coerceIn(0, 255)

        // Couche rouge multiplicative (laisse #000000 à 0)
        multiplyPaint.color = Color.rgb(255, greenAndBlue, greenAndBlue)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), multiplyPaint)

        // Couche d'assombrissement multiplicative (préserve aussi les noirs purs)
        multiplyPaint.color = Color.rgb(brightnessFactor, brightnessFactor, brightnessFactor)
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), multiplyPaint)
    }
}
