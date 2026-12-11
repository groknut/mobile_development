package com.groknut.cryptowatch

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel
    private lateinit var historyAdapter: ArrayAdapter<String>
    private val historyItems = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        // Инициализация View
        val spinnerCrypto = findViewById<Spinner>(R.id.spinnerCrypto)
        val spinnerFiat = findViewById<Spinner>(R.id.spinnerFiat)
        val textPrice = findViewById<TextView>(R.id.textPrice)
        val btnRefresh = findViewById<Button>(R.id.btnRefresh)
        val btnClear = findViewById<Button>(R.id.btnClear)
        val editInterval = findViewById<EditText>(R.id.editInterval)
        val switchAuto = findViewById<androidx.appcompat.widget.SwitchCompat>(R.id.switchAuto)
        val listHistory = findViewById<ListView>(R.id.listHistory)

        // Настройка Spinner'ов
        setupSpinners(spinnerCrypto, spinnerFiat)

        // Настройка ListView (вместо RecyclerView и адаптера)
        historyAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, historyItems)
        listHistory.adapter = historyAdapter

        // Наблюдение за данными
        viewModel.current.observe(this) { quote ->
            quote?.let {
                textPrice.text = "${it.crypto}/${it.fiat}: ${String.format("%.2f", it.price)}"
            }
        }

        viewModel.history.observe(this) { list ->
            historyItems.clear()
            // Преобразуем объекты Quote в строки для простого ListView
            historyItems.addAll(list.map { it.toString() })
            historyAdapter.notifyDataSetChanged()
        }

        viewModel.error.observe(this) { msg ->
            if (msg != null) {
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                viewModel.errorShown()
            }
        }

        // Обработчики событий
        btnRefresh.setOnClickListener {
            updateCurrencyFromSpinners(spinnerCrypto, spinnerFiat)
            viewModel.refresh()
        }

        btnClear.setOnClickListener {
            viewModel.clearHistory()
        }

        switchAuto.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val seconds = editInterval.text.toString().toIntOrNull() ?: 30
                viewModel.startTimer(seconds)
            } else {
                viewModel.stopTimer()
            }
        }

        // Загрузка при старте
        updateCurrencyFromSpinners(spinnerCrypto, spinnerFiat)
        viewModel.refresh()
    }

    private fun setupSpinners(spinnerCrypto: Spinner, spinnerFiat: Spinner) {
        // 1. Объявляем списки ID для CoinGecko (все в нижнем регистре!)
        val cryptos = listOf("bitcoin", "ethereum", "solana", "litecoin")
        val fiats = listOf("usd", "eur", "rub", "gbp")

        // 2. Создаем адаптеры с явным указанием типа String
        val cryptoAdapter = ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            cryptos
        )
        cryptoAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCrypto.adapter = cryptoAdapter

        val fiatAdapter = ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            fiats
        )
        fiatAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFiat.adapter = fiatAdapter
    }

    private fun updateCurrencyFromSpinners(spinnerCrypto: Spinner, spinnerFiat: Spinner) {
        viewModel.crypto = spinnerCrypto.selectedItem.toString()
        viewModel.fiat = spinnerFiat.selectedItem.toString()
    }
}
