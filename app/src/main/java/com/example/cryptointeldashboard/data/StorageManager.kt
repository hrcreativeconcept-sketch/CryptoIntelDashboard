package com.example.cryptointeldashboard.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

object StorageManager {
    private const val PREFS_NAME = "crypto_intel_prefs"
    private const val KEY_WATCHLIST = "watchlist_symbols"
    private const val KEY_ALERTS = "alerts_history"
    private const val KEY_OPENAI_KEY = "openai_api_key"
    private const val KEY_SUPABASE_URL = "supabase_url"
    private const val KEY_SUPABASE_KEY = "supabase_key"
    private const val KEY_BINANCE_API_KEY = "binance_api_key"
    private const val KEY_BINANCE_SECRET_KEY = "binance_secret_key"

    private lateinit var prefs: SharedPreferences
    private val json = Json { ignoreUnknownKeys = true }

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Get monitored symbols. Default is [ETH, SOL, RNDR, BNB, NEAR]. Max is 5 symbols.
     */
    fun getWatchlist(): List<String> {
        val jsonStr = prefs.getString(KEY_WATCHLIST, null) ?: return listOf("ETH", "SOL", "RNDR", "BNB", "NEAR")
        return try {
            json.decodeFromString<List<String>>(jsonStr).take(5)
        } catch (e: Exception) {
            listOf("ETH", "SOL", "RNDR", "BNB", "NEAR")
        }
    }

    /**
     * Add symbol to watchlist. Returns false if watchlist is full (> 5 symbols) or symbol already exists.
     */
    fun addSymbol(symbol: String): Boolean {
        val cleanSymbol = symbol.trim().uppercase()
        if (cleanSymbol.isBlank()) return false
        
        val current = getWatchlist().toMutableList()
        if (current.size >= 5) return false
        if (current.contains(cleanSymbol)) return false

        current.add(cleanSymbol)
        prefs.edit().putString(KEY_WATCHLIST, json.encodeToString(current)).apply()
        return true
    }

    /**
     * Remove symbol from watchlist.
     */
    fun removeSymbol(symbol: String) {
        val cleanSymbol = symbol.trim().uppercase()
        val current = getWatchlist().toMutableList()
        if (current.remove(cleanSymbol)) {
            prefs.edit().putString(KEY_WATCHLIST, json.encodeToString(current)).apply()
        }
    }

    /**
     * Get historically logged alerts.
     */
    fun getAlertsHistory(): List<Alert> {
        val jsonStr = prefs.getString(KEY_ALERTS, null) ?: return emptyList()
        return try {
            json.decodeFromString<List<Alert>>(jsonStr)
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Logs a new alert. Prunes old alerts if the log exceeds 100 entries.
     */
    fun logAlert(alert: Alert) {
        val current = getAlertsHistory().toMutableList()
        // Add at the beginning (newest first)
        current.add(0, alert)
        
        // Cap size at 100 alerts to avoid inflating preferences
        val pruned = if (current.size > 100) current.take(100) else current
        prefs.edit().putString(KEY_ALERTS, json.encodeToString(pruned)).apply()
    }

    fun clearAlertsHistory() {
        prefs.edit().remove(KEY_ALERTS).apply()
    }

    // --- Configuration Getters/Setters ---

    fun getOpenAIKey(): String? {
        val key = prefs.getString(KEY_OPENAI_KEY, "")
        return if (key.isNullOrBlank()) null else key
    }

    fun setOpenAIKey(key: String) {
        prefs.edit().putString(KEY_OPENAI_KEY, key.trim()).apply()
    }

    fun getSupabaseUrl(): String? {
        val url = prefs.getString(KEY_SUPABASE_URL, "")
        return if (url.isNullOrBlank()) null else url
    }

    fun setSupabaseUrl(url: String) {
        prefs.edit().putString(KEY_SUPABASE_URL, url.trim()).apply()
    }

    fun getSupabaseKey(): String? {
        val key = prefs.getString(KEY_SUPABASE_KEY, "")
        return if (key.isNullOrBlank()) null else key
    }

    fun setSupabaseKey(key: String) {
        prefs.edit().putString(KEY_SUPABASE_KEY, key.trim()).apply()
    }

    fun getBinanceApiKey(): String? {
        val key = prefs.getString(KEY_BINANCE_API_KEY, "")
        return if (key.isNullOrBlank()) null else key
    }

    fun setBinanceApiKey(key: String) {
        prefs.edit().putString(KEY_BINANCE_API_KEY, key.trim()).apply()
    }

    fun getBinanceSecretKey(): String? {
        val key = prefs.getString(KEY_BINANCE_SECRET_KEY, "")
        return if (key.isNullOrBlank()) null else key
    }

    fun setBinanceSecretKey(key: String) {
        prefs.edit().putString(KEY_BINANCE_SECRET_KEY, key.trim()).apply()
    }
}
