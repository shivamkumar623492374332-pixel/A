package com.example.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.PaymentViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: PaymentViewModel) {
    val context = LocalContext.current
    val languageMode by viewModel.languageMode.collectAsState()
    val language by viewModel.language.collectAsState()
    val detectedLocaleName by viewModel.detectedLocaleName.collectAsState()
    val speechRate by viewModel.speechRate.collectAsState()
    val hapticEnabled by viewModel.hapticEnabled.collectAsState()
    val gpayEnabled by viewModel.gpayEnabled.collectAsState()
    val phonepeEnabled by viewModel.phonepeEnabled.collectAsState()
    val paytmEnabled by viewModel.paytmEnabled.collectAsState()

    val isHindi = language == "hi"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = if (isHindi) "सेटिंग्स (Settings)" else "Settings & Preferences",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Global Voice Language Toggle Card with Auto-detect support
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Translate,
                                contentDescription = "Voice Language",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isHindi) "अनाउंसमेंट भाषा (Voice Language)" else "Voice Announcement Language",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isHindi) "ऑटो डिटेक्शन या पसंदीदा भाषा चुनें" else "Auto-detect or select preferred language",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    Text(
                        text = if (isHindi)
                            "पेमेंट अलर्ट की आवाज़ की भाषा चुनें या डिवाइस की लोकेशन/सिस्टम भाषा से स्वतः पहचानें:"
                        else
                            "Select preferred announcement language or auto-detect from device locale:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    )

                    // 3-way Segmented Control: Auto, Hindi, English
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        data class LangOption(val modeKey: String, val label: String, val iconStr: String)
                        val langOptions = listOf(
                            LangOption("auto", if (isHindi) "📱 ऑटो" else "📱 Auto", "📱"),
                            LangOption("hi", if (isHindi) "🇮🇳 हिंदी" else "🇮🇳 Hindi", "🇮🇳"),
                            LangOption("en", "🌐 English", "🌐")
                        )

                        langOptions.forEach { opt ->
                            val isSelected = languageMode == opt.modeKey
                            val optBg by animateColorAsState(
                                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                label = "langOptBg_${opt.modeKey}"
                            )
                            val optText by animateColorAsState(
                                if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                label = "langOptText_${opt.modeKey}"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(optBg)
                                    .clickable { viewModel.setLanguageMode(opt.modeKey, announce = true) }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = opt.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = optText
                                )
                            }
                        }
                    }

                    // Auto-detected locale info banner when Auto mode is selected
                    if (languageMode == "auto") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Default.Language,
                                    contentDescription = "Auto locale",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isHindi)
                                        "डिवाइस लोकैल से स्वतः पहचानी गई भाषा: $detectedLocaleName (सक्रिय: ${if (language == "hi") "हिंदी" else "English"})"
                                    else
                                        "Auto-detected from device locale: $detectedLocaleName (Active: ${if (language == "hi") "Hindi" else "English"})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    // Live Announcement Preview Box
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isHindi) "सक्रिय आवाज़ का नमूना (Sample):" else "Active Voice Announcement Preview:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Text(
                                        text = if (language == "hi") "HINDI" else "ENGLISH",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isHindi)
                                    "“आपको राहुल कुमार से 500 रुपये प्राप्त हुए।”"
                                else
                                    "“Received 500 rupees from Rahul Kumar.”",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    // Test Voice Button
                    FilledTonalButton(
                        onClick = { viewModel.speakSample() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.VolumeUp, contentDescription = "Play Sample")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "आवाज़ सुनकर देखें (Listen Sample Alert)" else "Listen Sample Alert",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Night Mode / Theme Settings Card
        item {
            val themeMode by viewModel.themeMode.collectAsState()
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.DarkMode,
                                contentDescription = "Theme",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isHindi) "नाइट मोड थीम (Dark Mode)" else "Theme & Night Mode",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isHindi) "रात के समय स्पष्ट रूप से पेमेंट देखने के लिए" else "Improve visibility during night transactions",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    // 3-way Theme Selector: System, Light, Dark
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        data class ThemeOption(val key: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
                        val modes = listOf(
                            ThemeOption("system", if (isHindi) "📱 ऑटो" else "📱 Auto", Icons.Default.BrightnessAuto),
                            ThemeOption("light", if (isHindi) "☀️ लाइट" else "☀️ Light", Icons.Default.LightMode),
                            ThemeOption("dark", if (isHindi) "🌙 डार्क" else "🌙 Dark", Icons.Default.DarkMode)
                        )

                        modes.forEach { option ->
                            val isSelected = themeMode == option.key
                            val itemBg by animateColorAsState(
                                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                label = "modeBg_${option.key}"
                            )
                            val itemText by animateColorAsState(
                                if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                label = "modeText_${option.key}"
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(itemBg)
                                    .clickable {
                                        viewModel.performClickHaptic()
                                        viewModel.setThemeMode(option.key)
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = option.label,
                                        tint = itemText,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = option.label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = itemText
                                    )
                                }
                            }
                        }
                    }

                    // Night-mode benefit highlight
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.NightlightRound,
                                contentDescription = "Night tip",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isHindi)
                                    "डार्क थीम रात में दुकान या सफर के दौरान आंखों पर तनाव कम करती है और बैटरी बचाती है।"
                                else
                                    "Dark mode uses high-contrast Material 3 surfaces to reduce glare and protect eyesight at night.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Supported Payment Notification Sources
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Apps",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "पेमेंट ऐप्स चुनें (Selected Payment Sources)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Supported Payment Apps",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                    Text(
                        text = if (isHindi)
                            "चुनें कि कौन से पेमेंट ऐप्स के नोटिफ़िकेशन आने पर आवाज़ सुनाई दे:"
                        else
                            "Select which payment apps to listen for incoming payment notifications:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.outline
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Google Pay (गूगल पे)", fontWeight = FontWeight.Medium)
                        Switch(
                            checked = gpayEnabled,
                            onCheckedChange = { viewModel.setGPayEnabled(it) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("PhonePe (फोनपे)", fontWeight = FontWeight.Medium)
                        Switch(
                            checked = phonepeEnabled,
                            onCheckedChange = { viewModel.setPhonePeEnabled(it) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Paytm (पेटीएम)", fontWeight = FontWeight.Medium)
                        Switch(
                            checked = paytmEnabled,
                            onCheckedChange = { viewModel.setPaytmEnabled(it) }
                        )
                    }
                }
            }
        }

        // Voice Speed Slider Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Speed,
                                contentDescription = "Speech Speed",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isHindi) "आवाज़ की स्पीड (Speech Speed)" else "Voice Alert Speech Speed",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isHindi) "कस्टमाइज़ करें कि पेमेंट कितनी तेज़ी से अनाउंस हो" else "Customize how fast payment amounts are announced",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }

                    // Speed Description Badge
                    val speedLabel = when {
                        speechRate < 0.85f -> if (isHindi) "धीमी (Slow)" else "Slow Speed"
                        speechRate in 0.85f..1.15f -> if (isHindi) "सामान्य (Normal)" else "Normal Speed"
                        speechRate in 1.16f..1.45f -> if (isHindi) "तेज़ (Fast)" else "Fast Speed"
                        else -> if (isHindi) "बहुत तेज़ (Very Fast)" else "Very Fast Speed"
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHindi) "वर्तमान स्पीड (Current): $speedLabel" else "Speed Level: $speedLabel",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "${"%.1f".format(speechRate)}x",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    // Slider with labels
                    Column {
                        Slider(
                            value = speechRate,
                            onValueChange = { viewModel.setSpeechRate(it) },
                            onValueChangeFinished = { viewModel.performClickHaptic() },
                            valueRange = 0.5f..2.0f,
                            steps = 14,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.tertiary,
                                activeTrackColor = MaterialTheme.colorScheme.tertiary,
                                inactiveTrackColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)
                            )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("0.5x (${if (isHindi) "धीमी" else "Slow"})", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("1.0x (${if (isHindi) "सामान्य" else "Normal"})", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            Text("2.0x (${if (isHindi) "तेज़" else "Fast"})", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        }
                    }

                    // Preset Speed Chips
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isHindi) "त्वरित स्पीड ऑप्शन (Quick Presets):" else "Quick Speed Presets:",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.outline,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val presets = listOf(0.8f, 1.0f, 1.2f, 1.5f, 2.0f)
                            presets.forEach { preset ->
                                val isSelected = kotlin.math.abs(speechRate - preset) < 0.05f
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        viewModel.performClickHaptic()
                                        viewModel.setSpeechRate(preset)
                                        viewModel.speakSample()
                                    },
                                    label = {
                                        Text(
                                            text = "${preset}x",
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Test Voice Alert Button at current speed
                    OutlinedButton(
                        onClick = {
                            viewModel.performClickHaptic()
                            viewModel.speakSample()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Default.VolumeUp,
                            contentDescription = "Test Speech Speed",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "इस स्पीड में आवाज़ टेस्ट करें (Test Speed)" else "Test Speech Alert at ${"%.1f".format(speechRate)}x",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Dedicated Haptic Vibration & Tactile Feedback Settings Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Vibration,
                                contentDescription = "Haptic Vibration",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "हैप्टिक वाइब्रेशन (Haptic Feedback)" else "Haptic Feedback & Alerts",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (isHindi) "अलर्ट और टच पर भौतिक कंपन पुष्टि" else "Tactile confirmation for alerts and touches",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                        Switch(
                            checked = hapticEnabled,
                            onCheckedChange = { viewModel.setHapticEnabled(it) }
                        )
                    }

                    Text(
                        text = if (isHindi)
                            "पेमेंट आने या टेस्ट करने पर आवाज़ के साथ एक डिस्टिंक्ट डबल-पल्स वाइब्रेशन पुष्टि होती है, और सभी बटनों/चिप्स पर हल्का हैप्टिक फीडबैक मिलता है।"
                        else
                            "Provides a tactile double-pulse confirmation when payment voice announcements play, plus subtle click feedback when pressing buttons and selecting options.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    )

                    // Test Haptic Vibration Button
                    OutlinedButton(
                        onClick = {
                            viewModel.performClickHaptic()
                            viewModel.triggerAlertHaptic()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        enabled = hapticEnabled
                    ) {
                        Icon(
                            Icons.Default.TouchApp,
                            contentDescription = "Test Haptic",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isHindi) "वाइब्रेशन पल्स टेस्ट करें (Test Alert Pulse)" else "Test Alert Haptic Pulse",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Notification Listener Access Permission
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notification", tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "NotificationListenerService परमिशन",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Text(
                        text = if (isHindi)
                            "नेटिव एंड्रॉइड NotificationListenerService आपके द्वारा चुने गए पेमेंट ऐप्स के नोटिफ़िकेशन सुनने के लिए आवश्यक है।"
                        else
                            "Native Android NotificationListenerService listens exclusively to notifications from the enabled payment apps above after you grant explicit system access.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Button(
                        onClick = {
                            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isHindi) "परमिशन सेटिंग खोलें (Grant Access)" else "Open Notification Settings")
                    }
                }
            }
        }

        // Security & Privacy Guarantee
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = "Security", tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = if (isHindi) "गोपनीयता और सुरक्षा (Privacy Guarantee)" else "Privacy & Security Guarantee",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = if (isHindi)
                            "• कभी भी UPI PIN, OTP या बैंक पासवर्ड नहीं मांगा जाता।\n" +
                            "• केवल अधिकृत ऐप्स के सत्यापित नोटिफ़िकेशन से ही रकम पढ़ी जाती है।\n" +
                            "• चुनी गई भाषा के अनुसार रीयल-टाइम वॉइस घोषणा की जाती है।"
                        else
                            "• No UPI PINs, OTPs, passwords, or bank credentials are ever requested or stored.\n" +
                            "• Payment amounts are read only when clearly available in genuine payment notifications from authorized apps.\n" +
                            "• Voice announcements play dynamically in your selected language.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}
