package com.groknut.cryptowatch

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Quote(val crypto: String, val fiat: String, val price: Double, val time: Long) {
    override fun toString(): String =
        "${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(time))}   $crypto/$fiat = $price"
}

class MainViewModel : ViewModel() {
    private val _current = MutableLiveData<Quote?>(null)
    val current: LiveData<Quote?> = _current

    private val _history = MutableLiveData<List<Quote>>(emptyList())
    val history: LiveData<List<Quote>> = _history

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    var crypto = "bitcoin"
    var fiat = "usd"

    private var timerJob: Job? = null
    val isTimerRunning: Boolean get() = timerJob?.isActive == true

    fun refresh() {
        val c = crypto
        val f = fiat
        viewModelScope.launch {
            try {
                val price = withContext(Dispatchers.IO) { PriceService.fetch(c, f) }
                val quote = Quote(c, f, price, System.currentTimeMillis())
                _current.value = quote
                _history.value = listOf(quote) + _history.value.orEmpty()
            } catch (e: Exception) {
                _error.value = e.message ?: e.javaClass.simpleName
            }
        }
    }

    fun errorShown() {
        _error.value = null
    }

    fun clearHistory() {
        _history.value = emptyList()
    }

    fun startTimer(intervalSeconds: Int) {
        stopTimer()
        if (intervalSeconds <= 0) return
        timerJob = viewModelScope.launch {
            while (isActive) {
                refresh()
                delay(intervalSeconds * 1000L)
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }
}
