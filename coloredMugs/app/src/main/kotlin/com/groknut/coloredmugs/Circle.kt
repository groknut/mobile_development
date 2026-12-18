package com.groknut.coloredmugs

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

class Circle(
    var x: Float,
    var y: Float,
    val radius: Float,
    val color: Int
) {
    fun contains(px: Float, py: Float): Boolean {
        val dx = px - x
        val dy = py - y
        return dx * dx + dy * dy <= radius * radius
    }

    fun overlaps(other: Circle, minGap: Float = 0f): Boolean {
        val dx = other.x - x
        val dy = other.y - y
        val minDist = radius + other.radius + minGap
        return dx * dx + dy * dy < minDist * minDist
    }

    fun draw(canvas: Canvas, fillPaint: Paint, strokePaint: Paint) {
        fillPaint.color = color
        canvas.drawCircle(x, y, radius, fillPaint)

        strokePaint.color = Color.WHITE
        canvas.drawCircle(x, y, radius, strokePaint)
    }
}
