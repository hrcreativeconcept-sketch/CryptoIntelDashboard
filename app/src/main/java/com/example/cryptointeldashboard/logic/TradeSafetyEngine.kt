package com.example.cryptointeldashboard.logic

import com.example.cryptointeldashboard.data.Correlation
import com.example.cryptointeldashboard.data.SafetyLevel
import com.example.cryptointeldashboard.data.TrendDirection
import com.example.cryptointeldashboard.data.Volatility
import com.example.cryptointeldashboard.data.VolumeTrend

object TradeSafetyEngine {

    fun calculateSafety(
        correlation: Correlation,
        tokenTrend: TrendDirection,
        btcTrend: TrendDirection,
        isStrongMomentum: Boolean,
        volumeTrend: VolumeTrend,
        volatility: Volatility
    ): Pair<Int, SafetyLevel> {
        var score = 0

        // 1. Correlation >= 0.85
        // We use the 7-day correlation (d7) as the primary baseline for mid-term safety
        if (correlation.d7 >= 0.85) {
            score += 30
        }

        // 2. Token trend = BTC trend
        if (tokenTrend == btcTrend && tokenTrend != TrendDirection.SIDEWAYS) {
            score += 20
        }

        // 3. Momentum = strong
        if (isStrongMomentum) {
            score += 20
        }

        // 4. Volume = increasing
        if (volumeTrend == VolumeTrend.INCREASING) {
            score += 15
        }

        // 5. Volatility = stable
        if (volatility == Volatility.STABLE) {
            score += 15
        }

        // Final Safety Level classification
        val level = when {
            score >= 80 -> SafetyLevel.SAFE
            score >= 50 -> SafetyLevel.CAUTION
            else -> SafetyLevel.AVOID
        }

        return Pair(score, level)
    }
}
