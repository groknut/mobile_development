package com.groknut.canvas

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.MotionEvent
import android.view.View
import kotlin.math.sin
import kotlin.random.Random

data class Snowflake(
    var x: Float,
    var y: Float,
    val velocity: Float,
    val radius: Float,
    val color: Int,
    val phase: Float
)

class Snowflakes(ctx: Context) : View(ctx) {

    // Переносим переменные внутрь класса (были глобальными - это ошибка)
    private var snow: Array<Snowflake> = emptyArray()
    private val paint = Paint()
    private var h = 1000
    private var w = 1000

    // Вместо AsyncTask используем Handler для анимации
    private val handler = Handler(Looper.getMainLooper())
    private var isAnimating = false
    private val delayMillis = 16L // ~60 кадров в секунду (1000/60 ≈ 16)

    // Runnable для анимации
    private val moveRunnable = object : Runnable {
        override fun run() {
            moveSnowflakes()
            if (isAnimating) {
                // Планируем следующий кадр
                handler.postDelayed(this, delayMillis)
            }
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.BLUE)

        for (s in snow) {
            paint.color = s.color
            canvas.drawCircle(s.x, s.y, s.radius, paint)
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        h = bottom - top
        w = right - left

        val r = Random(0)
        r.nextFloat()

        snow = Array(10) {
            val red = r.nextInt(160, 256)
            val green = r.nextInt(190, 256)
            val blue = 255
            Snowflake(
                x = r.nextFloat() * w,
                y = r.nextFloat() * h,
                velocity = 15 + 10 * r.nextFloat(),
                radius = 30 + 20 * r.nextFloat(),
                color = Color.rgb(red, green, blue),
                phase = r.nextFloat() * 6.28f
            )
        }
        Log.d("mytag", "snow: " + snow.contentToString())
    }

    fun moveSnowflakes() {
        for (s in snow) {
            val slowdownFactor = 1.0f - 0.75f * (s.y / h.toFloat()).coerceIn(0f, 1f)
            s.y += s.velocity * slowdownFactor
            s.x += sin(s.y / 35f + s.phase) * 3.5f

            if (s.y > h + s.radius) {
                s.y = -s.radius
                s.x = Random.nextFloat() * w
            }

            if (s.x > w + s.radius) s.x = -s.radius
            if (s.x < -s.radius) s.x = w + s.radius
        }
        invalidate() // запрашиваем перерисовку
    }

    override fun onTouchEvent(event: MotionEvent?): Boolean {
        if (event?.action == MotionEvent.ACTION_DOWN) {
            if (!isAnimating) {
                // Запускаем анимацию
                isAnimating = true
                handler.post(moveRunnable)
            } else {
                // Останавливаем анимацию при повторном нажатии
                isAnimating = false
                handler.removeCallbacks(moveRunnable)
            }
        }
        return true
    }

    // Важно: останавливаем анимацию при уничтожении View
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isAnimating = false
        handler.removeCallbacks(moveRunnable)
    }
}
