package com.example.cryptointeldashboard.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class MarketData(
    val closes: List<Double>,
    val volumes: List<Double>,
    val highs: List<Double>,
    val lows: List<Double>,
    val currentPrice: Double,
    val change24h: Double
)

object BinanceApiClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Fetches market data for a symbol (e.g. "BTC" or "ETH").
     * Automatically appends "USDT" to construct the Binance symbol (e.g. "BTCUSDT").
     * Retrieves the last 200 candles (hourly) for technical calculations.
     */
    suspend fun fetchMarketData(symbol: String): MarketData? = withContext(Dispatchers.IO) {
        val binanceSymbol = if (symbol.endsWith("USDT")) symbol else "${symbol}USDT"
        
        try {
            // 1. Fetch 200 hourly candles (klines)
            val klinesUrl = "https://api.binance.com/api/v3/klines?symbol=$binanceSymbol&interval=1h&limit=200"
            val klinesRequest = Request.Builder().url(klinesUrl).build()
            
            var closes = emptyList<Double>()
            var volumes = emptyList<Double>()
            var highs = emptyList<Double>()
            var lows = emptyList<Double>()

            client.newCall(klinesRequest).execute().use { response ->
                if (!response.isSuccessful) return@use
                val body = response.body?.string() ?: return@use
                
                val klinesArray = json.parseToJsonElement(body).jsonArray
                val cList = ArrayList<Double>()
                val vList = ArrayList<Double>()
                val hList = ArrayList<Double>()
                val lList = ArrayList<Double>()

                for (element in klinesArray) {
                    val candle = element.jsonArray
                    // Index 2: High, 3: Low, 4: Close, 5: Volume
                    val highVal = candle[2].jsonPrimitive.content.toDoubleOrNull() ?: 0.0
                    val lowVal = candle[3].jsonPrimitive.content.toDoubleOrNull() ?: 0.0
                    val closeVal = candle[4].jsonPrimitive.content.toDoubleOrNull() ?: 0.0
                    val volumeVal = candle[5].jsonPrimitive.content.toDoubleOrNull() ?: 0.0

                    cList.add(closeVal)
                    vList.add(volumeVal)
                    hList.add(highVal)
                    lList.add(lowVal)
                }

                closes = cList
                volumes = vList
                highs = hList
                lows = lList
            }

            // 2. Fetch 24h ticker for current price and 24h change
            val tickerUrl = "https://api.binance.com/api/v3/ticker/24hr?symbol=$binanceSymbol"
            val tickerRequest = Request.Builder().url(tickerUrl).build()
            
            var currentPrice = closes.lastOrNull() ?: 0.0
            var change24h = 0.0

            client.newCall(tickerRequest).execute().use { response ->
                if (response.isSuccessful) {
                    val body = response.body?.string() ?: return@use
                    val tickerObj = json.parseToJsonElement(body).jsonObject
                    
                    currentPrice = tickerObj["lastPrice"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: currentPrice
                    change24h = tickerObj["priceChangePercent"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: change24h
                }
            }

            if (closes.isEmpty()) return@withContext null

            return@withContext MarketData(
                closes = closes,
                volumes = volumes,
                highs = highs,
                lows = lows,
                currentPrice = currentPrice,
                change24h = change24h
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext null
        }
    }
}
