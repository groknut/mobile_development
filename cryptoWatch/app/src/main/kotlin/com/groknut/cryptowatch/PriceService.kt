package com.groknut.cryptowatch

import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object PriceService {
    // API CoinGecko не требует ключа для базовых запросов
    private const val BASE_URL = "https://api.coingecko.com/api/v3/simple/price"

    /**
     * Получает цену конкретной крипты в конкретной валюте.
     * @param crypto Код крипты для CoinGecko (bitcoin, ethereum, solana и т.д.)
     * @param fiat Код фиатной валюты (usd, eur, rub и т.д.)
     */
    fun fetch(crypto: String, fiat: String): Double {
        // Преобразуем коды в формат CoinGecko (обычно lowercase)
        val cryptoId = crypto.lowercase()
        val fiatCode = fiat.lowercase()

        // Формируем URL: .../simple/price?ids=bitcoin&vs_currencies=usd
        val urlStr = "$BASE_URL?ids=$cryptoId&vs_currencies=$fiatCode"
        val url = URL(urlStr)

        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.requestMethod = "GET"

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("Ошибка сервера: ${connection.responseCode}")
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)

            // Структура ответа: {"bitcoin": {"usd": 46801}}
            if (json.has(cryptoId)) {
                val cryptoData = json.getJSONObject(cryptoId)
                if (cryptoData.has(fiatCode)) {
                    return cryptoData.getDouble(fiatCode)
                } else {
                    throw IOException("Валюта $fiat не найдена для $crypto")
                }
            } else {
                throw IOException("Криптовалюта $crypto не найдена (проверьте id)")
            }

        } finally {
            connection.disconnect()
        }
    }
}
