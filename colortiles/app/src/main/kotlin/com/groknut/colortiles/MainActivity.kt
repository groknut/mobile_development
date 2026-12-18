package com.groknut.colortiles

import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var tiles: Array<Array<View>>
    private lateinit var winOverlay: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        winOverlay = findViewById(R.id.winOverlay)

        tiles = arrayOf(
            arrayOf(findViewById(R.id.tile00), findViewById(R.id.tile01), findViewById(R.id.tile02), findViewById(R.id.tile03)),
            arrayOf(findViewById(R.id.tile10), findViewById(R.id.tile11), findViewById(R.id.tile12), findViewById(R.id.tile13)),
            arrayOf(findViewById(R.id.tile20), findViewById(R.id.tile21), findViewById(R.id.tile22), findViewById(R.id.tile23)),
            arrayOf(findViewById(R.id.tile30), findViewById(R.id.tile31), findViewById(R.id.tile32), findViewById(R.id.tile33))
        )

        // Перезапуск игры при нажатии на победный экран
        winOverlay.setOnClickListener {
            hideWinOverlay()
            initializeGame()
        }

        initializeGame()
    }

    private fun initializeGame() {
        for (row in 0 until 4) {
            for (col in 0 until 4) {
                val tile = tiles[row][col]
                val isLight = Random.nextBoolean()

                setTileAppearance(tile, isLight)
                tile.tag = isLight

                tile.setOnClickListener {
                    onTileClicked(row, col)
                }
            }
        }
    }

    private fun onTileClicked(row: Int, col: Int) {
        // Анимация нажатия
        animateTileClick(tiles[row][col])

        for (i in 0 until 4) {
            flipTile(row, i)
            flipTile(i, col)
        }
        flipTile(row, col)
        checkWin()
    }

    private fun flipTile(row: Int, col: Int) {
        val tile = tiles[row][col]
        val isLight = tile.tag as Boolean
        val newIsLight = !isLight

        tile.tag = newIsLight
        setTileAppearance(tile, newIsLight)
    }

    private fun setTileAppearance(tile: View, isLight: Boolean) {
        val drawableRes = if (isLight) R.drawable.bg_tile_light else R.drawable.bg_tile_dark
        tile.setBackgroundResource(drawableRes)
    }

    private fun animateTileClick(tile: View) {
        tile.animate()
            .scaleX(0.9f)
            .scaleY(0.9f)
            .setDuration(80)
            .withEndAction {
                tile.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(80)
                    .start()
            }
            .start()
    }

    private fun checkWin() {
        val firstColor = tiles[0][0].tag as Boolean
        var allSame = true

        for (row in 0 until 4) {
            for (col in 0 until 4) {
                if ((tiles[row][col].tag as Boolean) != firstColor) {
                    allSame = false
                    break
                }
            }
            if (!allSame) break
        }

        if (allSame) {
            showWinOverlay()
        }
    }

    private fun showWinOverlay() {
        winOverlay.visibility = View.VISIBLE
        // Сбрасываем масштаб перед анимацией
        winOverlay.scaleX = 0f
        winOverlay.scaleY = 0f
        winOverlay.alpha = 0f

        // "Пружинящая" анимация появления (hand-drawn feel)
        winOverlay.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(600)
            .setInterpolator(OvershootInterpolator(1.5f)) // Эффект "пружины"
            .start()
    }

    private fun hideWinOverlay() {
        winOverlay.animate()
            .scaleX(0f)
            .scaleY(0f)
            .alpha(0f)
            .setDuration(300)
            .withEndAction {
                winOverlay.visibility = View.GONE
            }
            .start()
    }
}
