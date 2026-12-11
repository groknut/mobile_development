package com.groknut.recyclerview

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.LayoutInflater
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val colorsList = mutableListOf<Int>().apply {
            add(ContextCompat.getColor(this@MainActivity, R.color.red_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.pink_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.purple_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.deep_purple_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.indigo_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.blue_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.light_blue_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.cyan_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.teal_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.green_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.light_green_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.lime_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.yellow_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.amber_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.orange_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.deep_orange_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.brown_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.grey_500))
            add(ContextCompat.getColor(this@MainActivity, R.color.blue_grey_500))
        }

        val rv = findViewById<RecyclerView>(R.id.rview)
        val colorAdapter = ColorAdapter(LayoutInflater.from(this))
        colorAdapter.submitList(colorsList)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = colorAdapter
    }
}
