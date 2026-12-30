package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PaymentEntity
import java.text.SimpleDateFormat
import java.util.*

data class DayIncome(
    val dayLabel: String,
    val dateStr: String,
    val totalAmount: Double,
    val count: Int,
    val isToday: Boolean
)

@Composable
fun SevenDayTrendCard(
    payments: List<PaymentEntity>,
    isHindi: Boolean,
    modifier: Modifier = Modifier
) {
    val sevenDaysData = remember(payments, isHindi) {
        val result = mutableListOf<DayIncome>()
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)

        val dayFormat = SimpleDateFormat("EEE", if (isHindi) Locale("hi", "IN") else Locale.US)
        val dateFormat = SimpleDateFormat("dd MMM", if (isHindi) Locale("hi", "IN") else Locale.US)

        for (i in 6 downTo 0) {
            val dayCal = cal.clone() as Calendar
            dayCal.add(Calendar.DAY_OF_YEAR, -i)
            val dayStart = dayCal.timeInMillis

            val endCal = dayCal.clone() as Calendar
            endCal.add(Calendar.DAY_OF_YEAR, 1)
            val dayEnd = endCal.timeInMillis

            val dayPayments = payments.filter { it.timestamp in dayStart..<dayEnd }
            val sum = dayPayments.sumOf { it.amount }
            val count = dayPayments.size

            result.add(
                DayIncome(
                    dayLabel = dayFormat.format(dayCal.time),
                    dateStr = dateFormat.format(dayCal.time),
                    totalAmount = sum,
                    count = count,
                    isToday = (i == 0)
                )
            )
        }
        result
    }

    val total7DaysSum = sevenDaysData.sumOf { it.totalAmount }
    val total7DaysCount = sevenDaysData.sumOf { it.count }
    val maxAmount = (sevenDaysData.maxOfOrNull { it.totalAmount } ?: 1.0).coerceAtLeast(1.0)

    var selectedDay by remember { mutableStateOf<DayIncome?>(null) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isHindi) "पिछले 7 दिनों का आय ट्रेंड" else "Last 7 Days Income Trend",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = if (isHindi) "7-Day Payment Analytics" else "7-Day Payment Analytics",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "₹ %.0f".format(total7DaysSum),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Summary Stats Sub-bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHindi) "कुल प्राप्त: $total7DaysCount पेमेंट" else "Total Received: $total7DaysCount payments",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isHindi) "औसत/दिन: ₹%.0f".format(total7DaysSum / 7.0) else "Avg/Day: ₹%.0f".format(total7DaysSum / 7.0),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            // Bar Chart Canvas / Layout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    sevenDaysData.forEach { day ->
                        val ratio = (day.totalAmount / maxAmount).toFloat()
                        val animatedRatio by animateFloatAsState(
                            targetValue = ratio,
                            animationSpec = tween(durationMillis = 600),
                            label = "barHeightRatio"
                        )

                        val isSelected = selectedDay == day

                        val barColor = when {
                            day.isToday -> MaterialTheme.colorScheme.primary
                            day.totalAmount > 0 -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {
                                    selectedDay = if (selectedDay == day) null else day
                                }
                                .padding(horizontal = 2.dp)
                        ) {
                            // Top Amount Label
                            Text(
                                text = if (day.totalAmount > 0) "₹${day.totalAmount.toInt()}" else "-",
                                fontSize = 10.sp,
                                fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (day.totalAmount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Bar Column
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .fillMaxHeight(0.72f * animatedRatio.coerceAtLeast(0.06f))
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(
                                        if (day.isToday) {
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                                )
                                            )
                                        } else {
                                            Brush.verticalGradient(
                                                colors = listOf(
                                                    barColor,
                                                    barColor.copy(alpha = 0.7f)
                                                )
                                            )
                                        }
                                    )
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Day Label below
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = if (day.isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent
                            ) {
                                Text(
                                    text = day.dayLabel,
                                    fontSize = 11.sp,
                                    fontWeight = if (day.isToday) FontWeight.ExtraBold else FontWeight.Medium,
                                    color = if (day.isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Interactive Day Detail Box (if user tapped a bar)
            selectedDay?.let { day ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${day.dateStr} (${day.dayLabel}): ${day.count} ${if (isHindi) "पेमेंट" else "payments"}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "₹ %.2f".format(day.totalAmount),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
