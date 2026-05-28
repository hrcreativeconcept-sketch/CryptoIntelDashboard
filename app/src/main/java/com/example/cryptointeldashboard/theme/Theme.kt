package com.example.cryptointeldashboard.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CustomDarkColorScheme = darkColorScheme(
    primary = NeonAmber,
    secondary = SafetyGreen,
    tertiary = WarningOrange,
    background = DarkBackground,
    surface = SurfaceDark,
    onPrimary = DarkBackground,
    onSecondary = DarkBackground,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    error = DangerRed
)

@Composable
fun CryptoIntelDashboardTheme(
    content: @Composable () -> Unit,
) {
    // We enforce our custom designed fintech dark mode uniformly
    MaterialTheme(
        colorScheme = CustomDarkColorScheme,
        typography = Typography,
        content = content
    )
}
