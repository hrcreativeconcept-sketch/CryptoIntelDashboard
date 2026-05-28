package com.example.cryptointeldashboard.logic

import com.example.cryptointeldashboard.data.TrendDirection
import com.example.cryptointeldashboard.data.VolumeTrend

data class MomentumMetrics(
    val momentumStrength: Double, // 0 - 100
    val amplification: Double,
    val isStrongMomentum: Boolean,
    val isHealthyPullback: Boolean,
    val isContinuationSetup: Boolean,
    val stateDescription: String
)

object MomentumEngine {

    fun evaluateMomentum(
        tokenCloses: List<Double>,
        tokenVolumes: List<Double>,
        btcCloses: List<Double>,
        tokenChange24h: Double,
        btcChange24h: Double
    ): MomentumMetrics {
        if (tokenCloses.size < 50 || tokenVolumes.size < 20) {
            return MomentumMetrics(
                momentumStrength = 50.0,
                amplification = 1.0,
                isStrongMomentum = false,
                isHealthyPullback = false,
                isContinuationSetup = false,
                stateDescription = "Insufficient data"
            )
        }

        val lastPrice = tokenCloses.last()
        val rsi = TechnicalAnalysisUtils.calculateRSI(tokenCloses, 14)
        
        // Calculate EMAs
        val ema20List = TechnicalAnalysisUtils.calculateEMA(tokenCloses, 20)
        val ema50List = TechnicalAnalysisUtils.calculateEMA(tokenCloses, 50)
        val ema20 = ema20List.last()
        val ema50 = ema50List.last()

        // Volume trend
        val currentVolume = tokenVolumes.last()
        val prevVolumesAvg = tokenVolumes.dropLast(1).takeLast(5).average()
        val volumeTrend = if (currentVolume > 1.2 * prevVolumesAvg) {
            VolumeTrend.INCREASING
        } else if (currentVolume < 0.8 * prevVolumesAvg) {
            VolumeTrend.DECREASING
        } else {
            VolumeTrend.NEUTRAL
        }

        // 1. Amplification
        val amplification = if (Math.abs(btcChange24h) > 0.01) {
            tokenChange24h / btcChange24h
        } else {
            tokenChange24h // Fallback to token's own performance if BTC is dead flat
        }

        // 2. Strong Momentum Conditions
        val isStrongMomentum = ema20 > ema50 && rsi > 55 && volumeTrend == VolumeTrend.INCREASING

        // 3. Healthy Pullback Conditions
        // Retraces close to EMA20 (within 2%), RSI between 40-50
        val distToEma20 = Math.abs(lastPrice - ema20) / ema20
        val isHealthyPullback = distToEma20 < 0.02 && rsi in 40.0..52.0

        // 4. Continuation Setup
        // Price above EMA20, EMA20 > EMA50, and recent bounce (current close > open, where open is represented by previous close)
        val isContinuationSetup = lastPrice > ema20 && ema20 > ema50 && lastPrice > tokenCloses[tokenCloses.size - 2] && rsi in 50.0..62.0

        // 5. Momentum Strength Score (0 to 100)
        var score = 50.0
        if (ema20 > ema50) score += 15.0
        if (rsi > 55) score += 15.0
        if (volumeTrend == VolumeTrend.INCREASING) score += 10.0
        if (tokenChange24h > 0) score += 10.0
        
        // Adjust for extreme overbought/oversold
        if (rsi > 70) score -= 15.0 // Cooling off
        if (rsi < 30) score -= 20.0 // Strong bearish momentum
        
        score = score.coerceIn(0.0, 100.0)

        val stateDescription = when {
            isStrongMomentum -> "Strong Momentum Aligned"
            isHealthyPullback -> "Healthy Pullback to EMA20"
            isContinuationSetup -> "Continuation Setup (Bounce)"
            rsi > 70 -> "Overbought - Weakening Momentum"
            rsi < 30 -> "Oversold - Downtrend"
            else -> "Consolidating"
        }

        return MomentumMetrics(
            momentumStrength = score,
            amplification = amplification,
            isStrongMomentum = isStrongMomentum,
            isHealthyPullback = isHealthyPullback,
            isContinuationSetup = isContinuationSetup,
            stateDescription = stateDescription
        )
    }
}
