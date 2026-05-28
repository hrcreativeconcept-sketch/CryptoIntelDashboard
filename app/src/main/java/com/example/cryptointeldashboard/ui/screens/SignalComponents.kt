package com.example.cryptointeldashboard.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cryptointeldashboard.data.Alert
import com.example.cryptointeldashboard.data.AlertType
import com.example.cryptointeldashboard.theme.*

@Composable
fun ActiveSignalCard(alert: Alert) {
    val color = if (alert.type == AlertType.BUY_LIMIT) SafetyGreen else DangerRed
    val typeText = if (alert.type == AlertType.BUY_LIMIT) "BUY LIMIT" else "SELL LIMIT"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, color.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ACTIVE SIGNAL: $typeText",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = color
                )
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SignalMetric(label = "ENTRY", value = alert.entryPrice, color = TextPrimary)
                SignalMetric(label = "TAKE PROFIT", value = alert.takeProfit, color = SafetyGreen)
                SignalMetric(label = "STOP LOSS", value = alert.stopLoss, color = DangerRed)
            }
        }
    }
}

@Composable
private fun SignalMetric(label: String, value: Double?, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
        Text(
            text = if (value != null) "$${String.format("%.4f", value)}" else "N/A",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
    }
}
