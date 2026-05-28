package com.example.cryptointeldashboard.logic

import com.example.cryptointeldashboard.data.Alert
import com.example.cryptointeldashboard.data.AlertType
import com.example.cryptointeldashboard.data.BTCFinalStatus
import com.example.cryptointeldashboard.data.BTCStatus
import com.example.cryptointeldashboard.data.SafetyLevel
import com.example.cryptointeldashboard.data.Token
import com.example.cryptointeldashboard.data.TrendDirection
import com.example.cryptointeldashboard.data.VolumeTrend

object AlertEngine {

    fun evaluateAlert(
        btcStatus: BTCStatus,
        token: Token,
        isPullbackOrRetest: Boolean,
        volumeTrend: VolumeTrend,
        rsi: Double,
        suggestedEntry: Double? = null,
        atr: Double? = null
    ): Alert? {
        val timestamp = System.currentTimeMillis()

        // 1. NO SAFE TRADE (BTC SIDEWAYS)
        if (btcStatus.trend == TrendDirection.SIDEWAYS) {
            return Alert(
                tokenId = token.id,
                tokenSymbol = token.symbol,
                type = AlertType.NO_SAFE_TRADE,
                reason = "Bitcoin is currently in a SIDEWAYS range. No safe trades are permitted until a trend (Bullish/Bearish) is established.",
                timestamp = timestamp
            )
        }

        // 2. BUY LIMIT
        if (btcStatus.finalStatus == BTCFinalStatus.SAFE && 
            token.safetyLevel == SafetyLevel.SAFE && 
            isPullbackOrRetest && 
            token.correlation.d7 >= 0.85) {
            
            // Calculate TP/SL if we have an entry and ATR
            var tp: Double? = null
            var sl: Double? = null
            
            if (suggestedEntry != null && atr != null) {
                // Rule: SL = Entry - 1.5 * ATR (Volatility based)
                // Rule: TP = Entry + 3.0 * ATR (2:1 Reward-to-Risk)
                sl = suggestedEntry - (1.5 * atr)
                tp = suggestedEntry + (3.0 * atr)
            }
            
            val entryDesc = if (suggestedEntry != null) " Suggested Entry: $${String.format("%,.4f", suggestedEntry)}" else ""
            
            return Alert(
                tokenId = token.id,
                tokenSymbol = token.symbol,
                type = AlertType.BUY_LIMIT,
                reason = "BTC is SAFE & ${token.name} is in a healthy pullback/retest zone with high 7D correlation (${String.format("%.2f", token.correlation.d7)}). Excellent momentum entry point.$entryDesc",
                timestamp = timestamp,
                entryPrice = suggestedEntry,
                takeProfit = tp,
                stopLoss = sl
            )
        }

        // 3. SELL LIMIT
        // Momentum weakening, RSI > 70, Volume decreasing
        if (rsi > 70.0 && volumeTrend == VolumeTrend.DECREASING) {
            var tp: Double? = null
            var sl: Double? = null
            
            if (atr != null) {
                // Rule: SL = Price + 1.5 * ATR (Buyback protection)
                // Rule: TP = Price - 3.0 * ATR (Correction support target)
                sl = token.price + (1.5 * atr)
                tp = token.price - (3.0 * atr)
            }

            return Alert(
                tokenId = token.id,
                tokenSymbol = token.symbol,
                type = AlertType.SELL_LIMIT,
                reason = "Momentum is weakening. ${token.name} is overbought (RSI: ${String.format("%.1f", rsi)}) on decreasing volume. Capital protection advised. Suggested Exit: $${String.format("%,.4f", token.price)}",
                timestamp = timestamp,
                entryPrice = token.price,
                takeProfit = tp,
                stopLoss = sl
            )
        }

        // 4. WAIT
        // BTC = CAUTION, Token = CAUTION
        if (btcStatus.finalStatus == BTCFinalStatus.CAUTION || token.safetyLevel == SafetyLevel.CAUTION) {
            return Alert(
                tokenId = token.id,
                tokenSymbol = token.symbol,
                type = AlertType.WAIT,
                reason = "Market in transition. BTC is ${btcStatus.finalStatus} (Score: ${btcStatus.safetyScore}) and ${token.name} safety level is ${token.safetyLevel}. Awaiting structural resolution.",
                timestamp = timestamp
            )
        }

        return null
    }
}
