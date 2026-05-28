package com.example.cryptointeldashboard.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.cryptointeldashboard.data.Alert
import com.example.cryptointeldashboard.data.AlertType
import com.example.cryptointeldashboard.data.BTCFinalStatus
import com.example.cryptointeldashboard.data.BTCStatus
import com.example.cryptointeldashboard.data.BinanceApiClient
import com.example.cryptointeldashboard.data.Correlation
import com.example.cryptointeldashboard.data.StorageManager
import com.example.cryptointeldashboard.data.Token
import com.example.cryptointeldashboard.data.VolumeTrend
import com.example.cryptointeldashboard.data.SafetyLevel
import com.example.cryptointeldashboard.data.TrendDirection
import com.example.cryptointeldashboard.data.Volatility
import com.example.cryptointeldashboard.logic.AIEngine
import com.example.cryptointeldashboard.logic.AlertEngine
import com.example.cryptointeldashboard.logic.BTCAnalysisEngine
import com.example.cryptointeldashboard.logic.CorrelationEngine
import com.example.cryptointeldashboard.logic.MomentumEngine
import com.example.cryptointeldashboard.logic.MomentumMetrics
import com.example.cryptointeldashboard.logic.NotificationHelper
import com.example.cryptointeldashboard.logic.TechnicalAnalysisUtils
import com.example.cryptointeldashboard.logic.TradeSafetyEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing = _isRefreshing.asStateFlow()

    private val _btcStatus = MutableStateFlow<BTCStatus?>(null)
    val btcStatus = _btcStatus.asStateFlow()

    private val _watchlistTokens = MutableStateFlow<List<Token>>(emptyList())
    val watchlistTokens = _watchlistTokens.asStateFlow()

    private val _alertsLog = MutableStateFlow<List<Alert>>(emptyList())
    val alertsLog = _alertsLog.asStateFlow()

    private val _aiExplanation = MutableStateFlow("")
    val aiExplanation = _aiExplanation.asStateFlow()

    private val _selectedToken = MutableStateFlow<Token?>(null)
    val selectedToken = _selectedToken.asStateFlow()

    private val _selectedTokenMomentum = MutableStateFlow<MomentumMetrics?>(null)
    val selectedTokenMomentum = _selectedTokenMomentum.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    init {
        // Initialize storage
        StorageManager.init(application)
        
        // Data Migration: Clean up old null-field legacy alerts to avoid "N/A" displays
        val existingAlerts = StorageManager.getAlertsHistory()
        val hasLegacyNulls = existingAlerts.any { it.type == AlertType.BUY_LIMIT && it.entryPrice == null }
        
        if (hasLegacyNulls || existingAlerts.isEmpty()) {
            StorageManager.clearAlertsHistory()
            val sampleAlert = Alert(
                tokenId = "sol",
                tokenSymbol = "SOL",
                type = AlertType.BUY_LIMIT,
                reason = "BTC is SAFE & Solana is in a healthy pullback/retest zone with high 7D correlation (0.91). Technical momentum indicates strong support.",
                timestamp = System.currentTimeMillis() - 1800000, // 30 mins ago
                entryPrice = 182.50,
                takeProfit = 196.00,
                stopLoss = 175.75
            )
            StorageManager.logAlert(sampleAlert)
        }
        
        _alertsLog.value = StorageManager.getAlertsHistory()
        
        // Start automatic polling loop (every 60 seconds as defined in the PRD, but can refresh manually)
        startPolling()
    }

    private fun startPolling() {
        viewModelScope.launch {
            while (true) {
                refreshData(silent = true)
                delay(60000) // Poll every 1 minute
            }
        }
    }

    fun refreshData(silent: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!silent) {
                if (_btcStatus.value == null) {
                    _isLoading.value = true
                } else {
                    _isRefreshing.value = true
                }
            }
            _error.value = null

            try {
                // 1. Fetch BTC data
                val btcData = BinanceApiClient.fetchMarketData("BTC")
                if (btcData == null) {
                    _error.value = "Failed to fetch Bitcoin market data."
                    finalizeLoadState()
                    return@launch
                }

                // 2. Analyze BTC Status
                val btcStatusObj = BTCAnalysisEngine.analyzeBTC(
                    closes = btcData.closes,
                    volumes = btcData.volumes,
                    highs = btcData.highs,
                    lows = btcData.lows
                )
                _btcStatus.value = btcStatusObj

                val watchlistSymbols = StorageManager.getWatchlist()
                val analyzedTokens = ArrayList<Token>()

                // Cache momentum metrics for the selected token
                var currentSelectedMomentum: MomentumMetrics? = null

                // Rule: If BTC is sideways -> stop altcoin analysis
                if (btcStatusObj.trend == TrendDirection.SIDEWAYS) {
                    for (symbol in watchlistSymbols) {
                        analyzedTokens.add(
                            Token(
                                id = symbol.lowercase(),
                                symbol = symbol,
                                name = getCoinName(symbol),
                                price = 0.0,
                                change24h = 0.0,
                                rsi = 50.0,
                                volumeTrend = VolumeTrend.NEUTRAL,
                                trendDirection = TrendDirection.SIDEWAYS,
                                momentumStrength = 0.0,
                                correlation = Correlation(0.0, 0.0, 0.0),
                                safetyLevel = SafetyLevel.AVOID,
                                safetyScore = 0,
                                priceHistory = emptyList()
                            )
                        )
                    }
                    _watchlistTokens.value = analyzedTokens
                    
                    // Evaluate global freeze alert
                    val dummyToken = analyzedTokens.firstOrNull() ?: Token("", "ALT", "Altcoin", 0.0, 0.0, 50.0, VolumeTrend.NEUTRAL, TrendDirection.SIDEWAYS, 0.0, Correlation(0.0,0.0,0.0), SafetyLevel.AVOID)
                    val alert = AlertEngine.evaluateAlert(btcStatusObj, dummyToken, false, VolumeTrend.NEUTRAL, 50.0)
                    if (alert != null) {
                        StorageManager.logAlert(alert)
                        _alertsLog.value = StorageManager.getAlertsHistory()
                    }

                    // Update AI description for safety freeze
                    val aiText = AIEngine.generateLocalExplanation(
                        btcStatus = btcStatusObj,
                        token = dummyToken,
                        momentumMetrics = MomentumMetrics(0.0, 1.0, false, false, false, "Unsafe")
                    )
                    _aiExplanation.value = aiText

                } else {
                    // Analyze each altcoin in the watchlist
                    for (symbol in watchlistSymbols) {
                        val tokenData = BinanceApiClient.fetchMarketData(symbol)
                        if (tokenData == null) continue

                        // Calculate Correlation
                        val correlationObj = CorrelationEngine.calculateCorrelation(btcData.closes, tokenData.closes)

                        // Calculate Token Trend
                        val tokenEma20 = TechnicalAnalysisUtils.calculateEMA(tokenData.closes, 20).last()
                        val tokenEma50 = TechnicalAnalysisUtils.calculateEMA(tokenData.closes, 50).last()
                        val tokenEma200 = TechnicalAnalysisUtils.calculateEMA(tokenData.closes, 200).last()
                        val tokenTrend = if (tokenEma20 > tokenEma50 && tokenEma50 > tokenEma200) {
                            TrendDirection.BULLISH
                        } else if (tokenEma20 < tokenEma50 && tokenEma50 < tokenEma200) {
                            TrendDirection.BEARISH
                        } else {
                            TrendDirection.SIDEWAYS
                        }

                        // Calculate Momentum
                        val momentumObj = MomentumEngine.evaluateMomentum(
                            tokenCloses = tokenData.closes,
                            tokenVolumes = tokenData.volumes,
                            btcCloses = btcData.closes,
                            tokenChange24h = tokenData.change24h,
                            btcChange24h = btcData.change24h
                        )

                        // Calculate Volume Trend
                        val currentVolume = tokenData.volumes.last()
                        val prevVolumesAvg = tokenData.volumes.dropLast(1).takeLast(5).average()
                        val volumeTrend = if (currentVolume > 1.2 * prevVolumesAvg) {
                            VolumeTrend.INCREASING
                        } else if (currentVolume < 0.8 * prevVolumesAvg) {
                            VolumeTrend.DECREASING
                        } else {
                            VolumeTrend.NEUTRAL
                        }

                        // Volatility (ATR)
                        val atrList = TechnicalAnalysisUtils.calculateATR(tokenData.highs, tokenData.lows, tokenData.closes, 14)
                        val currentAtr = atrList.last()
                        val avgAtr14 = atrList.takeLast(14).average()
                        val tokenVolatility = if (currentAtr > 1.8 * avgAtr14) Volatility.HIGH else Volatility.STABLE

                        // Calculate Safety
                        val (safetyScore, safetyLevel) = TradeSafetyEngine.calculateSafety(
                            correlation = correlationObj,
                            tokenTrend = tokenTrend,
                            btcTrend = btcStatusObj.trend,
                            isStrongMomentum = momentumObj.isStrongMomentum,
                            volumeTrend = volumeTrend,
                            volatility = tokenVolatility
                        )

                        val tokenObj = Token(
                            id = symbol.lowercase(),
                            symbol = symbol,
                            name = getCoinName(symbol),
                            price = tokenData.currentPrice,
                            change24h = tokenData.change24h,
                            rsi = TechnicalAnalysisUtils.calculateRSI(tokenData.closes, 14),
                            volumeTrend = volumeTrend,
                            trendDirection = tokenTrend,
                            momentumStrength = momentumObj.momentumStrength,
                            correlation = correlationObj,
                            safetyLevel = safetyLevel,
                            safetyScore = safetyScore,
                            priceHistory = tokenData.closes.takeLast(20)
                        )

                        analyzedTokens.add(tokenObj)

                        // Check alert trigger
                        val isPullbackOrRetest = momentumObj.isHealthyPullback || momentumObj.isContinuationSetup
                        val alert = AlertEngine.evaluateAlert(
                            btcStatus = btcStatusObj,
                            token = tokenObj,
                            isPullbackOrRetest = isPullbackOrRetest,
                            volumeTrend = volumeTrend,
                            rsi = tokenObj.rsi,
                            suggestedEntry = tokenEma20, // Use EMA20 as the dynamic entry point
                            atr = currentAtr
                        )

                        if (alert != null) {
                            // Log the alert if it's different from the latest logged alert for this token
                            val latestHistory = StorageManager.getAlertsHistory()
                            val lastMatchingAlert = latestHistory.firstOrNull { it.tokenId == tokenObj.id }
                            if (lastMatchingAlert == null || lastMatchingAlert.type != alert.type) {
                                StorageManager.logAlert(alert)
                                _alertsLog.value = StorageManager.getAlertsHistory()
                                // Trigger system notification
                                NotificationHelper.showSignalNotification(getApplication(), alert)
                            }
                        }

                        // Cache momentum for currently selected token
                        val currentSelected = _selectedToken.value
                        if (currentSelected != null && currentSelected.symbol == symbol) {
                            currentSelectedMomentum = momentumObj
                        }
                    }

                    _watchlistTokens.value = analyzedTokens
                }

                // If selected token is not set, set default to the first watchlist item
                if (_selectedToken.value == null && analyzedTokens.isNotEmpty()) {
                    _selectedToken.value = analyzedTokens.first()
                } else if (_selectedToken.value != null) {
                    // Update current selected token data
                    val updated = analyzedTokens.firstOrNull { it.symbol == _selectedToken.value?.symbol }
                    if (updated != null) {
                        _selectedToken.value = updated
                    }
                }

                // Recalculate selected token momentum and generate AI summary
                val activeSelected = _selectedToken.value
                if (activeSelected != null && btcStatusObj.finalStatus != BTCFinalStatus.UNSAFE) {
                    val matchingTokenData = BinanceApiClient.fetchMarketData(activeSelected.symbol)
                    if (matchingTokenData != null) {
                        val activeMomentum = currentSelectedMomentum ?: MomentumEngine.evaluateMomentum(
                            tokenCloses = matchingTokenData.closes,
                            tokenVolumes = matchingTokenData.volumes,
                            btcCloses = btcData.closes,
                            tokenChange24h = matchingTokenData.change24h,
                            btcChange24h = btcData.change24h
                        )
                        _selectedTokenMomentum.value = activeMomentum

                        // Generate AI Explanation
                        val apiKey = StorageManager.getOpenAIKey()
                        val explanation = AIEngine.generateExplanation(
                            btcStatus = btcStatusObj,
                            token = activeSelected,
                            momentumMetrics = activeMomentum,
                            apiKey = apiKey
                        )
                        _aiExplanation.value = explanation
                    }
                }

            } catch (e: Exception) {
                _error.value = "An unexpected error occurred during analysis: ${e.message}"
            } finally {
                finalizeLoadState()
            }
        }
    }

    private fun finalizeLoadState() {
        _isLoading.value = false
        _isRefreshing.value = false
    }

    fun selectToken(token: Token) {
        _selectedToken.value = token
        // Trigger rapid refresh to recalculate selected token momentum and AI explanation
        viewModelScope.launch {
            refreshData(silent = true)
        }
    }

    fun addWatchlistSymbol(symbol: String): Boolean {
        val result = StorageManager.addSymbol(symbol)
        if (result) {
            refreshData()
        }
        return result
    }

    fun removeWatchlistSymbol(symbol: String) {
        StorageManager.removeSymbol(symbol)
        val currentSelected = _selectedToken.value
        if (currentSelected?.symbol == symbol) {
            _selectedToken.value = null
        }
        refreshData()
    }

    fun clearAlerts() {
        StorageManager.clearAlertsHistory()
        _alertsLog.value = emptyList()
    }

    fun saveApiKeys(openai: String, supabaseUrl: String, supabaseKey: String, binanceKey: String = "", binanceSecret: String = "") {
        StorageManager.setOpenAIKey(openai)
        StorageManager.setSupabaseUrl(supabaseUrl)
        StorageManager.setSupabaseKey(supabaseKey)
        StorageManager.setBinanceApiKey(binanceKey)
        StorageManager.setBinanceSecretKey(binanceSecret)
        refreshData() // Re-fetch to apply live AI explanations
    }

    private fun getCoinName(symbol: String): String {
        return when (symbol.uppercase()) {
            "BTC" -> "Bitcoin"
            "ETH" -> "Ethereum"
            "SOL" -> "Solana"
            "RNDR" -> "Render Token"
            "RENDER" -> "Render"
            "BNB" -> "BNB"
            "NEAR" -> "Near Protocol"
            "ADA" -> "Cardano"
            "XRP" -> "Ripple"
            "AVAX" -> "Avalanche"
            "DOT" -> "Polkadot"
            "LINK" -> "Chainlink"
            else -> symbol
        }
    }
}
