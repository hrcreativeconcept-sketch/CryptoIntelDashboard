package com.example.cryptointeldashboard.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cryptointeldashboard.data.Alert
import com.example.cryptointeldashboard.data.AlertType
import com.example.cryptointeldashboard.data.BTCFinalStatus
import com.example.cryptointeldashboard.data.BTCStatus
import com.example.cryptointeldashboard.data.SafetyLevel
import com.example.cryptointeldashboard.data.Token
import com.example.cryptointeldashboard.data.TrendDirection
import com.example.cryptointeldashboard.data.Volatility
import com.example.cryptointeldashboard.theme.*
import com.example.cryptointeldashboard.ui.main.DashboardViewModel

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onTokenSelected: (Token) -> Unit,
    modifier: Modifier = Modifier
) {
    val btcStatus by viewModel.btcStatus.collectAsStateWithLifecycle()
    val tokens by viewModel.watchlistTokens.collectAsStateWithLifecycle()
    val aiText by viewModel.aiExplanation.collectAsStateWithLifecycle()
    val selectedToken by viewModel.selectedToken.collectAsStateWithLifecycle()
    val alerts by viewModel.alertsLog.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    if (isLoading) {
        Box(
            modifier = modifier.fillMaxSize().background(DarkBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = NeonCyan)
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            // Title & Refresh
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Crypto Intel",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "BTC-Correlation & Safety Dashboard",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = { viewModel.refreshData() },
                        modifier = Modifier
                            .background(SurfaceDark, CircleShape)
                            .border(1.dp, BorderDark, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = NeonCyan
                        )
                    }
                }
            }

            // Error display if any
            if (error != null) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DangerRed.copy(alpha = 0.15f))
                            .border(1.dp, DangerRed.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(text = error!!, color = DangerRed, fontSize = 14.sp)
                    }
                }
            }

            // BTC Status Panel
            item {
                BTCStatusCard(status = btcStatus)
            }

            // Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Altcoin Watchlist",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${tokens.size}/5 Max",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            // Altcoin list
            items(tokens) { token ->
                WatchlistTokenRow(
                    token = token,
                    isSelected = selectedToken?.symbol == token.symbol,
                    onClick = {
                        viewModel.selectToken(token)
                        onTokenSelected(token)
                    }
                )
            }

            // AI Explanation Panel
            if (aiText.isNotEmpty()) {
                item {
                    Text(
                        text = "AI Market Analysis",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                item {
                    val activeAlert = alerts.firstOrNull { it.tokenId == selectedToken?.id && (it.type == AlertType.BUY_LIMIT || it.type == AlertType.SELL_LIMIT) }
                    if (activeAlert != null) {
                        ActiveSignalCard(alert = activeAlert)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                    AIExplanationCard(explanation = aiText, tokenName = selectedToken?.name ?: "Altcoin")
                }
            }
        }
    }
}

@Composable
fun BTCStatusCard(status: BTCStatus?) {
    if (status == null) return

    val statusColor = when (status.finalStatus) {
        BTCFinalStatus.SAFE -> SafetyGreen
        BTCFinalStatus.CAUTION -> WarningYellow
        BTCFinalStatus.UNSAFE -> DangerRed
    }

    // Glowing animation for background
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = statusColor,
                spotColor = statusColor
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(SurfaceDark, TranslucentGlass)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(statusColor.copy(alpha = pulseAlpha), BorderDark)
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Radial Safety Score Circle
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .drawBehind {
                            // Track
                            drawCircle(
                                color = BorderDark,
                                radius = size.minDimension / 2 - 4.dp.toPx(),
                                style = Stroke(width = 8.dp.toPx())
                            )
                            // Progress
                            drawArc(
                                color = statusColor,
                                startAngle = -90f,
                                sweepAngle = (status.safetyScore / 100f) * 360f,
                                useCenter = false,
                                style = Stroke(
                                    width = 8.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${status.safetyScore}",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                        Text(
                            text = "Score",
                            fontSize = 10.sp,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.width(20.dp))

                // Technical details
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "BTC / USDT",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(statusColor.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = status.finalStatus.name,
                                color = statusColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$${String.format("%,.2f", status.price)}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = "RSI (14)", fontSize = 10.sp, color = TextSecondary)
                            Text(
                                text = String.format("%.1f", status.rsi),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Column {
                            Text(text = "Trend", fontSize = 10.sp, color = TextSecondary)
                            Text(
                                text = status.trend.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (status.trend == TrendDirection.BULLISH) SafetyGreen else if (status.trend == TrendDirection.BEARISH) DangerRed else WarningYellow
                            )
                        }
                        Column {
                            Text(text = "Volatility", fontSize = 10.sp, color = TextSecondary)
                            Text(
                                text = status.volatility.name,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (status.volatility == Volatility.STABLE) SafetyGreen else WarningYellow
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WatchlistTokenRow(
    token: Token,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val levelColor = when (token.safetyLevel) {
        SafetyLevel.SAFE -> SafetyGreen
        SafetyLevel.CAUTION -> WarningYellow
        SafetyLevel.AVOID -> DangerRed
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = if (isSelected) listOf(SurfaceLightDark, SurfaceDark) else listOf(SurfaceDark, TranslucentGlass)
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (isSelected) listOf(NeonCyan, BorderLight) else listOf(BorderDark, BorderDark)
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Ticker & Full Name
            Column(modifier = Modifier.weight(1.5f)) {
                Text(
                    text = token.symbol,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = token.name,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            // Price & Change
            Column(
                modifier = Modifier.weight(1.3f),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = if (token.price > 0.0) "$${String.format("%,.2f", token.price)}" else "FROZEN",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = if (token.change24h > 0) "+${String.format("%.2f", token.change24h)}%" else "${String.format("%.2f", token.change24h)}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (token.change24h > 0) SafetyGreen else if (token.change24h < 0) DangerRed else TextSecondary
                )
            }

            // Mini Chart
            Box(
                modifier = Modifier
                    .weight(1.2f)
                    .height(30.dp)
                    .padding(horizontal = 8.dp)
            ) {
                SparklineChart(
                    data = token.priceHistory,
                    color = if (token.change24h >= 0) SafetyGreen else DangerRed
                )
            }

            // Correlation (7D)
            Column(
                modifier = Modifier.weight(1.2f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Corr (7D)",
                    fontSize = 9.sp,
                    color = TextSecondary
                )
                Text(
                    text = String.format("%.2f", token.correlation.d7),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (token.correlation.d7 >= 0.8) NeonCyan else TextPrimary
                )
            }

            // Safety Badge
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(levelColor.copy(alpha = 0.15f))
                    .padding(vertical = 4.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${token.safetyScore}",
                        color = levelColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = token.safetyLevel.name,
                        color = levelColor,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun SparklineChart(data: List<Double>, color: Color) {
    if (data.size < 2) return
    
    Canvas(modifier = Modifier.fillMaxSize()) {
        val min = data.minOrNull() ?: 0.0
        val max = data.maxOrNull() ?: 1.0
        val range = if (max - min == 0.0) 1.0 else max - min
        
        val width = size.width
        val height = size.height
        val stepX = width / (data.size - 1)
        
        val path = Path().apply {
            data.forEachIndexed { i, value ->
                val x = i * stepX
                val y = height - ((value - min) / range * height).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
        }
        
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun AIExplanationCard(explanation: String, tokenName: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = TranslucentGlass)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "AI Explanation",
                tint = NeonCyan,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "$tokenName Analysis Setup",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeonCyan
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = explanation,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = TextPrimary
                )
            }
        }
    }
}
