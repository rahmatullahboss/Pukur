package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.local.CashflowScenarioEntity
import com.example.domain.CostComparisonEngine
import com.example.domain.FarmingSystem
import com.example.ui.components.AlertBanner
import com.example.ui.components.CashflowLineChart
import com.example.ui.components.CostComparisonBarChart
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SafeGreen

@Composable
fun CostCashflowTab(
    activeSystem: FarmingSystem,
    initialAreaDecimal: Double,
    initialBudgetBdt: Double,
    initialFishPrice: Double,
    farmingMode: Int,
    savedScenarios: List<CashflowScenarioEntity>,
    onSaveScenario: (nameBn: String, areaDec: Double, budget: Double, fishPrice: Double, eggPrice: Double, mode: Int) -> Unit,
    onDeleteScenario: (CashflowScenarioEntity) -> Unit
) {
    val isCarpSystem = activeSystem == FarmingSystem.INTEGRATED_ZERO_WASTE ||
        activeSystem == FarmingSystem.COMMERCIAL_CARP_POLY
    var areaDec by remember(initialAreaDecimal) { mutableDoubleStateOf(initialAreaDecimal.coerceIn(10.0, 100.0)) }
    var budgetText by remember(initialBudgetBdt) {
        mutableStateOf(if (initialBudgetBdt >= 15_000.0) initialBudgetBdt.toInt().toString() else "50000")
    }
    var fishPriceText by remember(initialFishPrice) { mutableStateOf(initialFishPrice.toInt().toString()) }
    var eggPriceText by remember { mutableStateOf("13") }

    val budget = budgetText.toDoubleOrNull()?.coerceAtLeast(15_000.0) ?: 50_000.0
    val fishPrice = fishPriceText.toDoubleOrNull()?.coerceAtLeast(80.0) ?: initialFishPrice
    val eggPrice = eggPriceText.toDoubleOrNull()?.coerceAtLeast(5.0) ?: 13.0

    val comp = CostComparisonEngine.compare(areaDec, budget, fishPrice, eggPrice)
    val cashflow = CostComparisonEngine.simulateTenMonthCashflow(areaDec, budget, fishPrice, eggPrice)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "খরচ তুলনা ও ১০ মাসের ক্যাশফ্লো",
                subtitle = "গতানুগতিক ফিড-ভিত্তিক কার্প বনাম সমন্বিত জিরো-ওয়েস্ট (মাছ + হাঁস + সবজি)",
                icon = Icons.AutoMirrored.Rounded.CompareArrows
            )
        }
        if (!isCarpSystem) {
            item {
                AlertBanner(
                    title = "তুলনামূলক মডেল তথ্য",
                    message = "আপনার সক্রিয় পুকুরটি '${activeSystem.shortTitleBn}'। নিচের তুলনাটি কার্প বনাম সমন্বিত হাঁস-সবজি চাষের সম্ভাব্য খরচ সাশ্রয় বোঝানোর জন্য দেওয়া হয়েছে।",
                    severity = "INFO"
                )
            }
        }

        // Interactive Controls
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "পুকুরের আয়তন পরীক্ষা করুন: ${BanglaUtils.formatDecimal(areaDec, 0)} শতাংশ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = areaDec.toFloat(),
                        onValueChange = { areaDec = it.toDouble() },
                        valueRange = 10f..100f,
                        steps = 17
                    )
                    Text("বাজেট নির্বাচন করুন:", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = budget == 50_000.0,
                            onClick = { budgetText = "50000" },
                            label = { Text("৳ ৫০,০০০") }
                        )
                        FilterChip(
                            selected = budget == 100_000.0,
                            onClick = { budgetText = "100000" },
                            label = { Text("৳ ১,০০,০০০") }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = budgetText,
                            onValueChange = { budgetText = it },
                            label = { Text("মোট বাজেট (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = fishPriceText,
                            onValueChange = { fishPriceText = it },
                            label = { Text("মাছ (৳/কেজি)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = eggPriceText,
                            onValueChange = { eggPriceText = it },
                            label = { Text("ডিম (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }
            }
        }

        // Savings Highlight Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "আপনার আনুমানিক ফিড সাশ্রয়",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${BanglaUtils.formatCurrency(comp.feedSavedBdt)} (${BanglaUtils.toBn(comp.feedSavedPercent)}% কম খরচ!)",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = SafeGreen
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "সমন্বিত চাষে সম্ভাব্য বাড়তি লাভ: ${BanglaUtils.formatCurrency(comp.extraProfitBdt.coerceAtLeast(0.0))}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Side-by-Side Comparison Cards
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ComparisonCard(
                    title = "গতানুগতিক চাষ",
                    feedText = BanglaUtils.formatCurrency(comp.traditional.feedCostBdt),
                    profitText = BanglaUtils.formatCurrency(comp.traditional.netProfitBdt),
                    roiText = "${BanglaUtils.toBn(comp.traditional.roiPercent)}%",
                    accent = EmergencyRed,
                    note = "শুধু ফিড (${BanglaUtils.toBn(comp.traditional.feedSharePercent)}% খরচ)",
                    modifier = Modifier.weight(1f)
                )
                ComparisonCard(
                    title = "সমন্বিত জিরো-ওয়েস্ট",
                    feedText = BanglaUtils.formatCurrency(comp.integrated.feedCostBdt),
                    profitText = BanglaUtils.formatCurrency(comp.integrated.netProfitBdt),
                    roiText = "${BanglaUtils.toBn(comp.integrated.roiPercent)}%",
                    accent = SafeGreen,
                    note = "ডিম ও সবজি থেকে আগাম আয়",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Bar Comparison Chart
        item {
            CostComparisonBarChart(
                tradFeedCost = comp.traditional.feedCostBdt,
                intFeedCost = comp.integrated.feedCostBdt,
                tradProfit = comp.traditional.netProfitBdt,
                intProfit = comp.integrated.netProfitBdt
            )
        }

        // 10-Month Cashflow Line Chart
        item {
            CashflowLineChart(
                cumulativeValues = cashflow.rows.map { it.cumulativeBdt },
                breakEvenMonth = cashflow.breakEvenMonth
            )
        }

        // Month 1..10 Table
        item {
            SectionHeader(
                title = "মাসওয়ারি আয়-ব্যয় ছক (মাস ১–১০)",
                subtitle = "মোট নিট লাভ: ${BanglaUtils.formatCurrency(cashflow.totalNetProfitBdt)} • ROI ${BanglaUtils.toBn(cashflow.roiPercent)}%",
                icon = Icons.AutoMirrored.Rounded.TrendingUp
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    cashflow.rows.forEachIndexed { idx, r ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.25f)) {
                                Text(r.labelBn, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text(r.noteBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                Text("ব্যয়: ${BanglaUtils.formatCurrency(r.outflowBdt)}", style = MaterialTheme.typography.labelSmall, color = EmergencyRed)
                                val inflow = r.eggVegInflowBdt + r.fishInflowBdt
                                if (inflow > 0) {
                                    Text("আয়: ${BanglaUtils.formatCurrency(inflow)}", style = MaterialTheme.typography.labelSmall, color = SafeGreen)
                                }
                                Text(
                                    "জমা: ${BanglaUtils.formatCurrency(r.cumulativeBdt)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (r.cumulativeBdt >= 0) SafeGreen else EmergencyRed
                                )
                            }
                        }
                        if (idx < cashflow.rows.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val label = "${BanglaUtils.formatDecimal(areaDec, 0)} শতাংশ • বাজেট ${BanglaUtils.formatCurrency(budget)}"
                    onSaveScenario(label, areaDec, budget, fishPrice, eggPrice, farmingMode)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("এই পরিকল্পনাটি সংরক্ষণ করুন")
            }
        }

        if (savedScenarios.isNotEmpty()) {
            item { Text("সংরক্ষিত পরিকল্পনা সমূহ:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold) }
            items(savedScenarios, key = { it.id }) { sc ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sc.nameBn, fontWeight = FontWeight.Bold)
                            Text(
                                "মাছ ${BanglaUtils.formatCurrency(sc.fishPricePerKg)}/কেজি • ডিম ${BanglaUtils.formatCurrency(sc.eggPricePerPiece)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteScenario(sc) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "মুছুন")
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun ComparisonCard(
    title: String,
    feedText: String,
    profitText: String,
    roiText: String,
    accent: androidx.compose.ui.graphics.Color,
    note: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
            Text("ফিড খরচ: $feedText", style = MaterialTheme.typography.bodySmall)
            Text("নিট লাভ: $profitText", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(
                    text = "ROI: $roiText",
                    color = accent,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
            Text(note, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
