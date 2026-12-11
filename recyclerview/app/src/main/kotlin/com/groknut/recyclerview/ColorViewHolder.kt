package com.groknut.recyclerview

import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView

class ColorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    val tv = itemView.findViewById<TextView>(R.id.color)

    init {
        itemView.setOnClickListener {
            val colorCode = String.format("#%08X", tv.tag as? Int ?: 0)
            Toast.makeText(itemView.context, "Цвет: $colorCode", Toast.LENGTH_SHORT).show()
        }
    }

    fun bindTo(color: Int) {
        tv.setBackgroundColor(color)
        tv.tag = color
        tv.text = itemView.context.getString(R.string.template, color)
    }
}
