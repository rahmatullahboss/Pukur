package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.local.CheckInLogEntity
import com.example.data.local.GrowthLogEntity
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SafeGreen

@Composable
fun SecchiDepthChart(
    logs: List<CheckInLogEntity>,
    modifier: Modifier = Modifier
) {
    val recent = logs.take(10).reversed()
    val consecutiveOut = recent.takeLast(3).let { tail ->
        tail.size == 3 && tail.all { it.secchiInches < 12 || it.secchiInches > 18 }
    }
    val lineColor = MaterialTheme.colorScheme.secondary
    val surfaceVariant = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "পানির গভীরতা (কনুই/সেকি ডিস্ক চার্ট)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "সবুজ অঞ্চল (১২–১৮ ইঞ্চি) মাছের প্রাকৃতিক খাবারের জন্য আদর্শ",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            if (recent.isEmpty()) {
                Text(
                    text = "চার্ট দেখতে অন্তত ১টি ভোরের চেক-ইন সম্পন্ন করুন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    val maxVal = 26f
                    val minVal = 4f
                    val range = maxVal - minVal
                    val w = size.width
                    val h = size.height

                    // Ideal zone 12..18 inches
                    val y18 = h * (1f - (18f - minVal) / range)
                    val y12 = h * (1f - (12f - minVal) / range)
                    drawRect(
                        color = SafeGreen.copy(alpha = 0.16f),
                        topLeft = Offset(0f, y18),
                        size = Size(w, y12 - y18)
                    )
                    drawLine(
                        color = SafeGreen.copy(alpha = 0.45f),
                        start = Offset(0f, y18),
                        end = Offset(w, y18),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = SafeGreen.copy(alpha = 0.45f),
                        start = Offset(0f, y12),
                        end = Offset(w, y12),
                        strokeWidth = 2f
                    )
                    drawLine(
                        color = surfaceVariant,
                        start = Offset(0f, h - 1f),
                        end = Offset(w, h - 1f),
                        strokeWidth = 2f
                    )

                    val stepX = if (recent.size > 1) w / (recent.size - 1) else 0f
                    val path = Path()
                    recent.forEachIndexed { idx, item ->
                        val clamped = item.secchiInches.toFloat().coerceIn(minVal, maxVal)
                        val x = if (recent.size == 1) w / 2f else idx * stepX
                        val y = h * (1f - (clamped - minVal) / range)
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    if (recent.size > 1) {
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                    }
                    recent.forEachIndexed { idx, item ->
                        val clamped = item.secchiInches.toFloat().coerceIn(minVal, maxVal)
                        val x = if (recent.size == 1) w / 2f else idx * stepX
                        val y = h * (1f - (clamped - minVal) / range)
                        val dotColor = if (item.secchiInches in 12..18) SafeGreen else EmergencyRed
                        drawCircle(color = Color.White, radius = 12f, center = Offset(x, y))
                        drawCircle(color = dotColor, radius = 8f, center = Offset(x, y))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "সর্বনিম্ন: ${BanglaUtils.toBn(recent.minOf { it.secchiInches })} ইঞ্চি",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "সর্বশেষ: ${BanglaUtils.toBn(recent.last().secchiInches)} ইঞ্চি",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "সর্বোচ্চ: ${BanglaUtils.toBn(recent.maxOf { it.secchiInches })} ইঞ্চি",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            if (consecutiveOut) {
                Spacer(Modifier.height(10.dp))
                AlertBanner(
                    title = "টানা ৩ দিন আদর্শ সীমার বাইরে!",
                    message = "পানির ঘনত্ব ১২–১৮ ইঞ্চির বাইরে রয়েছে। অতিরিক্ত ঘন হলে খাবার/সার বন্ধ রাখুন, আর বেশি স্বচ্ছ হলে রোদেলা সকালে অল্প সার প্রয়োগ করুন।",
                    severity = "WARNING"
                )
            }
        }
    }
}

@Composable
fun GrowthTrendChart(
    logs: List<GrowthLogEntity>,
    modifier: Modifier = Modifier
) {
    val ordered = logs.sortedBy { it.timestampMillis }.takeLast(10)
    val lineColor = MaterialTheme.colorScheme.primary
    val axisColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "মাছের গড় ওজন বৃদ্ধির গ্রাফ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "নমুনা ওজন (গ্রাম) সময় অনুযায়ী পরিবর্তন",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            if (ordered.isEmpty()) {
                Text(
                    text = "নমুনা ওজন যোগ করলে এখানে বৃদ্ধির রেখা দেখা যাবে।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            } else {
                val maxG = (ordered.maxOf { it.avgWeightGrams }.toFloat() * 1.15f).coerceAtLeast(100f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    drawLine(
                        color = axisColor,
                        start = Offset(0f, h - 1f),
                        end = Offset(w, h - 1f),
                        strokeWidth = 2f
                    )
                    val stepX = if (ordered.size > 1) w / (ordered.size - 1) else 0f
                    val path = Path()
                    ordered.forEachIndexed { idx, g ->
                        val x = if (ordered.size == 1) w / 2f else idx * stepX
                        val y = h - (g.avgWeightGrams.toFloat() / maxG) * (h - 20f) - 10f
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    if (ordered.size > 1) {
                        drawPath(
                            path = path,
                            color = lineColor,
                            style = Stroke(width = 6f, cap = StrokeCap.Round)
                        )
                    }
                    ordered.forEachIndexed { idx, g ->
                        val x = if (ordered.size == 1) w / 2f else idx * stepX
                        val y = h - (g.avgWeightGrams.toFloat() / maxG) * (h - 20f) - 10f
                        drawCircle(color = Color.White, radius = 11f, center = Offset(x, y))
                        drawCircle(color = lineColor, radius = 7f, center = Offset(x, y))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "শুরু: ${BanglaUtils.formatWeightGrams(ordered.first().avgWeightGrams)}",
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "সর্বশেষ (${ordered.last().speciesBn}): ${BanglaUtils.formatWeightGrams(ordered.last().avgWeightGrams)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CostComparisonBarChart(
    tradFeedCost: Double,
    intFeedCost: Double,
    tradProfit: Double,
    intProfit: Double,
    modifier: Modifier = Modifier
) {
    val maxVal = maxOf(tradFeedCost, intFeedCost, tradProfit, intProfit, 1000.0).toFloat()
    val redBar = EmergencyRed
    val greenBar = SafeGreen
    val tealBar = MaterialTheme.colorScheme.secondary
    val axisColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "খরচ ও লাভের তুলনামূলক চার্ট",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "গতানুগতিক (লাল/ধূসর) বনাম সমন্বিত জিরো-ওয়েস্ট (সবুজ)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            ) {
                val h = size.height - 16f
                val w = size.width
                val barW = w / 7f

                drawLine(axisColor, Offset(0f, h), Offset(w, h), strokeWidth = 2f)

                val bars = listOf(
                    Triple(0.7f, tradFeedCost.toFloat(), redBar.copy(alpha = 0.78f)),
                    Triple(1.9f, intFeedCost.toFloat(), tealBar),
                    Triple(3.9f, tradProfit.coerceAtLeast(0.0).toFloat(), redBar.copy(alpha = 0.45f)),
                    Triple(5.1f, intProfit.coerceAtLeast(0.0).toFloat(), greenBar)
                )
                bars.forEach { (slot, value, col) ->
                    val bh = (value / maxVal) * (h - 14f)
                    val x = slot * barW
                    drawRect(
                        color = col,
                        topLeft = Offset(x, h - bh),
                        size = Size(barW * 0.9f, bh)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Text("ফিড খরচ (গতানুগতিক বনাম সমন্বিত)", style = MaterialTheme.typography.labelSmall)
                Text("নিট লাভ (গতানুগতিক বনাম সমন্বিত)", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun CashflowLineChart(
    cumulativeValues: List<Double>,
    breakEvenMonth: Int?,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val zeroColor = MaterialTheme.colorScheme.outline

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "১০ মাসের ক্রমযোজিত নগদ প্রবাহ (Cashflow)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (breakEvenMonth != null) {
                    "ব্রেক-ইভেন (মূলধন উঠে আসবে): মাস ${BanglaUtils.toBn(breakEvenMonth)}"
                } else {
                    "মাস ৪ থেকে ডিম ও সবজি এবং মাস ৬–৭ এ আংশিক আহরণ"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            if (cumulativeValues.isNotEmpty()) {
                val minV = minOf(cumulativeValues.minOrNull() ?: 0.0, 0.0).toFloat()
                val maxV = maxOf(cumulativeValues.maxOrNull() ?: 1000.0, 1000.0).toFloat()
                val span = (maxV - minV).coerceAtLeast(1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(155.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val zeroY = h - ((0f - minV) / span) * (h - 20f) - 10f
                    drawLine(
                        color = zeroColor,
                        start = Offset(0f, zeroY),
                        end = Offset(w, zeroY),
                        strokeWidth = 2f
                    )
                    val stepX = if (cumulativeValues.size > 1) w / (cumulativeValues.size - 1) else 0f
                    val path = Path()
                    cumulativeValues.forEachIndexed { idx, v ->
                        val x = idx * stepX
                        val y = h - ((v.toFloat() - minV) / span) * (h - 20f) - 10f
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(path, lineColor, style = Stroke(width = 6f, cap = StrokeCap.Round))
                    cumulativeValues.forEachIndexed { idx, v ->
                        val x = idx * stepX
                        val y = h - ((v.toFloat() - minV) / span) * (h - 20f) - 10f
                        val c = if (v >= 0) SafeGreen else EmergencyRed
                        drawCircle(Color.White, radius = 9f, center = Offset(x, y))
                        drawCircle(c, radius = 6f, center = Offset(x, y))
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("মাস ১", style = MaterialTheme.typography.labelSmall)
                    Text("মাস ৫", style = MaterialTheme.typography.labelSmall)
                    Text("মাস ১০", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

