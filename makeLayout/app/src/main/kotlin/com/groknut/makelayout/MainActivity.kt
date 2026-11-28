package com.groknut.makelayout

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val faceImages = listOf(
        R.drawable.cat_1,
        R.drawable.cat_1,
        R.drawable.cat_2,
        R.drawable.cat_2,
        R.drawable.cat_3,
        R.drawable.cat_3,
        R.drawable.cat_4,
        R.drawable.cat_4,
        R.drawable.cat_5,
        R.drawable.cat_5,
        R.drawable.cat_6,
        R.drawable.cat_6,
        R.drawable.cat_7,
        R.drawable.cat_7,
        R.drawable.cat_8,
        R.drawable.cat_8,
    )

    private val backImage = R.drawable.opencat
    private var firstCard: View? = null
    private var openCardsCount = 0
    private var isProcessing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(applicationContext).apply {
            orientation = LinearLayout.VERTICAL
        }

        val params = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.MATCH_PARENT,
            1f
        ).apply {
            setMargins(8, 8, 8, 8)
        }

        val cards = mutableListOf<Int>()
        for (img in faceImages) {
            cards.add(img)
        }
        cards.shuffle()

        val cardViews = ArrayList<ImageView>()

        for (imageRes in cards) {
            val imageView = ImageView(applicationContext).apply {
                setImageResource(backImage)
                layoutParams = params
                scaleType = ImageView.ScaleType.CENTER_CROP
                adjustViewBounds = true
                tag = imageRes
                setOnClickListener(cardClickListener)
            }
            cardViews.add(imageView)
        }

        val rows = Array(4) {
            LinearLayout(applicationContext).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
            }
        }

        cardViews.forEachIndexed { index, view ->
            val rowIndex = index / 4
            rows[rowIndex].addView(view)
        }

        rows.forEach { layout.addView(it) }

        setContentView(layout)
    }

    private suspend fun flipCard(view: View) {
        val imageView = view as ImageView
        val faceRes = imageView.tag as Int

        imageView.setImageResource(faceRes)

        delay(1000)

        imageView.setImageResource(backImage)
    }

    private val cardClickListener = View.OnClickListener { clickedCard ->
        if (isProcessing) return@OnClickListener

        val imageView = clickedCard as ImageView

        when (openCardsCount) {
            0 -> {
                firstCard = clickedCard
                openCardsCount++
                clickedCard.isClickable = false
                showCardFace(imageView)
            }
            1 -> {
                isProcessing = true
                clickedCard.isClickable = false
                showCardFace(imageView)

                lifecycleScope.launch {
                    delay(1000)

                    if (clickedCard.tag == firstCard?.tag) {
                        imageView.visibility = View.INVISIBLE
                        firstCard?.visibility = View.INVISIBLE
                        imageView.isClickable = false
                        firstCard?.isClickable = false
                    } else {
                        hideCardFace(imageView)
                        hideCardFace(firstCard as ImageView)
                        imageView.isClickable = true
                        firstCard?.isClickable = true
                    }

                    openCardsCount = 0
                    firstCard = null
                    isProcessing = false
                }
            }
        }
    }

    private fun showCardFace(imageView: ImageView) {
        val faceRes = imageView.tag as Int
        imageView.setImageResource(faceRes)
    }

    private fun hideCardFace(imageView: ImageView) {
        imageView.setImageResource(backImage)
    }


}
