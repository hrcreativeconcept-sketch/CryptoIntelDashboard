package com.example.cryptointeldashboard.data

import kotlinx.serialization.Serializable

@Serializable
enum class VolumeTrend { 
    @Serializable(with = VolumeTrendSerializer::class) INCREASING, 
    @Serializable(with = VolumeTrendSerializer::class) DECREASING, 
    @Serializable(with = VolumeTrendSerializer::class) NEUTRAL 
}

@Serializable
enum class TrendDirection { BULLISH, BEARISH, SIDEWAYS }

@Serializable
enum class Volatility { STABLE, HIGH }

@Serializable
enum class EmaAlignment { BULLISH, BEARISH, MIXED }

@Serializable
enum class BreakoutStatus { BREAKOUT, RETEST, RANGE }

@Serializable
enum class SafetyLevel { SAFE, CAUTION, AVOID }

@Serializable
enum class BTCFinalStatus { SAFE, CAUTION, UNSAFE }

@Serializable
enum class AlertType { BUY_LIMIT, SELL_LIMIT, WAIT, NO_SAFE_TRADE }

@Serializable
data class Correlation(
    val h24: Double,
    val d7: Double,
    val d30: Double
)

@Serializable
data class Token(
    val id: String,
    val symbol: String,
    val name: String,
    val price: Double,
    val change24h: Double,
    val rsi: Double,
    val volumeTrend: VolumeTrend,
    val trendDirection: TrendDirection,
    val momentumStrength: Double,
    val correlation: Correlation,
    val safetyLevel: SafetyLevel,
    val safetyScore: Int = 50,
    val priceHistory: List<Double> = emptyList()
)

@Serializable
data class BTCStatus(
    val trend: TrendDirection,
    val volumeStrength: String, // "strong" | "weak" | "neutral"
    val volatility: Volatility,
    val emaAlignment: EmaAlignment,
    val rsi: Double,
    val breakoutStatus: BreakoutStatus,
    val safetyScore: Int,
    val finalStatus: BTCFinalStatus,
    val price: Double = 0.0,
    val change24h: Double = 0.0
)

@Serializable
data class Alert(
    val tokenId: String,
    val tokenSymbol: String,
    val type: AlertType,
    val reason: String,
    val timestamp: Long,
    val entryPrice: Double? = null,
    val takeProfit: Double? = null,
    val stopLoss: Double? = null
)

// Helper serializer for VolumeTrend to match string formats "increasing", "decreasing", "neutral"
object VolumeTrendSerializer : kotlinx.serialization.KSerializer<VolumeTrend> {
    override val descriptor = kotlinx.serialization.descriptors.PrimitiveSerialDescriptor("VolumeTrend", kotlinx.serialization.descriptors.PrimitiveKind.STRING)
    override fun serialize(encoder: kotlinx.serialization.encoding.Encoder, value: VolumeTrend) {
        encoder.encodeString(value.name.lowercase())
    }
    override fun deserialize(decoder: kotlinx.serialization.encoding.Decoder): VolumeTrend {
        return try {
            VolumeTrend.valueOf(decoder.decodeString().uppercase())
        } catch (e: Exception) {
            VolumeTrend.NEUTRAL
        }
    }
}
