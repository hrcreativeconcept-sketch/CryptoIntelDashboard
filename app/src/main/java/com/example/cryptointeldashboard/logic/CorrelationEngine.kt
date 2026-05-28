package com.example.cryptointeldashboard.logic

import com.example.cryptointeldashboard.data.Correlation

object CorrelationEngine {

    /**
     * Calculates the correlation object (24h, 7d, 30d) for a token aligned with BTC prices.
     * Assumes [btcPrices] and [tokenPrices] are sorted in chronological order (oldest first)
     * and represent 1-hour candles (typically 720 candles for 30 days).
     */
    fun calculateCorrelation(btcPrices: List<Double>, tokenPrices: List<Double>): Correlation {
        val size = btcPrices.size
        if (size < 24 || tokenPrices.size != size) {
            return Correlation(0.0, 0.0, 0.0)
        }

        // 24H: last 24 candles
        val btc24 = btcPrices.takeLast(24)
        val token24 = tokenPrices.takeLast(24)
        val h24 = TechnicalAnalysisUtils.calculatePearsonCorrelation(btc24, token24)

        // 7D: last 168 candles
        val btc7d = if (size >= 168) btcPrices.takeLast(168) else btcPrices
        val token7d = if (size >= 168) tokenPrices.takeLast(168) else tokenPrices
        val d7 = TechnicalAnalysisUtils.calculatePearsonCorrelation(btc7d, token7d)

        // 30D: all candles (up to 720)
        val d30 = TechnicalAnalysisUtils.calculatePearsonCorrelation(btcPrices, tokenPrices)

        return Correlation(
            h24 = if (h24.isNaN()) 0.0 else h24,
            d7 = if (d7.isNaN()) 0.0 else d7,
            d30 = if (d30.isNaN()) 0.0 else d30
        )
    }

    fun getStrengthText(correlationValue: Double): String {
        val absVal = Math.abs(correlationValue)
        return when {
            absVal >= 0.90 -> "Extremely Strong"
            absVal >= 0.80 -> "Strong"
            absVal >= 0.70 -> "Moderate"
            else -> "Weak"
        }
    }
}
