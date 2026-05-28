package com.example.cryptointeldashboard.ui.screens

import android.webkit.WebView
import android.webkit.WebViewClient
import android.view.ViewGroup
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.cryptointeldashboard.data.Alert
import com.example.cryptointeldashboard.data.AlertType
import com.example.cryptointeldashboard.data.Correlation
import com.example.cryptointeldashboard.data.SafetyLevel
import com.example.cryptointeldashboard.data.Token
import com.example.cryptointeldashboard.data.TrendDirection
import com.example.cryptointeldashboard.data.VolumeTrend
import com.example.cryptointeldashboard.logic.CorrelationEngine
import com.example.cryptointeldashboard.logic.MomentumMetrics
import com.example.cryptointeldashboard.theme.*
import com.example.cryptointeldashboard.ui.main.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TokenDetailScreen(
    viewModel: DashboardViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val token by viewModel.selectedToken.collectAsStateWithLifecycle()
    val momentum by viewModel.selectedTokenMomentum.collectAsStateWithLifecycle()
    val btcStatus by viewModel.btcStatus.collectAsStateWithLifecycle()
    val alerts by viewModel.alertsLog.collectAsStateWithLifecycle()

    var activeInterval by remember { mutableStateOf("60") } // Default is 1H ("60")

    if (token == null) {
        Box(
            modifier = modifier.fillMaxSize().background(DarkBackground),
            contentAlignment = Alignment.Center
        ) {
            Text("No token selected", color = TextSecondary)
        }
        return
    }

    val activeToken = token!!

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "${activeToken.name} Detail",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${activeToken.symbol} / USDT",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = NeonCyan
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        modifier = modifier.background(DarkBackground)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Live TradingView Chart View with timeframe selectors
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Timeframe Selectors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Timeframe: ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        TimeframeChip(label = "1H", isSelected = activeInterval == "60", onClick = { activeInterval = "60" })
                        Spacer(modifier = Modifier.width(4.dp))
                        TimeframeChip(label = "2H", isSelected = activeInterval == "120", onClick = { activeInterval = "120" })
                        Spacer(modifier = Modifier.width(4.dp))
                        TimeframeChip(label = "4H", isSelected = activeInterval == "240", onClick = { activeInterval = "240" })
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .border(1.dp, BorderDark, RoundedCornerShape(12.dp)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        TradingViewWebView(symbol = activeToken.symbol, interval = activeInterval)
                    }
                }
            }

            // Correlation Panel
            item {
                Text(
                    text = "Pearson Correlation with BTC",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            item {
                CorrelationPanel(correlation = activeToken.correlation)
            }

            // Active Signal Panel
            item {
                val activeAlert = alerts.firstOrNull { it.tokenId == activeToken.id && (it.type == AlertType.BUY_LIMIT || it.type == AlertType.SELL_LIMIT) }
                if (activeAlert != null) {
                    Text(
                        text = "Current Recommended Signal",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ActiveSignalCard(alert = activeAlert)
                }
            }

            // Momentum Panel
            item {
                Text(
                    text = "Momentum & Strength Signals",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            item {
                MomentumPanel(momentum = momentum, token = activeToken)
            }

            // Safety Analysis
            item {
                Text(
                    text = "Trade Safety Analysis",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            item {
                SafetyAnalysisCard(token = activeToken, momentum = momentum, btcTrend = btcStatus?.trend ?: TrendDirection.SIDEWAYS)
            }
        }
    }
}

@Composable
fun TimeframeChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) NeonCyan.copy(alpha = 0.15f) else TranslucentGlass)
            .border(
                width = 1.dp,
                color = if (isSelected) NeonCyan else BorderDark,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) NeonCyan else TextSecondary
        )
    }
}

