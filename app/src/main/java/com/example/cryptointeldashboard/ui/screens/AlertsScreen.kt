package com.example.cryptointeldashboard.ui.screens

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cryptointeldashboard.data.Alert
import com.example.cryptointeldashboard.data.AlertType
import com.example.cryptointeldashboard.theme.*
import com.example.cryptointeldashboard.ui.main.DashboardViewModel

@Composable
fun AlertsScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val alerts by viewModel.alertsLog.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Screen Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Trade Signals",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Automated market structure logs",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
                if (alerts.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.clearAlerts() },
                        modifier = Modifier
                            .background(SurfaceDark, CircleShape)
                            .border(1.dp, BorderDark, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear Alerts",
                            tint = DangerRed
                        )
                    }
                }
            }
        }

        // Empty State
        if (alerts.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillParentMaxHeight(0.7f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = BorderLight,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "No active trade logs",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Signals appear when BTC and watchlist targets align.",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                    }
                }
            }
        }

        // Alert Items
        items(alerts) { alert ->
            AlertItemCard(alert = alert)
        }
    }
}

@Composable
fun AlertItemCard(alert: Alert) {
    val (color, typeText) = when (alert.type) {
        AlertType.BUY_LIMIT -> Pair(SafetyGreen, "BUY LIMIT")
        AlertType.SELL_LIMIT -> Pair(DangerRed, "SELL LIMIT")
        AlertType.WAIT -> Pair(WarningYellow, "AWAIT SIGNAL")
        AlertType.NO_SAFE_TRADE -> Pair(TextSecondary, "SYSTEM FREEZE")
    }

    val relativeTime = DateUtils.getRelativeTimeSpanString(
        alert.timestamp,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS
    ).toString()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TranslucentGlass)
            .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Signal dot indicator
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
                    .padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (alert.type == AlertType.NO_SAFE_TRADE) "Global Notice" else "${alert.tokenSymbol} Signal",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = relativeTime,
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(color.copy(alpha = 0.12f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = typeText,
                        color = color,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = alert.reason,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextPrimary
                )

                if (alert.entryPrice != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(color.copy(alpha = 0.08f))
                            .border(1.dp, color.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (alert.type == AlertType.SELL_LIMIT) "TARGET EXIT:" else "LIMIT ENTRY:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$${String.format("%,.4f", alert.entryPrice)}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                    }
                }

                if (alert.takeProfit != null && alert.stopLoss != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Take Profit
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(SafetyGreen.copy(alpha = 0.1f))
                                .padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("TP:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = SafetyGreen)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$${String.format("%,.4f", alert.takeProfit)}", fontSize = 11.sp, color = TextPrimary)
                        }
                        // Stop Loss
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(DangerRed.copy(alpha = 0.1f))
                                .padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("SL:", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = DangerRed)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("$${String.format("%,.4f", alert.stopLoss)}", fontSize = 11.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }
    }
}
