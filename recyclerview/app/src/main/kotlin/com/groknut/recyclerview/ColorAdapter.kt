package com.groknut.recyclerview

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class ColorAdapter(private val inflater: LayoutInflater) :
    RecyclerView.Adapter<ColorViewHolder>() {

    private var colors: List<Int> = emptyList()

    fun submitList(newColors: List<Int>) {
        colors = newColors
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColorViewHolder {
        val row: View = inflater.inflate(R.layout.item, parent, false)
        return ColorViewHolder(row)
    }

    override fun onBindViewHolder(holder: ColorViewHolder, position: Int) {
        holder.bindTo(colors[position])
    }

    override fun getItemCount(): Int = colors.size
}
