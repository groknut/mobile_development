package com.groknut.peopleList

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

data class Person(val firstName: String, val lastName: String) {
    override fun toString() = "$firstName $lastName"
}

class MainActivity : AppCompatActivity() {

    private lateinit var people: MutableList<Person>
    private lateinit var adapter: PersonAdapter
    private var selectedPosition = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        people = generatePeople(5)
        adapter = PersonAdapter()

        val listView = findViewById<ListView>(R.id.listView)
        listView.adapter = adapter
        listView.setOnItemClickListener { _, _, position, _ ->
            selectedPosition = position
            adapter.notifyDataSetChanged()
        }

        findViewById<Button>(R.id.buttonAdd).setOnClickListener {
            people.add(generatePerson())
            adapter.notifyDataSetChanged()
        }
    }

    private fun generatePeople(count: Int): MutableList<Person> {
        return MutableList(count) { generatePerson() }
    }

    private fun generatePerson(): Person {
        val names = resources.getStringArray(R.array.names)
        val surnames = resources.getStringArray(R.array.surnames)
        return Person(names.random(), surnames.random())
    }

    private inner class PersonAdapter : ArrayAdapter<Person>(
        this@MainActivity,
        R.layout.item_person,
        people
    ) {
        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView
                ?: LayoutInflater.from(context).inflate(R.layout.item_person, parent, false)
            view.findViewById<TextView>(R.id.textPerson).text = getItem(position).toString()
            view.setBackgroundColor(
                if (position == selectedPosition)
                    resources.getColor(R.color.selected, theme)
                else
                    resources.getColor(android.R.color.transparent, theme)
            )
            return view
        }
    }
}
