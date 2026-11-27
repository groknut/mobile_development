package com.example.portraitlandsapepresent

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit

class MainActivity : AppCompatActivity(), AdapterView.OnItemSelectedListener {

    lateinit var adapter: ArrayAdapter<CharSequence>
    lateinit var imageView: ImageView
    lateinit var spinner: Spinner

    var pictures = intArrayOf(
        R.drawable.car1,
        R.drawable.car2,
        R.drawable.car3
    )

    var current = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Если телефон в ландшафте — делаем корневой LinearLayout горизонтальным
        if (resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            val root = findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as LinearLayout
            root.orientation = LinearLayout.HORIZONTAL
            for (i in 0 until root.childCount) {
                val child = root.getChildAt(i)
                val lp = child.layoutParams as LinearLayout.LayoutParams
                lp.width = 0
                lp.weight = 1f
                child.layoutParams = lp
            }
        }

        imageView = findViewById(R.id.picture)
        spinner = findViewById(R.id.pictures_list)

        // Достаём сохранённую картинку
        val prefs = getSharedPreferences("my_prefs", Context.MODE_PRIVATE)
        current = prefs.getInt("picture_index", 0)
        if (current < 0 || current >= pictures.size) {
            current = 0
        }

        adapter = ArrayAdapter.createFromResource(this, R.array.pictures, R.layout.item)
        spinner.adapter = adapter
        spinner.setSelection(current)
        spinner.onItemSelectedListener = this

        imageView.setImageResource(pictures[current])
    }

    fun onChangePictureClick(v: View) {
        current += 1
        if (current == pictures.size) {
            current = 0
        }

        imageView.setImageResource(pictures[current])
        spinner.setSelection(current)

        val prefs = getSharedPreferences("my_prefs", Context.MODE_PRIVATE)
        prefs.edit { putInt("picture_index", current) }
    }

    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
        if (position == current) return // ничего не поменялось

        current = position
        imageView.setImageResource(pictures[position])
        Toast.makeText(this, "выбран элемент $position", Toast.LENGTH_SHORT).show()

        val prefs = getSharedPreferences("my_prefs", Context.MODE_PRIVATE)
        prefs.edit { putInt("picture_index", current) }
    }

    override fun onNothingSelected(parent: AdapterView<*>?) {
        Toast.makeText(this, "не выбран элемент", Toast.LENGTH_SHORT).show()
    }
}