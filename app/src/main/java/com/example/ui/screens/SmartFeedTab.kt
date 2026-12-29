package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SetMeal
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.local.FeedMixLogEntity
import com.example.data.local.GrowthLogEntity
import com.example.data.local.PondProfile
import com.example.data.local.WeatherCacheEntity
import com.example.data.remote.OpenMeteoClient
import com.example.domain.FarmingSystem
import com.example.domain.FeedOptimizerEngine
import com.example.ui.components.AlertBanner
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SafeGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartFeedTab(
    pond: PondProfile,
    activeSystem: FarmingSystem,
    weather: WeatherCacheEntity?,
    growthLogs: List<GrowthLogEntity>,
    feedLogs: List<FeedMixLogEntity>,
    onAddFeedLog: (typeBn: String, qtyKg: Double, costBdt: Double, soaked24h: Boolean, noteBn: String) -> Unit,
    onDeleteFeedLog: (FeedMixLogEntity) -> Unit
) {
    val areaDecimal = pond.areaDecimal
    val isCarpSystem = activeSystem == FarmingSystem.INTEGRATED_ZERO_WASTE ||
        activeSystem == FarmingSystem.COMMERCIAL_CARP_POLY

    var mixTargetText by remember { mutableStateOf("20") }
    val mixKg = mixTargetText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 20.0
    val recipe = FeedOptimizerEngine.buildHomemadeRecipe(mixKg)

    val feedTypes = remember(activeSystem) {
        when (activeSystem) {
            FarmingSystem.SHRIMP_PRAWN_MIXED -> listOf("ডুবন্ত চিংড়ি ফিড", "নার্সারি ক্রাম্বল", "মিনারেল/প্রোবায়োটিক")
            FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA -> listOf("ভাসমান ফিড", "ডুবন্ত ফিড", "স্টার্টার ফিড")
            FarmingSystem.HIGH_VALUE_CATFISH -> listOf("পাউডার/ক্রাম্বল ফিড", "ভাসমান ফিড", "ডুবন্ত ফিড")
            else -> listOf("ঘরোয়া খৈল-কুঁড়া", "ভাসমান ফিড", "ডুবন্ত ফিড", "ফ্রি ঘাস")
        }
    }
    var selectedFeedType by remember(activeSystem) { mutableStateOf(feedTypes.first()) }
    var logQtyText by remember { mutableStateOf("") }
    var logCostText by remember { mutableStateOf("") }
    var soaked24h by remember { mutableStateOf(true) }

    val avgDensity = (activeSystem.stockingDensityMinPerDec + activeSystem.stockingDensityMaxPerDec) / 2.0
    val totalFishEst = (avgDensity * areaDecimal * 0.85).toInt().coerceAtLeast(1)
    val defaultWt = when (activeSystem) {
        FarmingSystem.SHRIMP_PRAWN_MIXED -> 30.0
        FarmingSystem.HIGH_VALUE_CATFISH -> 80.0
        else -> 250.0
    }
    val avgWeightG = growthLogs.firstOrNull()?.avgWeightGrams
        ?: pond.currentAvgWeightG.takeIf { it > 0.0 }
        ?: defaultWt
    val totalBiomassKg = (totalFishEst * avgWeightG) / 1000.0
    val grassCarpBiomassKg = if (isCarpSystem) ((4 * areaDecimal * 0.85) * avgWeightG) / 1000.0 else 0.0
    val risk = OpenMeteoClient.assessRisk(weather)

    val baseFeedRate = when (activeSystem) {
        FarmingSystem.INTEGRATED_ZERO_WASTE -> 0.025
        FarmingSystem.COMMERCIAL_CARP_POLY -> 0.025
        FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA -> 0.035
        FarmingSystem.HIGH_VALUE_CATFISH -> 0.04
        FarmingSystem.SHRIMP_PRAWN_MIXED -> 0.03
    }
    val mult = (100 - risk.feedReductionPercent).coerceIn(0, 100) / 100.0
    val ration = FeedOptimizerEngine.splitDailyRation(totalBiomassKg, grassCarpBiomassKg, risk.feedReductionPercent)
    val dailySystemFeedKg = totalBiomassKg * baseFeedRate * mult
    val morningFeedKg = if (isCarpSystem) ration.morningSuppKg else dailySystemFeedKg * 0.50
    val afternoonFeedKg = if (isCarpSystem) ration.afternoonSuppKg else dailySystemFeedKg * 0.50

    // FCR calculation from commercial/homemade logs vs weight gain
    val totalPaidFeedKg = feedLogs.filter { it.feedTypeBn != "ফ্রি ঘাস" }.sumOf { it.quantityKg }
    val sortedGrowth = growthLogs.sortedBy { it.timestampMillis }
    val startWeightFallback = when (activeSystem) {
        FarmingSystem.SHRIMP_PRAWN_MIXED -> 5.0
        FarmingSystem.HIGH_VALUE_CATFISH -> 10.0
        else -> 25.0
    }
    val weightGainPerFishG = if (sortedGrowth.size >= 2) {
        (sortedGrowth.last().avgWeightGrams - sortedGrowth.first().avgWeightGrams).coerceAtLeast(0.0)
    } else {
        (avgWeightG - startWeightFallback).coerceAtLeast(0.0)
    }
    val totalGainKg = (weightGainPerFishG * totalFishEst) / 1000.0
    val fcr = FeedOptimizerEngine.evaluateFcr(
        totalCommercialFeedKg = totalPaidFeedKg,
        totalFishGainKg = totalGainKg,
        targetGoodMax = activeSystem.targetFcrMax.coerceAtMost(1.35),
        targetWarnMax = activeSystem.targetFcrMax + 0.15
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "স্মার্ট ফিড ও FCR অপটিমাইজার",
                subtitle = "${activeSystem.shortTitleBn} • লক্ষ্য FCR ${BanglaUtils.formatDecimal(activeSystem.targetFcrMin, 1)}–${BanglaUtils.formatDecimal(activeSystem.targetFcrMax, 1)}",
                icon = Icons.Rounded.Restaurant
            )
        }

        // Daily Ration Splitter
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "আজকের সকাল ও বিকালের রেশন ভাগ",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (ration.weatherCutPercent > 0) {
                        Text(
                            text = "আবহাওয়ার কারণে খাবার ${BanglaUtils.toBn(ration.weatherCutPercent)}% কমানো হয়েছে!",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (isCarpSystem) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("সকাল — ঘাস/কলাপাতা:", style = MaterialTheme.typography.bodyMedium)
                            Text("${BanglaUtils.formatDecimal(ration.morningGrassKg, 1)} কেজি", fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("বিকাল — ঘাস/কলাপাতা:", style = MaterialTheme.typography.bodyMedium)
                            Text("${BanglaUtils.formatDecimal(ration.afternoonGrassKg, 1)} কেজি", fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider()
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isCarpSystem) "সকাল — সম্পূরক/ফিড:" else "সকাল — ফিড:", style = MaterialTheme.typography.bodyMedium)
                        Text("${BanglaUtils.formatDecimal(morningFeedKg, 2)} কেজি", fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(if (isCarpSystem) "বিকাল — সম্পূরক/ফিড:" else "বিকাল — ফিড:", style = MaterialTheme.typography.bodyMedium)
                        Text("${BanglaUtils.formatDecimal(afternoonFeedKg, 2)} কেজি", fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "আনুমানিক বায়োমাস: ${BanglaUtils.formatDecimal(totalBiomassKg, 1)} কেজি (গড় ওজন ${BanglaUtils.formatWeightGrams(avgWeightG)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // System-specific feed guidance OR Low-Cost Homemade Carp Recipe
        if (isCarpSystem) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "কম খরচে ঘরোয়া খাবার রেসিপি",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = mixTargetText,
                            onValueChange = { mixTargetText = it },
                            label = { Text("মোট কত কেজি খাবার বানাবেন?") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        RecipeRow("সরিষার খৈল (৩০%)", BanglaUtils.formatWeightGrams(recipe.mustardOilcakeKg * 1000))
                        RecipeRow("চালের কুঁড়া (৪৫%)", BanglaUtils.formatWeightGrams(recipe.riceBranKg * 1000))
                        RecipeRow("গমের ভুসি / ভুট্টা ভাঙা (২৩%)", BanglaUtils.formatWeightGrams(recipe.wheatBranMaizeKg * 1000))
                        RecipeRow("লবণ ও ভিটামিন (২%)", BanglaUtils.formatWeightGrams(recipe.saltVitaminKg * 1000))
                        HorizontalDivider()
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("ঘরোয়া খরচ: ${BanglaUtils.formatCurrency(recipe.homemadeCostBdt)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("সাশ্রয়: ${BanglaUtils.formatCurrency(recipe.savedBdt)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = SafeGreen)
                        }
                        AlertBanner(
                            title = "বাধ্যতামূলক ২৪ ঘণ্টার সতর্কতা!",
                            message = "সরিষার খৈল অবশ্যই ২৪ ঘণ্টা পানিতে ভিজিয়ে তারপর দেবেন, শুকনো বা কাঁচা দিলে মাছের পেট ফাঁপতে পারে।",
                            severity = "WARNING"
                        )
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${activeSystem.shortTitleBn}: প্রোটিন ফিড নির্দেশনা",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("প্রস্তাবিত প্রোটিন মাত্রা: ${activeSystem.proteinPercentBn}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = when (activeSystem) {
                                FarmingSystem.SHRIMP_PRAWN_MIXED -> "• ডুবন্ত চিংড়ি ফিড দিনে ২–৩ বার (সকাল, বিকাল ও সন্ধ্যার পর বেশি) চেক-ট্রেতে দিন।\n• খোলস বদলের দিনগুলোতে খাবার ২০–৩০% কমিয়ে রাখুন।"
                                FarmingSystem.HIGH_VALUE_CATFISH -> "• ছোট পোনায় পাউডার/ক্রাম্বল, বড় হলে ২–৩ মিমি ভাসমান/ডুবন্ত ফিড দিন।\n• সপ্তাহে ১ দিন খাবার বন্ধ রাখলে পানির অ্যামোনিয়া ও রোগ কমে।"
                                else -> "• মাছের ওজন অনুযায়ী দিনে ২ বার ভাসমান প্রোটিন ফিড দিন যাতে অপচয় দেখা যায়।\n• প্রতি ১৫ দিনে ২০–৩০% পানি বদলান ও অতিরিক্ত ফিড দেওয়া এড়িয়ে চলুন।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // FCR Status Card
        item {
            AlertBanner(
                title = "FCR অপচয় বিশ্লেষণ: ${fcr.labelBn}",
                message = fcr.adviceBn,
                severity = fcr.severity
            )
        }

        // 30-Minute Feed Tray Check Guide
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.SetMeal, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "৩০-মিনিট খাবার ট্রে পরীক্ষা (অপচয় শূন্যে নামান)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "• একটি বাঁশের বা নাইলন জালের ট্রেতে অল্প খাবার দিয়ে পুকুরের ১.৫–২ ফুট নিচে ডুবিয়ে রাখুন।\n• ৩০–৬০ মিনিট পর তুলে দেখুন — খাবার শেষ হয়ে গেলে পরিমাণ ঠিক আছে।\n• খাবার অবশিষ্ট থাকলে পরের দিন ১০–১৫% কমিয়ে দিন যাতে তলায় পচে গ্যাস না হয়।",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Add Feed Log
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("খাবারের লগ যুক্ত করুন (FCR হিসাবের জন্য)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        feedTypes.forEach { t ->
                            FilterChip(selected = selectedFeedType == t, onClick = { selectedFeedType = t }, label = { Text(t) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = logQtyText,
                            onValueChange = { logQtyText = it },
                            label = { Text("পরিমাণ (কেজি)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = logCostText,
                            onValueChange = { logCostText = it },
                            label = { Text("খরচ (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (selectedFeedType == "ঘরোয়া খৈল-কুঁড়া") {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = soaked24h, onCheckedChange = { soaked24h = it })
                            Text("সরিষার খৈল ২৪ ঘণ্টা ভিজিয়ে রাখা হয়েছে", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Button(
                        onClick = {
                            val qty = logQtyText.toDoubleOrNull()
                            val cost = logCostText.toDoubleOrNull() ?: 0.0
                            if (qty != null && qty > 0) {
                                onAddFeedLog(selectedFeedType, qty, cost, soaked24h, "")
                                logQtyText = ""
                                logCostText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("খাবারের লগ সংরক্ষণ করুন")
                    }
                }
            }
        }

        items(feedLogs, key = { it.id }) { f ->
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
                    Column {
                        Text("${f.feedTypeBn} — ${BanglaUtils.formatDecimal(f.quantityKg, 1)} কেজি", fontWeight = FontWeight.Bold)
                        Text(
                            "${BanglaUtils.formatCurrency(f.costBdt)} • ${BanglaUtils.formatDateBn(f.timestampMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteFeedLog(f) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "মুছুন")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun RecipeRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}
