package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentEntity
import com.example.viewmodel.PaymentViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(viewModel: PaymentViewModel) {
    val context = LocalContext.current
    val payments by viewModel.allPayments.collectAsState()
    val language by viewModel.language.collectAsState()
    val isHindi = language == "hi"

    var searchQuery by remember { mutableStateOf("") }
    var showClearConfirmDialog by remember { mutableStateOf(false) }

    // Filter by payer name, transaction ID (e.g., #12 or 12 or TXN-12), amount, or source app
    val filteredPayments = remember(payments, searchQuery) {
        val trimmedQuery = searchQuery.trim()
        if (trimmedQuery.isEmpty()) {
            payments
        } else {
            val queryWithoutPrefix = trimmedQuery
                .removePrefix("#")
                .removePrefix("TXN-")
                .removePrefix("txn-")
                .removePrefix("TXN")
                .removePrefix("txn")
                .trim()

            payments.filter { payment ->
                // 1. Payer Name match
                val matchesPayer = payment.senderName.contains(trimmedQuery, ignoreCase = true)
                // 2. Transaction ID match (checks numeric id, formatted #ID, TXN-ID)
                val matchesId = payment.id.toString() == queryWithoutPrefix ||
                        payment.id.toString().contains(queryWithoutPrefix) ||
                        "TXN-${payment.id}".contains(trimmedQuery, ignoreCase = true) ||
                        "#${payment.id}".contains(trimmedQuery, ignoreCase = true)
                // 3. Source app or amount match
                val matchesApp = payment.sourceApp.contains(trimmedQuery, ignoreCase = true)
                val matchesAmount = payment.amount.toString().contains(trimmedQuery)

                matchesPayer || matchesId || matchesApp || matchesAmount
            }
        }
    }

    val totalSum = filteredPayments.sumOf { it.amount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isHindi) "पेमेंट इतिहास (Payment History)" else "Transaction History",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Export CSV Action
                if (filteredPayments.isNotEmpty()) {
                    FilledTonalIconButton(
                        onClick = {
                            viewModel.performSuccessHaptic()
                            exportPaymentsToCsv(context, filteredPayments)
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.FileDownload,
                            contentDescription = "Export CSV",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Clear All Action
                if (payments.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            viewModel.performWarningHaptic()
                            showClearConfirmDialog = true
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Clear All",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Search Bar at the Top for Payer Name or Transaction ID
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            placeholder = {
                Text(
                    text = if (isHindi)
                        "नाम या ट्रांसैक्शन ID से खोजें (e.g. Rahul, #10)..."
                    else
                        "Search by payer name or transaction ID (#10)...",
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = {
                        viewModel.performClickHaptic()
                        searchQuery = ""
                    }) {
                        Icon(
                            Icons.Default.Clear,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            ),
            singleLine = true
        )

        // Summary Statistics Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isHindi) "दिखाए गए ट्रांसैक्शन्स" else "Filtered Records",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = if (isHindi) "${filteredPayments.size} रिकॉर्ड्स" else "${filteredPayments.size} items",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isHindi) "कुल राशि" else "Total Amount",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "₹ %.2f".format(totalSum),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Transactions List
        if (filteredPayments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.0f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = "Empty",
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                    )
                    Text(
                        text = if (searchQuery.isNotEmpty()) {
                            if (isHindi) "कोई मेल खाता रिकॉर्ड नहीं मिला (\"$searchQuery\")" else "No transactions match \"$searchQuery\""
                        } else {
                            if (isHindi) "अभी कोई पेमेंट इतिहास नहीं है" else "No payment records found"
                        },
                        color = MaterialTheme.colorScheme.outline,
                        fontSize = 14.sp
                    )
                    if (searchQuery.isNotEmpty()) {
                        TextButton(onClick = {
                            viewModel.performClickHaptic()
                            searchQuery = ""
                        }) {
                            Text(if (isHindi) "सर्च फ़िल्टर साफ़ करें" else "Clear Filter")
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1.0f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredPayments, key = { it.id }) { payment ->
                    HistoryItemCard(payment = payment)
                }
            }
        }
    }

    // Confirmation dialog before clearing history
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = {
                viewModel.performClickHaptic()
                showClearConfirmDialog = false
            },
            title = {
                Text(if (isHindi) "इतिहास हटाएं?" else "Clear History?")
            },
            text = {
                Text(
                    if (isHindi)
                        "क्या आप सभी पेमेंट रिकॉर्ड्स हटाना चाहते हैं? यह प्रक्रिया वापस नहीं ली जा सकती।"
                    else
                        "Are you sure you want to delete all transaction records? This action cannot be undone."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearAllHistory()
                        showClearConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(if (isHindi) "हटाएं (Delete All)" else "Delete All")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.performClickHaptic()
                    showClearConfirmDialog = false
                }) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }
}

private fun exportPaymentsToCsv(context: Context, payments: List<PaymentEntity>) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    val header = "Transaction ID,Date & Time,Payer Name,Amount (INR),Source App,Type\n"
    val rows = payments.joinToString("\n") { p ->
        val dateStr = dateFormat.format(Date(p.timestamp))
        val cleanSender = p.senderName.replace("\"", "\"\"")
        val type = if (p.isTest) "TEST" else "LIVE"
        "${p.id},\"$dateStr\",\"$cleanSender\",${p.amount},\"${p.sourceApp}\",\"$type\""
    }
    val csvContent = header + rows

    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, "Payment_History_${System.currentTimeMillis()}.csv")
        putExtra(Intent.EXTRA_TEXT, csvContent)
    }
    val chooser = Intent.createChooser(sendIntent, "Export Payment History CSV")
    context.startActivity(chooser)
}

@Composable
fun HistoryItemCard(payment: PaymentEntity) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    val dateStr = dateFormat.format(Date(payment.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (payment.isTest)
                                MaterialTheme.colorScheme.tertiaryContainer
                            else
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Tag,
                        contentDescription = "ID",
                        tint = if (payment.isTest) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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

                    // Transaction ID badge and timestamp
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Text(
                                text = "TXN #${payment.id}",
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "• ${payment.sourceApp}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    Text(
                        text = dateStr,
                        fontSize = 11.sp,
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
