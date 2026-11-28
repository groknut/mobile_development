package com.groknut.widgetsdemo

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.groknut.widgetsdemo.databinding.ActivityMainBinding
import org.json.JSONArray
import java.io.InputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var weatherList: List<WeatherData> = emptyList()
    private var currentWeather: WeatherData? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // View Binding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Загрузка данных из JSON
        loadWeatherData()

        // 2. Настройка Spinner (Города)
        setupSpinner()

        // 3. Настройка RadioButtons (Шкала температуры)
        binding.scaleGroup.setOnCheckedChangeListener { _, checkedId ->
            updateTemperatureDisplay()
        }

        // 4. Настройка CheckBox (Ветер)
        binding.windCheckbox.setOnCheckedChangeListener { _, isChecked ->
            binding.windText.visibility = if (isChecked) View.VISIBLE else View.GONE
        }
    }

    private fun loadWeatherData() {
        try {
            val inputStream: InputStream = resources.openRawResource(R.raw.weather_data)
            val jsonStr = inputStream.bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonStr)

            val list = mutableListOf<WeatherData>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    WeatherData(
                        city = obj.getString("city"),
                        tempC = obj.getInt("tempC"),
                        windDirection = obj.getString("windDirection")
                    )
                )
            }
            weatherList = list

            // Установим первый город по умолчанию
            if (weatherList.isNotEmpty()) {
                currentWeather = weatherList[0]
                updateUI()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupSpinner() {
        val cities = resources.getStringArray(R.array.cities_array)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, cities)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        binding.citySpinner.adapter = adapter

        binding.citySpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                // Находим погоду для выбранного города
                currentWeather = weatherList.find { it.city == cities[position] }
                updateUI()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun updateUI() {
        currentWeather?.let { weather ->
            updateTemperatureDisplay()

            // Обновление текста ветра
            binding.windText.text = "Wind: ${weather.windDirection}"
        }
    }

    private fun updateTemperatureDisplay() {
        currentWeather?.let { weather ->
            val isFahrenheit = binding.radioFahrenheit.isChecked
            val temp = if (isFahrenheit) {
                val f = (weather.tempC * 9 / 5) + 32
                "$f °F"
            } else {
                "${weather.tempC} °C"
            }
            binding.tempText.text = "Temperature: $temp"
        }
    }
}
