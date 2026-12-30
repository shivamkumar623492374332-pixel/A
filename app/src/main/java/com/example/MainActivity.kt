package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SimulatorScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.PaymentViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: PaymentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            val systemInDark = isSystemInDarkTheme()
            val isDarkTheme = when (themeMode) {
                "dark" -> true
                "light" -> false
                else -> systemInDark
            }

            MyApplicationTheme(darkTheme = isDarkTheme) {
                var currentTab by remember { mutableStateOf("home") }
                var showSimulator by remember { mutableStateOf(false) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (!showSimulator) {
                            NavigationBar {
                                NavigationBarItem(
                                    selected = currentTab == "home",
                                    onClick = {
                                        viewModel.performClickHaptic()
                                        currentTab = "home"
                                    },
                                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                    label = { Text("होम / Home") }
                                )
                                NavigationBarItem(
                                    selected = currentTab == "history",
                                    onClick = {
                                        viewModel.performClickHaptic()
                                        currentTab = "history"
                                    },
                                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                                    label = { Text("इतिहास / History") }
                                )
                                NavigationBarItem(
                                    selected = currentTab == "settings",
                                    onClick = {
                                        viewModel.performClickHaptic()
                                        currentTab = "settings"
                                    },
                                    icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                    label = { Text("सेटिंग्स / Settings") }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    val modifier = Modifier.padding(innerPadding)
                    if (showSimulator) {
                        Box(modifier = modifier) {
                            SimulatorScreen(
                                viewModel = viewModel,
                                onBack = { showSimulator = false }
                            )
                        }
                    } else {
                        Box(modifier = modifier) {
                            when (currentTab) {
                                "home" -> HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToSimulator = { showSimulator = true },
                                    onNavigateToHistory = { currentTab = "history" }
                                )
                                "history" -> HistoryScreen(viewModel = viewModel)
                                "settings" -> SettingsScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}
