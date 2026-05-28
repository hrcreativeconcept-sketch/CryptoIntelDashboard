package com.example.cryptointeldashboard.ui.main

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import com.example.cryptointeldashboard.theme.*
import com.example.cryptointeldashboard.ui.screens.AlertsScreen
import com.example.cryptointeldashboard.ui.screens.DashboardScreen
import com.example.cryptointeldashboard.ui.screens.SettingsScreen
import com.example.cryptointeldashboard.ui.screens.TokenDetailScreen

enum class MainTab {
    DASHBOARD, SIGNALS, SETTINGS
}

@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val dashboardViewModel: DashboardViewModel = viewModel {
        DashboardViewModel(context.applicationContext as android.app.Application)
    }

    var currentTab by remember { mutableStateOf(MainTab.DASHBOARD) }
    var inTokenDetail by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            // Only show bottom navigation when not in the Token Detail full-screen view
            if (!inTokenDetail) {
                FrostedBottomNavigationBar(
                    selectedTab = currentTab,
                    onTabSelected = { tab ->
                        currentTab = tab
                    }
                )
            }
        },
        containerColor = DarkBackground,
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (inTokenDetail) {
                TokenDetailScreen(
                    viewModel = dashboardViewModel,
                    onBack = { inTokenDetail = false }
                )
            } else {
                when (currentTab) {
                    MainTab.DASHBOARD -> {
                        DashboardScreen(
                            viewModel = dashboardViewModel,
                            onTokenSelected = { token ->
                                inTokenDetail = true
                            }
                        )
                    }
                    MainTab.SIGNALS -> {
                        AlertsScreen(viewModel = dashboardViewModel)
                    }
                    MainTab.SETTINGS -> {
                        SettingsScreen(viewModel = dashboardViewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun FrostedBottomNavigationBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(64.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(TranslucentGlass)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(BorderLight.copy(alpha = 0.4f), BorderDark.copy(alpha = 0.1f))
                ),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                icon = Icons.Default.TrendingUp,
                label = "Dashboard",
                isSelected = selectedTab == MainTab.DASHBOARD,
                onClick = { onTabSelected(MainTab.DASHBOARD) }
            )
            BottomNavItem(
                icon = Icons.Default.Notifications,
                label = "Signals",
                isSelected = selectedTab == MainTab.SIGNALS,
                onClick = { onTabSelected(MainTab.SIGNALS) }
            )
            BottomNavItem(
                icon = Icons.Default.Settings,
                label = "Settings",
                isSelected = selectedTab == MainTab.SETTINGS,
                onClick = { onTabSelected(MainTab.SETTINGS) }
            )
        }
    }
}

@Composable
fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.fillMaxHeight().width(80.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) NeonCyan else TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) NeonCyan else TextSecondary
            )
        }
    }
}
