package com.example.cryptointeldashboard.logic

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.sqrt

object TechnicalAnalysisUtils {

    /**
     * Calculates Exponential Moving Average (EMA) for a given period.
     * Returns a list of EMA values matching the length of the input [prices].
     */
    fun calculateEMA(prices: List<Double>, period: Int): List<Double> {
        if (prices.size < period) return List(prices.size) { prices.lastOrNull() ?: 0.0 }
        
        val ema = ArrayList<Double>(prices.size)
        val k = 2.0 / (period + 1)
        
        // Initial Simple Moving Average (SMA) as the first EMA seed
        var sma = 0.0
        for (i in 0 until period) {
            sma += prices[i]
        }
        sma /= period
        
        // Fill initial values before the period with SMA
        for (i in 0 until period - 1) {
            ema.add(prices[i])
        }
        ema.add(sma)
        
        // Calculate remaining EMA values
        var prevEma = sma
        for (i in period until prices.size) {
            val currentEma = prices[i] * k + prevEma * (1 - k)
            ema.add(currentEma)
            prevEma = currentEma
        }
        
        return ema
    }

    /**
     * Calculates Relative Strength Index (RSI) for a 14-period window.
     */
    fun calculateRSI(prices: List<Double>, period: Int = 14): Double {
        if (prices.size <= period) return 50.0 // Neutral fallback

        var avgGain = 0.0
        var avgLoss = 0.0

        // Initial 14-period average gain/loss
        for (i in 1..period) {
            val change = prices[i] - prices[i - 1]
            if (change > 0) {
                avgGain += change
            } else {
                avgLoss += abs(change)
            }
        }
        avgGain /= period
        avgLoss /= period

        // Wilder's smoothing technique for remaining prices
        for (i in (period + 1) until prices.size) {
            val change = prices[i] - prices[i - 1]
            val gain = if (change > 0) change else 0.0
            val loss = if (change < 0) abs(change) else 0.0

            avgGain = (avgGain * (period - 1) + gain) / period
            avgLoss = (avgLoss * (period - 1) + loss) / period
        }

        if (avgLoss == 0.0) return 100.0
        val rs = avgGain / avgLoss
        return 100.0 - (100.0 / (1.0 + rs))
    }

    /**
     * Calculates Average True Range (ATR) over a 14-period window.
     * Requires lists of high, low, and close prices.
     */
    fun calculateATR(highs: List<Double>, lows: List<Double>, closes: List<Double>, period: Int = 14): List<Double> {
        val size = closes.size
        if (size <= 1) return List(size) { 0.0 }

        val tr = ArrayList<Double>(size)
        tr.add(highs[0] - lows[0]) // First TR is just high - low

        for (i in 1 until size) {
            val tr1 = highs[i] - lows[i]
            val tr2 = abs(highs[i] - closes[i - 1])
            val tr3 = abs(lows[i] - closes[i - 1])
            tr.add(max(tr1, max(tr2, tr3)))
        }

        val atr = ArrayList<Double>(size)
        if (size < period) {
            return List(size) { tr.average() }
        }

        // Initial ATR is the average of first 14 TRs
        var initialAtr = 0.0
        for (i in 0 until period) {
            initialAtr += tr[i]
        }
        initialAtr /= period

        for (i in 0 until period - 1) {
            atr.add(initialAtr)
        }
        atr.add(initialAtr)

        // Wilder's smoothing for ATR
        var prevAtr = initialAtr
        for (i in period until size) {
            val currentAtr = (prevAtr * (period - 1) + tr[i]) / period
            atr.add(currentAtr)
            prevAtr = currentAtr
        }

        return atr
    }

    /**
     * Calculates Pearson Correlation Coefficient on log returns of two lists of prices.
     * The lists [prices1] and [prices2] must be aligned in time and have the same size.
     */
    fun calculatePearsonCorrelation(prices1: List<Double>, prices2: List<Double>): Double {
        if (prices1.size != prices2.size || prices1.size < 3) return 0.0

        // Calculate log returns
        val returns1 = ArrayList<Double>(prices1.size - 1)
        val returns2 = ArrayList<Double>(prices2.size - 1)

        for (i in 1 until prices1.size) {
            // Avoid division by zero
            val p1_prev = if (prices1[i - 1] == 0.0) 0.0001 else prices1[i - 1]
            val p1_curr = if (prices1[i] == 0.0) 0.0001 else prices1[i]
            val p2_prev = if (prices2[i - 1] == 0.0) 0.0001 else prices2[i - 1]
            val p2_curr = if (prices2[i] == 0.0) 0.0001 else prices2[i]

            returns1.add(ln(p1_curr / p1_prev))
            returns2.add(ln(p2_curr / p2_prev))
        }

        val mean1 = returns1.average()
        val mean2 = returns2.average()

        var num = 0.0
        var den1 = 0.0
        var den2 = 0.0

        for (i in returns1.indices) {
            val diff1 = returns1[i] - mean1
            val diff2 = returns2[i] - mean2

            num += diff1 * diff2
            den1 += diff1 * diff1
            den2 += diff2 * diff2
        }

        val den = sqrt(den1 * den2)
        if (den == 0.0) return 0.0

        return (num / den).coerceIn(-1.0, 1.0)
    }
}
