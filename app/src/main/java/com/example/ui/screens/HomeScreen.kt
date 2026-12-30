package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentEntity
import com.example.ui.components.SevenDayTrendCard
import com.example.viewmodel.PaymentViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: PaymentViewModel,
    onNavigateToSimulator: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val context = LocalContext.current
    val payments by viewModel.allPayments.collectAsState()
    val languageMode by viewModel.languageMode.collectAsState()
    val language by viewModel.language.collectAsState()
    val isHindi = language == "hi"

    var showTestDialog by remember { mutableStateOf(false) }
    var testAmountInput by remember { mutableStateOf("10") }

    // Calculate today's collection
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    val startOfDay = calendar.timeInMillis

    val todayPayments = payments.filter { it.timestamp >= startOfDay }
    val totalToday = todayPayments.sumOf { it.amount }

    // Check if notification listener permission is enabled
    val enabledListeners = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    val packageName = "com.aistudio.smartpayment.voicealert.payxyz"
    val isListenerEnabled = enabledListeners != null && enabledListeners.contains(packageName)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.tertiary
                                    )
                                )
                            )
                            .padding(22.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.VolumeUp,
                                            contentDescription = "Voice Alert",
                                            tint = Color.White
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Smart Payment Alert",
                                            color = Color.White,
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isHindi) "स्मार्ट पेमेंट वॉइस स्पीकर" else "Voice Alert Speaker",
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Quick Dark Mode Toggle
                                    val currentThemeMode by viewModel.themeMode.collectAsState()
                                    val isDarkActive = currentThemeMode == "dark"
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color.White.copy(alpha = 0.25f),
                                        modifier = Modifier.clickable {
                                            viewModel.performClickHaptic()
                                            viewModel.toggleTheme()
                                        }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (isDarkActive) Icons.Default.LightMode else Icons.Default.DarkMode,
                                                contentDescription = "Toggle Night Mode",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }

                                    // Quick Global Language Toggle Chip (Auto -> Hindi -> English)
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color.White.copy(alpha = 0.25f),
                                        modifier = Modifier.clickable { viewModel.toggleLanguage() }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Translate,
                                                contentDescription = "Toggle Language",
                                                tint = Color.White,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            val chipLabel = when (languageMode) {
                                                "auto" -> "📱 AUTO"
                                                "hi" -> "🇮🇳 HI"
                                                else -> "🌐 EN"
                                            }
                                            Text(
                                                text = chipLabel,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = if (isHindi) "आज की कुल राशि (Today's Collection)" else "Today's Total Collection",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 13.sp
                            )
                            Text(
                                text = "₹ %.2f".format(totalToday),
                                color = Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isHindi) "${todayPayments.size} पेमेंट दर्ज हुए" else "${todayPayments.size} Payments Recorded",
                                    color = Color.White.copy(alpha = 0.8f),
                                    fontSize = 12.sp
                                )

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.Black.copy(alpha = 0.2f)
                                ) {
                                    val badgeText = when (languageMode) {
                                        "auto" -> if (isHindi) "ऑटो: हिंदी (Device)" else "Auto: English (Device)"
                                        "hi" -> "आवाज़: हिंदी"
                                        else -> "Voice: English"
                                    }
                                    Text(
                                        text = badgeText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        color = Color.White.copy(alpha = 0.95f),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Notification Listener Permission Banner if disabled
            if (!isListenerEnabled) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = "Warning", tint = MaterialTheme.colorScheme.error)
                                Text(
                                    text = if (isHindi) "नोटिफिकेशन परमिशन आवश्यक" else "Notification Access Required",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Text(
                                text = if (isHindi)
                                    "Google Pay और PhonePe से पेमेंट आने पर ऑटोमैटिक आवाज़ सुनने के लिए परमिशन दें।"
                                else
                                    "Enable notification access to automatically announce payments received via Google Pay, PhonePe, and Paytm.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Button(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                    context.startActivity(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text(if (isHindi) "परमिशन दें (Grant Access)" else "Grant Access")
                            }
                        }
                    }
                }
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.performClickHaptic()
                            viewModel.testSound()
                        },
                        modifier = Modifier.weight(1.0f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Test")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "Test Sound (आवाज़)" else "Test Sound (Voice)")
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.performClickHaptic()
                            showTestDialog = true
                        },
                        modifier = Modifier.weight(1.0f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Simulate")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "Simulate (टेस्ट)" else "Simulate Payment")
                    }
                }
            }

            // 7-Day Income Trend Bar Chart Card
            item {
                SevenDayTrendCard(
                    payments = payments,
                    isHindi = isHindi
                )
            }

            // Recent Payments Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isHindi) "हाल के पेमेंट (Recent Transactions)" else "Recent Transactions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = {
                        viewModel.performClickHaptic()
                        onNavigateToHistory()
                    }) {
                        Text(if (isHindi) "सभी देखें" else "View All")
                    }
                }
            }

            if (payments.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Receipt,
                                contentDescription = "No payments",
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isHindi) "अभी कोई पेमेंट दर्ज नहीं है।" else "No payments recorded yet.",
                                color = MaterialTheme.colorScheme.outline
                            )
                            Text(
                                text = if (isHindi) "'Simulate' बटन दबाकर आवाज़ चेक करें।" else "Use 'Simulate' to test voice alerts.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            } else {
                items(payments.take(5)) { payment ->
                    PaymentItemRow(payment = payment)
                }
            }
        }

        // Simulate Test Payment Dialog
        if (showTestDialog) {
            AlertDialog(
                onDismissRequest = {
                    viewModel.performClickHaptic()
                    showTestDialog = false
                },
                title = {
                    Text(if (isHindi) "टेस्ट पेमेंट सिम्युलेट करें (Simulate Test Payment)" else "Simulate Test Payment")
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = if (isHindi)
                                "रुपये में टेस्ट रकम दर्ज करें (आवाज़ ${if (isHindi) "हिंदी" else "अंग्रेज़ी"} में बोलेगी):"
                            else
                                "Enter test amount in rupees (will announce in ${if (isHindi) "Hindi" else "English"}):",
                            fontSize = 14.sp
                        )
                        OutlinedTextField(
                            value = testAmountInput,
                            onValueChange = { testAmountInput = it },
                            label = { Text(if (isHindi) "रकम / Amount (₹)" else "Amount in Rupees (₹)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Quick amount chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("10", "50", "100", "500").forEach { quickVal ->
                                val isSelected = testAmountInput == quickVal
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        viewModel.performClickHaptic()
                                        testAmountInput = quickVal
                                    },
                                    label = { Text("₹$quickVal", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.performClickHaptic()
                            val amount = testAmountInput.toDoubleOrNull() ?: 10.0
                            viewModel.simulateTestPayment(amount)
                            showTestDialog = false
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (isHindi) "Confirm (पुष्टि करें)" else "Confirm Test Payment")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        viewModel.performClickHaptic()
                        showTestDialog = false
                    }) {
                        Text(if (isHindi) "रद्द करें" else "Cancel")
                    }
                }
            )
        }
    }
}

@Composable
fun PaymentItemRow(payment: PaymentEntity) {
    val dateFormat = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(payment.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(if (payment.isTest) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (payment.isTest) Icons.Default.Science else Icons.Default.CheckCircle,
                        contentDescription = "Status",
                        tint = if (payment.isTest) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                }
                Column {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = payment.senderName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (payment.isTest) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.tertiaryContainer
                            ) {
                                Text(
                                    text = "TEST",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                    Text(
                        text = "${payment.sourceApp} • $dateStr",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Text(
                text = "+₹%.2f".format(payment.amount),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = if (payment.isTest) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
            )
        }
    }
}
