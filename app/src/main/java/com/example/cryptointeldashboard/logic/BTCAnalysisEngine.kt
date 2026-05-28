package com.example.cryptointeldashboard.logic

import com.example.cryptointeldashboard.data.BTCFinalStatus
import com.example.cryptointeldashboard.data.BTCStatus
import com.example.cryptointeldashboard.data.BreakoutStatus
import com.example.cryptointeldashboard.data.EmaAlignment
import com.example.cryptointeldashboard.data.TrendDirection
import com.example.cryptointeldashboard.data.Volatility

object BTCAnalysisEngine {

    fun analyzeBTC(
        closes: List<Double>,
        volumes: List<Double>,
        highs: List<Double>,
        lows: List<Double>
    ): BTCStatus {
        if (closes.size < 200 || volumes.size < 20 || highs.size < 14 || lows.size < 14) {
            // Insufficient data fallback
            return BTCStatus(
                trend = TrendDirection.SIDEWAYS,
                volumeStrength = "neutral",
                volatility = Volatility.STABLE,
                emaAlignment = EmaAlignment.MIXED,
                rsi = 50.0,
                breakoutStatus = BreakoutStatus.RANGE,
                safetyScore = 40,
                finalStatus = BTCFinalStatus.UNSAFE,
                price = closes.lastOrNull() ?: 0.0
            )
        }

        val lastPrice = closes.last()

        // 1. Calculate EMAs
        val ema20List = TechnicalAnalysisUtils.calculateEMA(closes, 20)
        val ema50List = TechnicalAnalysisUtils.calculateEMA(closes, 50)
        val ema200List = TechnicalAnalysisUtils.calculateEMA(closes, 200)

        val ema20 = ema20List.last()
        val ema50 = ema50List.last()
        val ema200 = ema200List.last()

        // Trend Direction
        val trend = if (ema20 > ema50 && ema50 > ema200) {
            TrendDirection.BULLISH
        } else if (ema20 < ema50 && ema50 < ema200) {
            TrendDirection.BEARISH
        } else {
            TrendDirection.SIDEWAYS
        }

        // EMA Alignment
        val emaAlignment = if (ema20 > ema50 && ema50 > ema200) {
            EmaAlignment.BULLISH
        } else if (ema20 < ema50 && ema50 < ema200) {
            EmaAlignment.BEARISH
        } else {
            EmaAlignment.MIXED
        }

        // 2. Volume Strength
        val currentVolume = volumes.last()
        val volumeSlice = volumes.takeLast(20)
        val avgVolume20 = volumeSlice.average()
        
        val volumeStrength = if (currentVolume > 1.5 * avgVolume20) {
            "strong"
        } else if (currentVolume < 0.7 * avgVolume20) {
            "weak"
        } else {
            "neutral"
        }

        // 3. Volatility
        val atrList = TechnicalAnalysisUtils.calculateATR(highs, lows, closes, 14)
        val currentAtr = atrList.last()
        val avgAtr14 = atrList.takeLast(14).average()

        val volatility = if (currentAtr > 1.8 * avgAtr14) {
            Volatility.HIGH
        } else {
            Volatility.STABLE
        }

        // 4. RSI
        val rsi = TechnicalAnalysisUtils.calculateRSI(closes, 14)

        // 5. Breakout / Retest Status
        // Simple logic: if price is above highest close of last 20 periods (minus current), it's a breakout
        // If price is retesting the EMA50 or EMA20 (within 1% range), it's a retest
        val previousCloses20 = closes.dropLast(1).takeLast(20)
        val maxClose20 = previousCloses20.maxOrNull() ?: lastPrice
        
        val breakoutStatus = if (lastPrice > maxClose20) {
            BreakoutStatus.BREAKOUT
        } else if (Math.abs(lastPrice - ema50) / ema50 < 0.015 || Math.abs(lastPrice - ema20) / ema20 < 0.015) {
            BreakoutStatus.RETEST
        } else {
            BreakoutStatus.RANGE
        }

        // 6. Safety Score Calculation
        var score = 0
        if (trend == TrendDirection.BULLISH || trend == TrendDirection.BEARISH) score += 20
        if (volumeStrength == "strong") score += 15
        if (volatility == Volatility.STABLE) score += 15
        if (emaAlignment == EmaAlignment.BULLISH || emaAlignment == EmaAlignment.BEARISH) score += 20
        if (rsi in 40.0..60.0) score += 15
        if (breakoutStatus == BreakoutStatus.BREAKOUT || breakoutStatus == BreakoutStatus.RETEST) score += 15

        // Final BTC Status
        val finalStatus = if (trend == TrendDirection.SIDEWAYS) {
            BTCFinalStatus.UNSAFE
        } else if (score >= 75) {
            BTCFinalStatus.SAFE
        } else if (score >= 50) {
            BTCFinalStatus.CAUTION
        } else {
            BTCFinalStatus.UNSAFE
        }

        val pctChange24h = if (closes.size >= 24) {
            val yesterdayPrice = closes[closes.size - 24]
            ((lastPrice - yesterdayPrice) / yesterdayPrice) * 100.0
        } else {
            0.0
        }

        return BTCStatus(
            trend = trend,
            volumeStrength = volumeStrength,
            volatility = volatility,
            emaAlignment = emaAlignment,
            rsi = rsi,
            breakoutStatus = breakoutStatus,
            safetyScore = score,
            finalStatus = finalStatus,
            price = lastPrice,
            change24h = pctChange24h
        )
    }
}