@Composable
fun TradingViewWebView(symbol: String, interval: String) {
    val cleanSymbol = when (symbol.uppercase()) {
        "RNDR" -> "RENDER" // Support name migrations
        else -> symbol
    }

    val htmlString = """
        <!DOCTYPE html>
        <html>
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
          <style>
            body, html { margin: 0; padding: 0; width: 100%; height: 100%; background-color: #0C0B0A; overflow: hidden; }
            #tradingview_chart { width: 100%; height: 100vh; }
          </style>
        </head>
        <body>
          <div id="tradingview_chart"></div>
          <script type="text/javascript" src="https://s3.tradingview.com/tv.js"></script>
          <script type="text/javascript">
            new TradingView.widget({
              "autosize": true,
              "symbol": "BINANCE:${cleanSymbol}USDT",
              "interval": "$interval",
              "timezone": "Etc/UTC",
              "theme": "dark",
              "style": "1",
              "locale": "en",
              "toolbar_bg": "#0C0B0A",
              "enable_publishing": false,
              "hide_top_toolbar": false,
              "hide_legend": false,
              "save_image": false,
              "container_id": "tradingview_chart"
            });
          </script>
        </body>
        </html>
    """.trimIndent()

    AndroidView(
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.useWideViewPort = true
                settings.loadWithOverviewMode = true
                setBackgroundColor(0xFF0C0B0A.toInt())
                loadDataWithBaseURL("https://s3.tradingview.com", htmlString, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            // Use a dynamic tag to prevent reloading unless symbol OR timeframe has changed
            val currentKey = webView.tag as? Pair<String, String>
            if (currentKey == null || currentKey.first != cleanSymbol || currentKey.second != interval) {
                webView.tag = Pair(cleanSymbol, interval)
                webView.loadDataWithBaseURL("https://s3.tradingview.com", htmlString, "text/html", "UTF-8", null)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
fun CorrelationPanel(correlation: Correlation) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TranslucentGlass)
            .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CorrelationMetricColumn(label = "24H", value = correlation.h24)
            CorrelationMetricColumn(label = "7D (Primary)", value = correlation.d7, isPrimary = true)
            CorrelationMetricColumn(label = "30D", value = correlation.d30)
        }
    }
}

@Composable
fun CorrelationMetricColumn(label: String, value: Double, isPrimary: Boolean = false) {
    val strengthText = CorrelationEngine.getStrengthText(value)
    val color = when {
        Math.abs(value) >= 0.85 -> NeonCyan
        Math.abs(value) >= 0.70 -> SafetyGreen
        Math.abs(value) >= 0.50 -> WarningYellow
        else -> DangerRed
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (isPrimary) {
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(SurfaceLightDark)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        } else {
            Modifier
        }
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isPrimary) NeonCyan else TextSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = String.format("%.2f", value),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = strengthText,
            fontSize = 10.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun MomentumPanel(momentum: MomentumMetrics?, token: Token) {
    if (momentum == null) return

    val levelColor = when {
        momentum.momentumStrength >= 75 -> SafetyGreen
        momentum.momentumStrength >= 50 -> WarningYellow
        else -> DangerRed
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TranslucentGlass)
            .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Momentum Rating", fontSize = 11.sp, color = TextSecondary)
                    Text(momentum.stateDescription, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(levelColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${momentum.momentumStrength.toInt()}/100",
                        color = levelColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider(color = BorderDark)

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Amplification (vs BTC)", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = if (momentum.amplification > 0) "+${String.format("%.2f", momentum.amplification)}x" else "${String.format("%.2f", momentum.amplification)}x",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (momentum.amplification >= 1.0) SafetyGreen else TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("RSI (14)", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = String.format("%.1f", token.rsi),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (token.rsi > 70) DangerRed else if (token.rsi < 30) WarningYellow else TextPrimary
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Volume Trend", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = token.volumeTrend.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (token.volumeTrend == VolumeTrend.INCREASING) SafetyGreen else if (token.volumeTrend == VolumeTrend.DECREASING) DangerRed else TextPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Trend Alignment", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = token.trendDirection.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (token.trendDirection == TrendDirection.BULLISH) SafetyGreen else if (token.trendDirection == TrendDirection.BEARISH) DangerRed else WarningYellow
                    )
                }
            }
        }
    }
}

@Composable
fun SafetyAnalysisCard(token: Token, momentum: MomentumMetrics?, btcTrend: TrendDirection) {
    if (momentum == null) return

    val levelColor = when (token.safetyLevel) {
        SafetyLevel.SAFE -> SafetyGreen
        SafetyLevel.CAUTION -> WarningYellow
        SafetyLevel.AVOID -> DangerRed
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(TranslucentGlass)
            .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recommendation Rating",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(levelColor.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${token.safetyScore}/100 | ${token.safetyLevel.name}",
                        color = levelColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            HorizontalDivider(color = BorderDark)

            Text("Setup Checklist", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)

            ChecklistItem(label = "Highly correlated to Bitcoin (7D ≥ 0.80)", checked = token.correlation.d7 >= 0.80)
            ChecklistItem(label = "Trend Direction aligns with BTC", checked = token.trendDirection == btcTrend && token.trendDirection != TrendDirection.SIDEWAYS)
            ChecklistItem(label = "Momentum is strong or pullbacks stable", checked = momentum.isStrongMomentum || momentum.isHealthyPullback || momentum.isContinuationSetup)
            ChecklistItem(label = "RSI out of extreme danger bounds (30 - 70)", checked = token.rsi in 30.0..70.0)
            ChecklistItem(label = "Volume support exists", checked = token.volumeTrend != VolumeTrend.DECREASING)
        }
    }
}

@Composable
fun ChecklistItem(label: String, checked: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = if (checked) SafetyGreen else BorderDark,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = if (checked) TextPrimary else TextSecondary
        )
    }
}
