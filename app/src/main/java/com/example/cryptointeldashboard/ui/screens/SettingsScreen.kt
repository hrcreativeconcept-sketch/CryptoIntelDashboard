package com.example.cryptointeldashboard.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cryptointeldashboard.data.StorageManager
import com.example.cryptointeldashboard.theme.*
import com.example.cryptointeldashboard.ui.main.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: DashboardViewModel,
    modifier: Modifier = Modifier
) {
    val watchlist by viewModel.watchlistTokens.collectAsStateWithLifecycle()
    var newSymbol by remember { mutableStateOf("") }
    
    var openAiKey by remember { mutableStateOf(StorageManager.getOpenAIKey() ?: "") }
    var supabaseUrl by remember { mutableStateOf(StorageManager.getSupabaseUrl() ?: "") }
    var supabaseKey by remember { mutableStateOf(StorageManager.getSupabaseKey() ?: "") }
    var binanceApiKey by remember { mutableStateOf(StorageManager.getBinanceApiKey() ?: "") }
    var binanceSecretKey by remember { mutableStateOf(StorageManager.getBinanceSecretKey() ?: "") }

    var addError by remember { mutableStateOf<String?>(null) }
    var saveSuccess by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        // Screen Title
        item {
            Column {
                Text(
                    text = "Control Center",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Watchlist and engine configurations",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        // Watchlist Section Header
        item {
            Text(
                text = "Watchlist Management",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        // Watchlist Add Input
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TranslucentGlass)
                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Add Token Symbol (USDT Pairs)",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = newSymbol,
                            onValueChange = {
                                newSymbol = it.uppercase()
                                addError = null
                            },
                            placeholder = { Text("e.g. SOL, ETH, ADA", color = TextMuted) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = BorderDark,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (watchlist.size >= 5) {
                                    addError = "Watchlist is full (Max 5 tokens)."
                                    return@Button
                                }
                                val clean = newSymbol.trim().uppercase()
                                if (clean.isBlank()) {
                                    addError = "Symbol cannot be empty."
                                    return@Button
                                }
                                val success = viewModel.addWatchlistSymbol(clean)
                                if (success) {
                                    newSymbol = ""
                                    addError = null
                                } else {
                                    addError = "Symbol already exists or is invalid."
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(56.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = DarkBackground)
                        }
                    }
                    if (addError != null) {
                        Text(text = addError!!, color = DangerRed, fontSize = 11.sp)
                    }
                }
            }
        }

        // Active Watchlist Items list
        items(watchlist) { token ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(10.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = token.symbol, fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 15.sp)
                    Text(text = token.name, color = TextSecondary, fontSize = 11.sp)
                }
                IconButton(onClick = { viewModel.removeWatchlistSymbol(token.symbol) }) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = DangerRed)
                }
            }
        }

        // Integration API Settings
        item {
            Text(
                text = "External Integrations",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TranslucentGlass)
                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // OpenAI Key
                    Text(text = "OpenAI API Key (Generates Live GPT Market Explanations)", fontSize = 11.sp, color = TextSecondary)
                    OutlinedTextField(
                        value = openAiKey,
                        onValueChange = {
                            openAiKey = it
                            saveSuccess = false
                        },
                        placeholder = { Text("sk-...", color = TextMuted) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Supabase URL
                    Text(text = "Supabase API Endpoint (Optional Sync)", fontSize = 11.sp, color = TextSecondary, modifier = Modifier.padding(top = 4.dp))
                    OutlinedTextField(
                        value = supabaseUrl,
                        onValueChange = {
                            supabaseUrl = it
                            saveSuccess = false
                        },
                        placeholder = { Text("https://example.supabase.co", color = TextMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Supabase Key
                    Text(text = "Supabase Service Key", fontSize = 11.sp, color = TextSecondary, modifier = Modifier.padding(top = 4.dp))
                    OutlinedTextField(
                        value = supabaseKey,
                        onValueChange = {
                            supabaseKey = it
                            saveSuccess = false
                        },
                        placeholder = { Text("Service key...", color = TextMuted) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Binance API Key
                    Text(text = "Binance API Key", fontSize = 11.sp, color = TextSecondary, modifier = Modifier.padding(top = 4.dp))
                    OutlinedTextField(
                        value = binanceApiKey,
                        onValueChange = {
                            binanceApiKey = it
                            saveSuccess = false
                        },
                        placeholder = { Text("API Key...", color = TextMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Binance Secret Key
                    Text(text = "Binance Secret Key", fontSize = 11.sp, color = TextSecondary, modifier = Modifier.padding(top = 4.dp))
                    OutlinedTextField(
                        value = binanceSecretKey,
                        onValueChange = {
                            binanceSecretKey = it
                            saveSuccess = false
                        },
                        placeholder = { Text("Secret Key...", color = TextMuted) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            viewModel.saveApiKeys(openAiKey, supabaseUrl, supabaseKey, binanceApiKey, binanceSecretKey)
                            saveSuccess = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(text = "Save Credentials", fontWeight = FontWeight.Bold, color = DarkBackground)
                    }

                    if (saveSuccess) {
                        Text(
                            text = "Settings successfully updated!",
                            color = SafetyGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
