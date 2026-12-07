
package com.example.canlikkarakterlerv2

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.View

class CharacterOverlayView(context: Context) : View(context) {

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 24, 20, 48)
    }

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 13f * resources.displayMetrics.density
        typeface = Typeface.DEFAULT_BOLD
    }

    private val batteryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(170, 130, 255)
        style = Paint.Style.STROKE
        strokeWidth = 2f * resources.displayMetrics.density
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(120, 230, 170)
    }

    var batteryLevel: Int = 0
        set(value) {
            field = value.coerceIn(0, 100)
            invalidate()
        }

    var charging: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    var showBattery: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val density = resources.displayMetrics.density

        canvas.drawRoundRect(
            RectF(0f, 0f, width.toFloat(), height.toFloat()),
            16f * density,
            16f * density,
            backgroundPaint
        )

        if (showBattery) {
            val left = 12f * density
            val top = 12f * density
            val batteryWidth = 28f * density
            val batteryHeight = 15f * density

            canvas.drawRoundRect(
                RectF(
                    left,
                    top,
                    left + batteryWidth,
                    top + batteryHeight
                ),
                3f * density,
                3f * density,
                batteryPaint
            )

            canvas.drawRect(
                left + batteryWidth,
                top + 4f * density,
                left + batteryWidth + 4f * density,
                top + 11f * density,
                batteryPaint
            )

            val fillWidth =
                (batteryWidth - 4f * density) * batteryLevel / 100f

            canvas.drawRoundRect(
                RectF(
                    left + 2f * density,
                    top + 2f * density,
                    left + 2f * density + fillWidth,
                    top + batteryHeight - 2f * density
                ),
                2f * density,
                2f * density,
                fillPaint
            )

            canvas.drawText(
                "$batteryLevel%",
                left + 40f * density,
                top + 12f * density,
                textPaint
            )

            if (charging) {
                canvas.drawText(
                    "⚡",
                    left + 88f * density,
                    top + 12f * density,
                    textPaint
                )
            }
        }
    }
}
