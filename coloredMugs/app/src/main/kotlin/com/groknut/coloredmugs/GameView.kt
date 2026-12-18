package com.groknut.coloredmugs

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.util.TypedValue
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import kotlin.math.min
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val circles = mutableListOf<Circle>()
    private val pocketRect = RectF()
    private var pocketColor: Int = Color.LTGRAY

    private var draggedCircle: Circle? = null
    private var activePointerId = MotionEvent.INVALID_POINTER_ID
    private var touchOffsetX = 0f
    private var touchOffsetY = 0f

    private var isInitialized = false
    private var isGameOver = false

    private val density = resources.displayMetrics.density

    private fun spToPx(sp: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, resources.displayMetrics)

    private val backgroundPaint = Paint().apply {
        color = 0xFFF5F7FA.toInt()
        style = Paint.Style.FILL
    }

    private val circleFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val circleStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f * density
        color = Color.WHITE
    }

    private val pocketFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val pocketStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f * density
        color = 0xFF263238.toInt()
    }

    private val statusTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF263238.toInt()
        textSize = spToPx(18f)
        textAlign = Paint.Align.CENTER
    }

    private val pocketLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = spToPx(16f)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
        setShadowLayer(4f, 0f, 1f, 0x66000000)
    }

    private val gameOverTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF263238.toInt()
        textSize = spToPx(30f)
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    private val gameOverHintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF607D8B.toInt()
        textSize = spToPx(16f)
        textAlign = Paint.Align.CENTER
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return

        updatePocketBounds(w, h)

        if (!isInitialized) {
            isInitialized = true
            startNewGame()
        } else {
            for (circle in circles) {
                circle.x = circle.x.coerceIn(circle.radius, (w - circle.radius).coerceAtLeast(circle.radius))
                circle.y = circle.y.coerceIn(circle.radius, (h - circle.radius).coerceAtLeast(circle.radius))
            }
        }
    }

    private fun computeCircleRadius(w: Int, h: Int): Float {
        return (min(w, h) * 0.085f).coerceIn(28f * density, 48f * density)
    }

    private fun updatePocketBounds(w: Int, h: Int) {
        val margin = 24f * density
        val radius = computeCircleRadius(w, h)
        val maxWidth = (w - margin * 2f).coerceAtLeast(radius * 2f)
        val pocketWidth = (w * 0.55f).coerceIn(min(radius * 3.5f, maxWidth), maxWidth)
        val pocketHeight = (radius * 2.8f).coerceAtMost(h * 0.25f)

        val left = (w - pocketWidth) / 2f
        val bottom = h - margin
        val top = bottom - pocketHeight
        val right = left + pocketWidth

        pocketRect.set(left, top, right, bottom)
    }

    fun startNewGame() {
        if (width <= 0 || height <= 0) return

        circles.clear()
        draggedCircle = null
        activePointerId = MotionEvent.INVALID_POINTER_ID
        isGameOver = false

        val radius = computeCircleRadius(width, height)
        val margin = 16f * density
        val topSafeMargin = 56f * density

        val minX = margin + radius
        val maxX = (width - margin - radius).coerceAtLeast(minX)
        val minY = topSafeMargin + radius
        val maxY = (pocketRect.top - margin - radius).coerceAtLeast(minY)

        val colors = DEFAULT_COLORS.shuffled()
        val gap = 10f * density

        for (color in colors) {
            var placedCircle: Circle? = null
            for (attempt in 0 until MAX_PLACEMENT_ATTEMPTS) {
                val x = randomBetween(minX, maxX)
                val y = randomBetween(minY, maxY)
                val candidate = Circle(x, y, radius, color)
                if (circles.none { it.overlaps(candidate, gap) }) {
                    placedCircle = candidate
                    break
                }
            }
            if (placedCircle == null) {
                placedCircle = Circle(
                    randomBetween(minX, maxX),
                    randomBetween(minY, maxY),
                    radius,
                    color
                )
            }
            circles.add(placedCircle)
        }

        pocketColor = circles.random().color
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backgroundPaint)

        val cornerRadius = 16f * density
        pocketFillPaint.color = pocketColor
        canvas.drawRoundRect(pocketRect, cornerRadius, cornerRadius, pocketFillPaint)
        canvas.drawRoundRect(pocketRect, cornerRadius, cornerRadius, pocketStrokePaint)

        if (!isGameOver) {
            val statusText = context.getString(R.string.remaining_circles, circles.size)
            canvas.drawText(statusText, width / 2f, 36f * density, statusTextPaint)

            val pocketLabelY =
                pocketRect.centerY() - (pocketLabelPaint.descent() + pocketLabelPaint.ascent()) / 2f
            canvas.drawText(
                context.getString(R.string.pocket_label),
                pocketRect.centerX(),
                pocketLabelY,
                pocketLabelPaint
            )

            for (circle in circles) {
                circle.draw(canvas, circleFillPaint, circleStrokePaint)
            }
        } else {
            val centerY = height * 0.42f
            canvas.drawText(
                context.getString(R.string.game_over_message),
                width / 2f,
                centerY,
                gameOverTitlePaint
            )
            canvas.drawText(
                context.getString(R.string.tap_to_restart),
                width / 2f,
                centerY + 40f * density,
                gameOverHintPaint
            )
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                if (isGameOver) {
                    performClick()
                    startNewGame()
                    return true
                }

                val touchX = event.x
                val touchY = event.y
                val touchedIndex = circles.indexOfLast { it.contains(touchX, touchY) }
                if (touchedIndex != -1) {
                    val circle = circles.removeAt(touchedIndex)
                    circles.add(circle)
                    draggedCircle = circle
                    activePointerId = event.getPointerId(0)
                    touchOffsetX = touchX - circle.x
                    touchOffsetY = touchY - circle.y
                    invalidate()
                    return true
                }
                return false
            }

            MotionEvent.ACTION_MOVE -> {
                val circle = draggedCircle ?: return false
                val pointerIndex = event.findPointerIndex(activePointerId)
                if (pointerIndex == -1) return false

                moveCircleToTouch(circle, event.getX(pointerIndex), event.getY(pointerIndex))
                checkPocketCollision(circle)
                invalidate()
                return true
            }

            MotionEvent.ACTION_POINTER_UP -> {
                val pointerIndex = event.actionIndex
                if (event.getPointerId(pointerIndex) == activePointerId) {
                    draggedCircle = null
                    activePointerId = MotionEvent.INVALID_POINTER_ID
                    invalidate()
                }
                return draggedCircle != null
            }

            MotionEvent.ACTION_UP -> {
                val circle = draggedCircle ?: return false
                val pointerIndex = event.findPointerIndex(activePointerId)
                if (pointerIndex != -1) {
                    moveCircleToTouch(circle, event.getX(pointerIndex), event.getY(pointerIndex))
                    checkPocketCollision(circle)
                }
                draggedCircle = null
                activePointerId = MotionEvent.INVALID_POINTER_ID
                invalidate()
                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                if (draggedCircle != null) {
                    draggedCircle = null
                    activePointerId = MotionEvent.INVALID_POINTER_ID
                    invalidate()
                    return true
                }
                return false
            }
        }
        return super.onTouchEvent(event)
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun moveCircleToTouch(circle: Circle, touchX: Float, touchY: Float) {
        circle.x = (touchX - touchOffsetX).coerceIn(
            circle.radius,
            (width - circle.radius).coerceAtLeast(circle.radius)
        )
        circle.y = (touchY - touchOffsetY).coerceIn(
            circle.radius,
            (height - circle.radius).coerceAtLeast(circle.radius)
        )
    }

    private fun checkPocketCollision(circle: Circle) {
        if (circle.color == pocketColor && pocketRect.contains(circle.x, circle.y)) {
            circles.remove(circle)
            draggedCircle = null
            activePointerId = MotionEvent.INVALID_POINTER_ID

            if (circles.isEmpty()) {
                isGameOver = true
                pocketColor = 0xFFCFD8DC.toInt()
                Toast.makeText(context, R.string.game_over_message, Toast.LENGTH_LONG).show()
            } else {
                pocketColor = circles.random().color
            }
        }
    }

    private fun randomBetween(minValue: Float, maxValue: Float): Float {
        if (maxValue <= minValue) return minValue
        return minValue + Random.nextFloat() * (maxValue - minValue)
    }

    companion object {
        private const val MAX_PLACEMENT_ATTEMPTS = 100

        private val DEFAULT_COLORS = listOf(
            0xFFE53935.toInt(), // Red
            0xFF1E88E5.toInt(), // Blue
            0xFF43A047.toInt(), // Green
            0xFFFFB300.toInt(), // Amber
            0xFF8E24AA.toInt(), // Purple
            0xFF00ACC1.toInt()  // Cyan
        )
    }
}
