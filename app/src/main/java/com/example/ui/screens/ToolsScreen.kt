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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.local.CheckInLogEntity
import com.example.data.local.ExpenseLogEntity
import com.example.data.local.GrowthLogEntity
import com.example.data.local.MortalityLogEntity
import com.example.data.local.PondProfile
import com.example.data.local.WeatherCacheEntity
import com.example.data.remote.OpenMeteoClient
import com.example.domain.ChemicalItem
import com.example.domain.PondCalculator
import com.example.ui.components.AlertBanner
import com.example.ui.components.GrowthTrendChart
import com.example.ui.components.SecchiDepthChart
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SafeGreen

@Composable
fun ToolsScreen(
    pond: PondProfile?,
    weather: WeatherCacheEntity?,
    marketPricePerKg: Double,
    checkInLogs: List<CheckInLogEntity>,
    growthLogs: List<GrowthLogEntity>,
    expenseLogs: List<ExpenseLogEntity>,
    mortalityLogs: List<MortalityLogEntity>,
    cashflowScenarios: List<com.example.data.local.CashflowScenarioEntity>,
    feedMixLogs: List<com.example.data.local.FeedMixLogEntity>,
    marketPriceGrades: List<com.example.data.local.MarketPriceGradeEntity>,
    onAddGrowthLog: (speciesBn: String, avgGrams: Double, sampleCount: Int) -> Unit,
    onDeleteGrowthLog: (GrowthLogEntity) -> Unit,
    onAddExpenseLog: (type: String, categoryBn: String, amountBdt: Double, noteBn: String) -> Unit,
    onDeleteExpenseLog: (ExpenseLogEntity) -> Unit,
    onAddMortalityLog: (speciesBn: String, count: Int, symptomsBn: String) -> Unit,
    onDeleteMortalityLog: (MortalityLogEntity) -> Unit,
    onSaveScenario: (nameBn: String, areaDec: Double, budget: Double, fishPrice: Double, eggPrice: Double, mode: Int) -> Unit,
    onDeleteScenario: (com.example.data.local.CashflowScenarioEntity) -> Unit,
    onAddFeedLog: (typeBn: String, qtyKg: Double, costBdt: Double, soaked24h: Boolean, noteBn: String) -> Unit,
    onDeleteFeedLog: (com.example.data.local.FeedMixLogEntity) -> Unit,
    onSaveMarketGrade: (com.example.data.local.MarketPriceGradeEntity) -> Unit,
    onUpdateMarketPrice: (Double) -> Unit,
    onJumpAiDoctor: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "মজুদ ও মোড",
        "খরচ তুলনা ও ক্যাশফ্লো",
        "স্মার্ট ফিড ও FCR",
        "বাজার ও বিক্রি",
        "ওষুধ ও সার",
        "বৃদ্ধি ও আহরণ",
        "আয়-ব্যয় ও চার্ট"
    )

    if (pond == null) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "এখনো কোনো পুকুর যুক্ত করা হয়নি",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "সঠিক পোনা, চুন, খাবার ও লাভের হিসাব দেখতে উপরের সেটিংস বোতাম থেকে আপনার পুকুরের আয়তন, গভীরতা ও জেলা যুক্ত করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    val area = pond.areaDecimal
    val depth = pond.avgDepthFeet
    val ducks = pond.duckEnabled
    val modeCode = pond.farmingMode
    val hasRoad = pond.hasRoadAccess
    val activeSystem = com.example.domain.FarmingSystem.fromCode(pond.farmingSystem)

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        when (selectedTab) {
            0 -> StockingCalculatorTab(
                activeSystem = activeSystem,
                salinityPpt = pond.salinityPpt,
                initialArea = area,
                initialDepth = depth,
                initialDuck = ducks && activeSystem.hasDucks,
                initialModeCode = modeCode,
                hasRoadAccess = hasRoad,
                marketPricePerKg = marketPricePerKg
            )
            1 -> CostCashflowTab(
                activeSystem = activeSystem,
                initialAreaDecimal = area,
                initialBudgetBdt = pond.budgetBdt,
                initialFishPrice = marketPricePerKg,
                farmingMode = modeCode,
                savedScenarios = cashflowScenarios,
                onSaveScenario = onSaveScenario,
                onDeleteScenario = onDeleteScenario
            )
            2 -> SmartFeedTab(
                pond = pond,
                activeSystem = activeSystem,
                weather = weather,
                growthLogs = growthLogs,
                feedLogs = feedMixLogs,
                onAddFeedLog = onAddFeedLog,
                onDeleteFeedLog = onDeleteFeedLog
            )
            3 -> MarketDecisionTab(
                activeSystem = activeSystem,
                areaDecimal = area,
                depthFeet = depth,
                grades = marketPriceGrades,
                onSaveGrade = onSaveMarketGrade
            )
            4 -> ChemicalCalculatorTab(area, depth)
            5 -> GrowthAndHarvestTab(
                pond = pond,
                activeSystem = activeSystem,
                weather = weather,
                growthLogs = growthLogs,
                expenseLogs = expenseLogs,
                marketPricePerKg = marketPricePerKg,
                onAddGrowth = onAddGrowthLog,
                onDeleteGrowth = onDeleteGrowthLog,
                onUpdateMarketPrice = onUpdateMarketPrice
            )
            6 -> FinanceAndAnalyticsTab(
                activeSystem = activeSystem,
                checkInLogs = checkInLogs,
                growthLogs = growthLogs,
                expenseLogs = expenseLogs,
                mortalityLogs = mortalityLogs,
                onAddExpense = onAddExpenseLog,
                onDeleteExpense = onDeleteExpenseLog,
                onAddMortality = onAddMortalityLog,
                onDeleteMortality = onDeleteMortalityLog,
                onJumpAiDoctor = onJumpAiDoctor
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StockingCalculatorTab(
    activeSystem: com.example.domain.FarmingSystem,
    salinityPpt: Double,
    initialArea: Double,
    initialDepth: Double,
    initialDuck: Boolean,
    initialModeCode: Int,
    hasRoadAccess: Boolean,
    marketPricePerKg: Double
) {
    var areaText by remember(initialArea) { mutableStateOf(initialArea.toInt().toString()) }
    var depthText by remember(initialDepth) { mutableStateOf(initialDepth.toString()) }
    var duckEnabled by remember(initialDuck, activeSystem) { mutableStateOf(initialDuck && activeSystem.hasDucks) }
    var selectedModeCode by remember(initialModeCode) { mutableIntStateOf(initialModeCode) }

    val areaVal = areaText.toDoubleOrNull()?.coerceAtLeast(1.0) ?: initialArea
    val depthVal = depthText.toDoubleOrNull()?.coerceIn(1.5, 12.0) ?: initialDepth
    val isCarpSystem = activeSystem == com.example.domain.FarmingSystem.INTEGRATED_ZERO_WASTE ||
        activeSystem == com.example.domain.FarmingSystem.COMMERCIAL_CARP_POLY
    val result = com.example.domain.FarmingModeEngine.calculate(
        areaDecimal = areaVal,
        depthFeet = depthVal,
        duckEnabled = duckEnabled && activeSystem.hasDucks,
        requestedModeCode = selectedModeCode,
        marketPricePerKg = marketPricePerKg
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "${activeSystem.shortTitleBn}: পোনা ও ব্যবস্থাপনা হিসাব",
                subtitle = activeSystem.subtitleBn,
                icon = Icons.Rounded.Water
            )
        }

        // System-specific targets card (all 5 systems)
        item {
            val scale = com.example.domain.PondCalculator.depthScaleFactor(depthVal)
            val sysMin = (areaVal * activeSystem.stockingDensityMinPerDec * scale).toInt()
            val sysMax = (areaVal * activeSystem.stockingDensityMaxPerDec * scale).toInt()
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "পদ্ধতি অনুযায়ী সুপারিশকৃত মজুদ: ${BanglaUtils.toBn(sysMin)} – ${BanglaUtils.toBn(sysMax)} টি",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text("প্রোটিন লক্ষ্য: ${activeSystem.proteinPercentBn}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "আদর্শ FCR: ${BanglaUtils.formatDecimal(activeSystem.targetFcrMin, 1)}–${BanglaUtils.formatDecimal(activeSystem.targetFcrMax, 1)} • সময়: ${BanglaUtils.toBn(activeSystem.harvestMonthsMin)}–${BanglaUtils.toBn(activeSystem.harvestMonthsMax)} মাস",
                        style = MaterialTheme.typography.bodySmall
                    )
                    HorizontalDivider()
                    activeSystem.speciesRatios.forEach { (layer, species, pctAndRole) ->
                        val (pct, role) = pctAndRole
                        val cMin = (sysMin * pct / 100.0).toInt()
                        val cMax = (sysMax * pct / 100.0).toInt()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("$species ($layer — ${BanglaUtils.toBn(pct)}%)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                Text(role, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${BanglaUtils.toBn(cMin)}–${BanglaUtils.toBn(cMax)} টি", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Shrimp / Prawn Salinity & Molting Mineral Dosage Card
        if (activeSystem.needsSalinityMolting) {
            val scale = com.example.domain.PondCalculator.depthScaleFactor(depthVal)
            val dolomiteMinG = areaVal * 200.0 * scale
            val dolomiteMaxG = areaVal * 300.0 * scale
            val mineralG = areaVal * 100.0 * scale
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "চিংড়ি খোলস বদল ও লবণাক্ততা ডোজ (Molting)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "বর্তমান লবণাক্ততা: ${BanglaUtils.formatDecimal(salinityPpt, 1)} ppt (গলদা ০–৫, বাগদা ১০–২৫ ppt আদর্শ)",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "ডলোমাইট চুন: ${BanglaUtils.formatWeightGrams(dolomiteMinG)} – ${BanglaUtils.formatWeightGrams(dolomiteMaxG)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "মিনারেল মিক্স: ${BanglaUtils.formatWeightGrams(mineralG)} (পূর্ণিমা/অমাবস্যার ৩ দিন আগে)",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // High-Density Pangas / Tilapia / Catfish Ammonia & Water-Exchange Calculator
        if (activeSystem.needsHighDensityAmmonia) {
            val approxVolumeLiters = areaVal * 40.47 * (depthVal * 0.3048) * 1000.0
            val exchange20L = (approxVolumeLiters * 0.20) / 1000.0 // m³
            val exchange30L = (approxVolumeLiters * 0.30) / 1000.0 // m³
            val (zeoMinG, zeoMaxG) = com.example.domain.PondCalculator.calculateChemicalDosage(ChemicalItem.ZEOLITE, areaVal, depthVal)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "অ্যামোনিয়া ও পানি পরিবর্তন ক্যালকুলেটর (প্রতি ১৫ দিনে)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmergencyRed
                        )
                        Text(
                            text = "পানি বদলান (২০–৩০%): ~${BanglaUtils.formatDecimal(exchange20L, 1)} – ${BanglaUtils.formatDecimal(exchange30L, 1)} ঘনমিটার (অথবা পানির উচ্চতার ১–১.৫ ফুট)",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "অ্যামোনিয়া রোধে জিওলাইট ডোজ: ${BanglaUtils.formatWeightGrams(zeoMinG)} – ${BanglaUtils.formatWeightGrams(zeoMaxG)}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "সতর্কতা: অ্যামোনিয়া ০.৫ ppm-এর বেশি হলে খাবার ১–২ দিন বন্ধ রাখুন।",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmergencyRed
                        )
                    }
                }
            }
        }

        // 3-Tier Mode Selector (shown prominently for Carp / Integrated systems)
        if (isCarpSystem) {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    com.example.domain.FarmingMode.entries.forEach { m ->
                        FilterChip(
                            selected = selectedModeCode == m.code,
                            onClick = { selectedModeCode = m.code },
                            label = { Text(m.titleBn.substringBefore(":")) }
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = result.mode.subtitleBn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (isCarpSystem && result.mode3BlockedByDepth) {
            item {
                AlertBanner(
                    title = "গভীরতা < ৩.৫ ফুট: মোড ৩ লক করা হয়েছে!",
                    message = "অগভীর পুকুরে বাণিজ্যিক উচ্চ-ঘনত্ব চাষে অক্সিজেন সংকটে বড় ক্ষতি হতে পারে। আপাতত মোড ১ দেখানো হচ্ছে।",
                    severity = "EMERGENCY"
                )
            }
        } else if (isCarpSystem && result.shallowDepthApplied) {
            item {
                AlertBanner(
                    title = "অগভীর পুকুর সুরক্ষা: ২০% কম পোনা",
                    message = "গরমে মাছের ছায়ার জন্য এক কোণে ১০–১৫% কচুরিপানা বাঁশের ফ্রেমে বেঁধে রাখুন ও ৬ মাসের ছোট সাইকেল করুন।",
                    severity = "WARNING"
                )
            }
        }

        if (isCarpSystem && result.mode.requiresAerator) {
            item {
                AlertBanner(
                    title = "বাধ্যতামূলক ১ HP প্যাডেল হুইল এয়ারেটর সতর্কতা!",
                    message = "সাইকেল-২ (মোড ৩)-এ ১ HP এয়ারেটর ও সাইকেল-১ অভিজ্ঞতা ছাড়া কখনোই যাবেন না। ফিড অনুপাত: ৬০% ডুবন্ত + ৪০% ভাসমান।",
                    severity = "EMERGENCY"
                )
            }
        }

        if (activeSystem.hasDucks && duckEnabled) {
            item {
                AlertBanner(
                    title = "বাধ্যতামূলক ৪-ইঞ্চি নিয়ম!",
                    message = "হাঁসসহ চাষ করলে প্রতিটি পোনা অবশ্যই কমপক্ষে ৪ ইঞ্চি লম্বা হতে হবে — নাহলে হাঁস ছোট পোনা খেয়ে ফেলবে।",
                    severity = "WARNING"
                )
            }
        }

        if (isCarpSystem && result.mode == com.example.domain.FarmingMode.HIGH_VALUE_HYBRID) {
            item {
                AlertBanner(
                    title = "কেন দামি মাছগুলো নিরাপদে একসাথে বাড়ে?",
                    message = "রুই (মাঝে), কাতলা (মাঝ-উপরে) ও মৃগেল (নিচে) আলাদা স্তরে খাবার খায়। সিলভার (১২%) শেওলা ও গ্রাস কার্প (৮%) ঘাস খেয়ে পানি পরিষ্কার রাখে, ফলে বাণিজ্যিক ফিড খরচ প্রায় অর্ধেক হয়!",
                    severity = "INFO"
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = areaText,
                            onValueChange = { areaText = it },
                            label = { Text("আয়তন (শতাংশ)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = depthText,
                            onValueChange = { depthText = it },
                            label = { Text("গড় গভীরতা (ফুট)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (activeSystem.hasDucks) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("হাঁসসহ সমন্বিত চাষ", style = MaterialTheme.typography.bodyMedium)
                            Switch(checked = duckEnabled, onCheckedChange = { duckEnabled = it })
                        }
                    }
                }
            }
        }

        if (isCarpSystem) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "মোট নিরাপদ পোনা: ${BanglaUtils.toBn(result.totalMin)} – ${BanglaUtils.toBn(result.totalMax)} টি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (activeSystem.hasDucks && duckEnabled) {
                            Text(
                                text = "সর্বোচ্চ হাঁস: ${BanglaUtils.toBn(result.ducksMin)} – ${BanglaUtils.toBn(result.ducksMax)} টি",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "খাবার নির্দেশনা: ${result.mode.feedGuideBn}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Commercial Cycle 2 Projection Card
            if (result.commercialYieldKg != null && result.commercialNetProfitBdt != null && result.commercialRoiPercent != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("সাইকেল-২ বাণিজ্যিক ফলাফল (আনুমানিক)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("সম্ভাব্য উৎপাদন: ${BanglaUtils.formatDecimal(result.commercialYieldKg, 0)} কেজি (~৫০ কেজি/শতাংশ)")
                            Text("আনুমানিক পরিচালন ব্যয়: ${BanglaUtils.formatCurrency(result.commercialCostBdt ?: 0.0)}")
                            Text("সম্ভাব্য বিক্রি: ${BanglaUtils.formatCurrency(result.commercialRevenueBdt ?: 0.0)}")
                            Text(
                                "নিট লাভ: ${BanglaUtils.formatCurrency(result.commercialNetProfitBdt)} (ROI ~${BanglaUtils.toBn(result.commercialRoiPercent)}%)",
                                fontWeight = FontWeight.Bold,
                                color = SafeGreen
                            )
                        }
                    }
                }
            }

            items(result.species) { layer ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${layer.layerBn} (${BanglaUtils.toBn(layer.sharePercent)}%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(layer.speciesBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(layer.roleBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "${BanglaUtils.toBn(layer.countMin)}–${BanglaUtils.toBn(layer.countMax)} টি",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (!hasRoadAccess) "পুকুর প্রস্তুতির উপকরণ (রাস্তাহীন ছোট লট মোড)" else "পুকুর প্রস্তুতির উপকরণ (৪.৫ ফুট অনুপাতে)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (!hasRoadAccess) {
                            Spacer(Modifier.height(4.dp))
                            val estLimeKg = areaVal * com.example.domain.PondCalculator.depthScaleFactor(depthVal)
                            Text(
                                text = "চুন পরিবহন পরামর্শ: ${com.example.domain.FarmingModeEngine.splitPortableBatches(estLimeKg, 20.0)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        result.prepInputs.forEach { input ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(input.labelBn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(input.noteBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(input.amountTextBn, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        } else {
            // Non-carp system tailored preparation & biosecurity checklist
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${activeSystem.shortTitleBn}: প্রস্তুতি ও নিরাপত্তা নির্দেশনা",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (!hasRoadAccess) {
                            val estLimeKg = areaVal * com.example.domain.PondCalculator.depthScaleFactor(depthVal)
                            Text(
                                text = "রাস্তাহীন পরিবহন পরামর্শ: ${com.example.domain.FarmingModeEngine.splitPortableBatches(estLimeKg, 20.0)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        activeSystem.systemChecklistBn.forEach { (title, detail) ->
                            Column {
                                Text("• $title", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text("  $detail", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChemicalCalculatorTab(area: Double, depth: Double) {
    var selectedChemicals by remember { mutableStateOf(setOf(ChemicalItem.LIME_MONTHLY)) }
    val conflicts = PondCalculator.detectChemicalConflicts(selectedChemicals)
    val scalePct = (PondCalculator.depthScaleFactor(depth) * 100).toInt()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "গভীরতা-ভিত্তিক ওষুধ ও সার ক্যালকুলেটর",
                subtitle = "পুকুর ${BanglaUtils.formatDecimal(area, 1)} শতাংশ • গভীরতা ${BanglaUtils.formatDecimal(depth, 1)} ফুট (মাত্রা অনুপাত: ${BanglaUtils.toBn(scalePct)}%)",
                icon = Icons.Rounded.Medication
            )
        }

        if (conflicts.isNotEmpty()) {
            item {
                AlertBanner(
                    title = "রাসায়নিক সংঘর্ষ সতর্কতা!",
                    message = conflicts.joinToString("\n"),
                    severity = "EMERGENCY"
                )
            }
        }

        item {
            Text(
                text = "প্রয়োজনীয় ওষুধ/সার নির্বাচন করুন (একাধিক বেছে নিয়ে নিরাপদ কি না যাচাই করুন):",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChemicalItem.entries.forEach { chem ->
                    val isSelected = chem in selectedChemicals
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedChemicals = if (isSelected) selectedChemicals - chem else selectedChemicals + chem
                        },
                        label = { Text(chem.nameBn) }
                    )
                }
            }
        }

        items(selectedChemicals.toList(), key = { it.id }) { chem ->
            val (minG, maxG) = PondCalculator.calculateChemicalDosage(chem, area, depth)
            val doseStr = if ((maxG - minG) < 2.0) {
                BanglaUtils.formatWeightGrams(minG)
            } else {
                "${BanglaUtils.formatWeightGrams(minG)} – ${BanglaUtils.formatWeightGrams(maxG)}"
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = chem.nameBn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = doseStr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(chem.usageNoteBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    chem.warningBn?.let { w ->
                        Spacer(Modifier.height(8.dp))
                        AlertBanner(message = w, severity = "EMERGENCY")
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrowthAndHarvestTab(
    pond: PondProfile,
    activeSystem: com.example.domain.FarmingSystem,
    weather: WeatherCacheEntity?,
    growthLogs: List<GrowthLogEntity>,
    expenseLogs: List<ExpenseLogEntity>,
    marketPricePerKg: Double,
    onAddGrowth: (speciesBn: String, avgGrams: Double, sampleCount: Int) -> Unit,
    onDeleteGrowth: (GrowthLogEntity) -> Unit,
    onUpdateMarketPrice: (Double) -> Unit
) {
    val area = pond.areaDecimal
    val isCarpSystem = activeSystem == com.example.domain.FarmingSystem.INTEGRATED_ZERO_WASTE ||
        activeSystem == com.example.domain.FarmingSystem.COMMERCIAL_CARP_POLY
    val speciesList = remember(activeSystem) {
        activeSystem.speciesRatios.map { it.second }.ifEmpty { listOf("রুই") }
    }
    var species by remember(activeSystem) { mutableStateOf(speciesList.first()) }
    var weightText by remember { mutableStateOf("") }
    var sampleText by remember { mutableStateOf("5") }
    var priceText by remember(marketPricePerKg) { mutableStateOf(marketPricePerKg.toInt().toString()) }

    val avgDensity = (activeSystem.stockingDensityMinPerDec + activeSystem.stockingDensityMaxPerDec) / 2.0
    val totalFishEst = (avgDensity * area * 0.85).toInt().coerceAtLeast(1)
    val defaultWt = when (activeSystem) {
        com.example.domain.FarmingSystem.SHRIMP_PRAWN_MIXED -> 30.0
        com.example.domain.FarmingSystem.HIGH_VALUE_CATFISH -> 80.0
        else -> 250.0
    }
    val avgWeightG = growthLogs.firstOrNull()?.avgWeightGrams
        ?: pond.currentAvgWeightG.takeIf { it > 0.0 }
        ?: defaultWt
    val totalBiomassKg = (totalFishEst * avgWeightG) / 1000.0
    val grassCarpBiomassKg = if (isCarpSystem) ((4 * area * 0.85) * avgWeightG) / 1000.0 else 0.0
    val grassTargetMinKg = grassCarpBiomassKg * 0.20
    val grassTargetMaxKg = grassCarpBiomassKg * 0.30
    val suppRateMin = if (isCarpSystem) 0.02 else 0.025
    val suppRateMax = if (isCarpSystem) 0.03 else 0.04
    val suppFeedMinKg = totalBiomassKg * suppRateMin
    val suppFeedMaxKg = totalBiomassKg * suppRateMax

    val harvestThresholdG = when (activeSystem) {
        com.example.domain.FarmingSystem.SHRIMP_PRAWN_MIXED -> 35.0
        com.example.domain.FarmingSystem.HIGH_VALUE_CATFISH -> 90.0
        com.example.domain.FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA -> 450.0
        else -> 500.0
    }
    val harvestLabelBn = when (activeSystem) {
        com.example.domain.FarmingSystem.SHRIMP_PRAWN_MIXED -> "৩৫–৫৫ গ্রাম"
        com.example.domain.FarmingSystem.HIGH_VALUE_CATFISH -> "৯০–১৫০ গ্রাম"
        com.example.domain.FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA -> "৪৫০ গ্রাম – ১ কেজি"
        else -> "৫০০ গ্রাম – ১ কেজি"
    }

    val risk = OpenMeteoClient.assessRisk(weather)
    val totalExpenses = expenseLogs.filter { it.type == "EXPENSE" }.sumOf { it.amountBdt }
    val priceVal = priceText.toDoubleOrNull() ?: marketPricePerKg
    val grossRevenue = totalBiomassKg * priceVal
    val netProfit = grossRevenue - totalExpenses

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "নমুনা ওজন, খাবার ও আংশিক আহরণ",
                subtitle = "${activeSystem.shortTitleBn} • প্রতি ১৫–৩০ দিনে ৫–১০টির গড় ওজন লিখুন",
                icon = Icons.Rounded.MonitorWeight
            )
        }

        if (risk.feedReductionPercent > 0) {
            item {
                AlertBanner(
                    title = "আবহাওয়া অনুযায়ী খাবার সতর্কতা!",
                    message = if (risk.feedReductionPercent >= 100) {
                        "অক্সিজেন ঝুঁকির কারণে আজ খাবার সম্পূর্ণ বন্ধ রাখুন।"
                    } else {
                        "মেঘলা/অতিরিক্ত গরম বা ঠান্ডার (<১৮° সেঃ) কারণে খাবার ৫০% কমিয়ে দিন।"
                    },
                    severity = if (risk.feedReductionPercent >= 100) "EMERGENCY" else "WARNING"
                )
            }
        }

        // Daily Feed Optimizer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "আনুমানিক মোট বায়োমাস: ${BanglaUtils.formatDecimal(totalBiomassKg, 1)} কেজি",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (isCarpSystem) {
                        Text(
                            text = "গ্রাস কার্পের ফ্রি ঘাস/কলাপাতা (২০–৩০%): ${BanglaUtils.formatDecimal(grassTargetMinKg, 1)} – ${BanglaUtils.formatDecimal(grassTargetMaxKg, 1)} কেজি/দিন",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = "ঐচ্ছিক সম্পূরক খাবার (২–৩%): ${BanglaUtils.formatDecimal(suppFeedMinKg, 1)} – ${BanglaUtils.formatDecimal(suppFeedMaxKg, 1)} কেজি/দিন",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = "দৈনিক ফিড চাহিদা (${activeSystem.proteinPercentBn}): ${BanglaUtils.formatDecimal(suppFeedMinKg, 1)} – ${BanglaUtils.formatDecimal(suppFeedMaxKg, 1)} কেজি/দিন",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        // Partial Harvest & Profit Estimator
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("আংশিক আহরণ ও লাভের হিসাব", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (avgWeightG >= harvestThresholdG) {
                        AlertBanner(
                            message = "গড় ওজন ${BanglaUtils.formatWeightGrams(avgWeightG)} হয়েছে! এখন বিক্রিযোগ্য মাছ/চিংড়ি আংশিক আহরণ করে বাজারজাত করতে পারেন।",
                            severity = "SAFE"
                        )
                    } else {
                        Text(
                            text = "${activeSystem.shortTitleBn}: সাধারণত $harvestLabelBn হলে (${BanglaUtils.toBn(activeSystem.harvestMonthsMin)}–${BanglaUtils.toBn(activeSystem.harvestMonthsMax)} মাসে) আহরণ শুরু করুন।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = {
                            priceText = it
                            it.toDoubleOrNull()?.let(onUpdateMarketPrice)
                        },
                        label = { Text("স্থানীয় বাজার দর (টাকা/কেজি)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("সম্ভাব্য বিক্রি:", style = MaterialTheme.typography.bodyMedium)
                        Text(BanglaUtils.formatCurrency(grossRevenue), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("মোট খরচ:", style = MaterialTheme.typography.bodyMedium)
                        Text(BanglaUtils.formatCurrency(totalExpenses), color = EmergencyRed)
                    }
                    HorizontalDivider()
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("আনুমানিক নিট লাভ:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            BanglaUtils.formatCurrency(netProfit),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (netProfit >= 0) SafeGreen else EmergencyRed
                        )
                    }
                }
            }
        }

        // Add sample weighing log
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("নতুন নমুনা ওজন যোগ করুন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        speciesList.forEach { s ->
                            FilterChip(selected = species == s, onClick = { species = s }, label = { Text(s) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("গড় ওজন (গ্রাম)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                        OutlinedTextField(
                            value = sampleText,
                            onValueChange = { sampleText = it },
                            label = { Text("মাছের সংখ্যা") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            val w = weightText.toDoubleOrNull()
                            val n = sampleText.toIntOrNull() ?: 5
                            if (w != null && w > 0) {
                                onAddGrowth(species, w, n)
                                weightText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ওজন সংরক্ষণ করুন")
                    }
                }
            }
        }

        items(growthLogs, key = { it.id }) { g ->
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
                        Text("${g.speciesBn} — ${BanglaUtils.formatWeightGrams(g.avgWeightGrams)}", fontWeight = FontWeight.Bold)
                        Text(
                            "${BanglaUtils.toBn(g.sampleCount)}টি নমুনা • ${BanglaUtils.formatDateBn(g.timestampMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onDeleteGrowth(g) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "মুছুন")
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun FinanceAndAnalyticsTab(
    activeSystem: com.example.domain.FarmingSystem,
    checkInLogs: List<CheckInLogEntity>,
    growthLogs: List<GrowthLogEntity>,
    expenseLogs: List<ExpenseLogEntity>,
    mortalityLogs: List<MortalityLogEntity>,
    onAddExpense: (type: String, categoryBn: String, amountBdt: Double, noteBn: String) -> Unit,
    onDeleteExpense: (ExpenseLogEntity) -> Unit,
    onAddMortality: (speciesBn: String, count: Int, symptomsBn: String) -> Unit,
    onDeleteMortality: (MortalityLogEntity) -> Unit,
    onJumpAiDoctor: () -> Unit
) {
    val isCarpSystem = activeSystem == com.example.domain.FarmingSystem.INTEGRATED_ZERO_WASTE ||
        activeSystem == com.example.domain.FarmingSystem.COMMERCIAL_CARP_POLY
    val defaultDeadSpecies = activeSystem.speciesRatios.firstOrNull()?.second ?: "রুই"
    var entryType by remember { mutableStateOf("EXPENSE") }
    var categoryText by remember { mutableStateOf("পোনা") }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }

    var deadSpecies by remember(activeSystem) { mutableStateOf(defaultDeadSpecies) }
    var deadCount by remember { mutableStateOf("") }
    var deadSymptom by remember { mutableStateOf("") }

    val totalExp = expenseLogs.filter { it.type == "EXPENSE" }.sumOf { it.amountBdt }
    val totalSave = expenseLogs.filter { it.type == "SAVING" }.sumOf { it.amountBdt }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "খরচ ও জিরো-ওয়েস্ট সাশ্রয় খাতা",
                icon = Icons.Rounded.Savings
            )
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("মোট নগদ খরচ", style = MaterialTheme.typography.labelMedium, color = EmergencyRed)
                        Text(BanglaUtils.formatCurrency(totalExp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = EmergencyRed)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("জিরো-ওয়েস্ট সাশ্রয়", style = MaterialTheme.typography.labelMedium, color = SafeGreen)
                        Text(BanglaUtils.formatCurrency(totalSave), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SafeGreen)
                    }
                }
            }
        }

        // Charts
        item { SecchiDepthChart(logs = checkInLogs) }
        item { GrowthTrendChart(logs = growthLogs) }

        // Add Expense/Saving
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("নতুন আয়-ব্যয় / সাশ্রয় লিখুন", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = entryType == "EXPENSE",
                            onClick = { entryType = "EXPENSE"; categoryText = "পোনা" },
                            label = { Text("নগদ খরচ") }
                        )
                        FilterChip(
                            selected = entryType == "SAVING",
                            onClick = {
                                entryType = "SAVING"
                                categoryText = if (isCarpSystem) "ফ্রি ঘাস/মল সাশ্রয়" else "ফিড অপচয় রোধ সাশ্রয়"
                            },
                            label = { Text("সাশ্রয়") }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = categoryText,
                            onValueChange = { categoryText = it },
                            label = { Text("খাত") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = it },
                            label = { Text("টাকা (৳)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("বিবরণ (ঐচ্ছিক)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull()
                            if (amt != null && amt > 0) {
                                onAddExpense(entryType, categoryText.ifBlank { "অন্যান্য" }, amt, noteText.trim())
                                amountText = ""
                                noteText = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("add_expense_button")
                    ) {
                        Text("হিসাব সংরক্ষণ করুন")
                    }
                }
            }
        }

        items(expenseLogs, key = { it.id }) { e ->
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
                        Text(e.categoryBn, fontWeight = FontWeight.Bold)
                        Text(
                            "${if (e.type == "EXPENSE") "খরচ" else "সাশ্রয়"} • ${BanglaUtils.formatDateBn(e.timestampMillis)}${if (e.noteBn.isNotBlank()) " • ${e.noteBn}" else ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = BanglaUtils.formatCurrency(e.amountBdt),
                        fontWeight = FontWeight.Bold,
                        color = if (e.type == "EXPENSE") EmergencyRed else SafeGreen
                    )
                    IconButton(onClick = { onDeleteExpense(e) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Mortality Log with 1-tap jump to AI Doctor
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("মৃত মাছের লগ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = EmergencyRed)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = deadSpecies,
                            onValueChange = { deadSpecies = it },
                            label = { Text("মাছের ধরন") },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f)
                        )
                        OutlinedTextField(
                            value = deadCount,
                            onValueChange = { deadCount = it },
                            label = { Text("সংখ্যা") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = deadSymptom,
                        onValueChange = { deadSymptom = it },
                        label = { Text("লক্ষণ (যেমন: গায়ে লাল দাগ)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val c = deadCount.toIntOrNull()
                                if (c != null && c > 0) {
                                    onAddMortality(deadSpecies.ifBlank { "অজানা" }, c, deadSymptom.trim())
                                    deadCount = ""
                                    deadSymptom = ""
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("লগ করুন")
                        }
                        FilledTonalButton(onClick = onJumpAiDoctor, modifier = Modifier.weight(1f)) {
                            Text("AI ডক্টরে দেখান")
                        }
                    }
                }
            }
        }

        items(mortalityLogs, key = { it.id }) { m ->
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
                        Text("${m.speciesBn}: ${BanglaUtils.toBn(m.count)}টি মৃত", color = EmergencyRed, fontWeight = FontWeight.Bold)
                        Text(
                            "${BanglaUtils.formatDateBn(m.timestampMillis)} ${m.symptomsBn}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    IconButton(onClick = { onDeleteMortality(m) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
