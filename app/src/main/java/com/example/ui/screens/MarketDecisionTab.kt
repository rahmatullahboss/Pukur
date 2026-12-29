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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.local.MarketPriceGradeEntity
import com.example.domain.FarmingSystem
import com.example.domain.MarketDecisionEngine
import com.example.ui.components.AlertBanner
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SafeGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MarketDecisionTab(
    activeSystem: FarmingSystem,
    areaDecimal: Double,
    depthFeet: Double,
    grades: List<MarketPriceGradeEntity>,
    onSaveGrade: (MarketPriceGradeEntity) -> Unit
) {
    val fishGrades = grades.filter { it.speciesKey != "egg" }
    val preferredKey = remember(activeSystem) {
        when (activeSystem) {
            FarmingSystem.SHRIMP_PRAWN_MIXED -> "shrimp"
            FarmingSystem.HIGH_VALUE_CATFISH -> "shing"
            FarmingSystem.HIGH_DENSITY_PANGAS_TILAPIA -> "pangas"
            else -> "rui"
        }
    }
    var selectedSpeciesKey by remember(preferredKey, fishGrades.size) {
        mutableStateOf(
            fishGrades.firstOrNull { it.speciesKey == preferredKey }?.speciesKey
                ?: fishGrades.firstOrNull()?.speciesKey
                ?: "rui"
        )
    }
    val activeGrade = fishGrades.firstOrNull { it.speciesKey == selectedSpeciesKey }
        ?: MarketDecisionEngine.defaultMarketPrices().first()
    val (weightRange, defaultWeight) = remember(activeGrade.speciesKey) {
        when (activeGrade.speciesKey) {
            "shrimp" -> (15f..100f) to 35
            "shing" -> (35f..250f) to 85
            else -> (250f..1400f) to 650
        }
    }
    var currentWeightG by remember(activeGrade.speciesKey) { mutableIntStateOf(defaultWeight) }
    var editingGrade by remember { mutableStateOf<MarketPriceGradeEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val densityEst = when (activeGrade.speciesKey) {
        "shrimp" -> 45.0
        "shing" -> 180.0
        "pangas", "tilapia" -> 110.0
        else -> 10.0
    }
    val estFishCount = (areaDecimal * densityEst).toInt().coerceAtLeast(10)
    val analysis = MarketDecisionEngine.analyzeSellVsHold(currentWeightG.toDouble(), estFishCount, activeGrade, depthFeet)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "বাজার দর ও বিক্রি সিদ্ধান্ত",
                subtitle = "এখন বিক্রি করব, নাকি আরও ২ মাস রাখব?",
                icon = Icons.Rounded.Storefront
            )
        }

        // Sell Now vs Hold 2 Months Simulator
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("মাছ নির্বাচন করুন:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        fishGrades.forEach { g ->
                            FilterChip(
                                selected = selectedSpeciesKey == g.speciesKey,
                                onClick = { selectedSpeciesKey = g.speciesKey },
                                label = { Text(g.speciesBn) }
                            )
                        }
                    }
                    Text(
                        text = "বর্তমান গড় ওজন: ${BanglaUtils.formatWeightGrams(currentWeightG.toDouble())}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = currentWeightG.toFloat().coerceIn(weightRange.start, weightRange.endInclusive),
                        onValueChange = { currentWeightG = it.toInt() },
                        valueRange = weightRange
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("এখন বিক্রি (${BanglaUtils.formatCurrency(analysis.currentPricePerKg)}/কেজি):", style = MaterialTheme.typography.bodyMedium)
                        Text(BanglaUtils.formatCurrency(analysis.sellNowRevenueBdt), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("২ মাস পর আনুমানিক ওজন:", style = MaterialTheme.typography.bodyMedium)
                        Text(BanglaUtils.formatWeightGrams(analysis.projectedWeightG), fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("অতিরিক্ত ফিড ও পরিচর্যা খরচ:", style = MaterialTheme.typography.bodyMedium)
                        Text(BanglaUtils.formatCurrency(analysis.holdExtraCostBdt), color = EmergencyRed)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("২ মাস পর নিট আয় (${BanglaUtils.formatCurrency(analysis.projectedPricePerKg)}/কেজি):", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            BanglaUtils.formatCurrency(analysis.holdNetValueBdt),
                            fontWeight = FontWeight.Bold,
                            color = if (analysis.recommendHold) SafeGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    HorizontalDivider()
                    AlertBanner(
                        title = if (analysis.recommendHold) "পরামর্শ: আরও ২ মাস রাখা লাভজনক" else "পরামর্শ: এখনই বিক্রি করুন",
                        message = analysis.adviceBn,
                        severity = if (analysis.recommendHold) "SAFE" else "WARNING"
                    )
                }
            }
        }

        // Editable Weight-Grade Price Board
        item {
            SectionHeader(
                title = "স্থানীয় বাজার দর বোর্ড (এডিটযোগ্য)",
                subtitle = "ওজন গ্রেড অনুযায়ী আপনার এলাকার পাইকারি দর বসান",
                trailing = {
                    FilledTonalButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("যোগ করুন")
                    }
                }
            )
        }

        items(grades, key = { it.speciesKey }) { g ->
            val (l1, l2, l3) = gradeTierLabels(g.speciesKey)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(g.speciesBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        if (g.speciesKey == "egg") {
                            Text(
                                "প্রতি পিস: ${BanglaUtils.formatCurrency(g.price600to1kg)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                "$l1: ৳${BanglaUtils.toBn(g.priceUnder600g.toInt())}  •  $l2: ৳${BanglaUtils.toBn(g.price600to1kg.toInt())}  •  $l3: ৳${BanglaUtils.toBn(g.priceOver1kg.toInt())}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { editingGrade = g }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "দর সম্পাদনা")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    editingGrade?.let { item ->
        EditGradeDialog(
            grade = item,
            onDismiss = { editingGrade = null },
            onSave = { updated ->
                onSaveGrade(updated)
                editingGrade = null
            }
        )
    }

    if (showAddDialog) {
        AddCustomGradeDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { created ->
                onSaveGrade(created)
                selectedSpeciesKey = created.speciesKey
                showAddDialog = false
            }
        )
    }
}

private fun gradeTierLabels(speciesKey: String): Triple<String, String, String> = when (speciesKey) {
    "shrimp" -> Triple("<৩০ গ্রাম", "৩০–৫৫ গ্রাম", "৫৫ গ্রাম+")
    "shing" -> Triple("<৭০ গ্রাম", "৭০–১২০ গ্রাম", "১২০ গ্রাম+")
    else -> Triple("<৬০০ গ্রাম", "৬০০–১ কেজি", "১ কেজি+")
}

@Composable
private fun EditGradeDialog(
    grade: MarketPriceGradeEntity,
    onDismiss: () -> Unit,
    onSave: (MarketPriceGradeEntity) -> Unit
) {
    val (l1, l2, l3) = gradeTierLabels(grade.speciesKey)
    var p1 by remember { mutableStateOf(grade.priceUnder600g.toInt().toString()) }
    var p2 by remember { mutableStateOf(grade.price600to1kg.toInt().toString()) }
    var p3 by remember { mutableStateOf(grade.priceOver1kg.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${grade.speciesBn}-এর দর পরিবর্তন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (grade.speciesKey == "egg") {
                    OutlinedTextField(
                        value = p2,
                        onValueChange = { p2 = it },
                        label = { Text("প্রতি পিস ডিমের দাম (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                } else {
                    OutlinedTextField(
                        value = p1,
                        onValueChange = { p1 = it },
                        label = { Text("$l1 (৳/কেজি)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = p2,
                        onValueChange = { p2 = it },
                        label = { Text("$l2 (৳/কেজি)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = p3,
                        onValueChange = { p3 = it },
                        label = { Text("$l3 (৳/কেজি)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        grade.copy(
                            priceUnder600g = p1.toDoubleOrNull() ?: grade.priceUnder600g,
                            price600to1kg = p2.toDoubleOrNull() ?: grade.price600to1kg,
                            priceOver1kg = p3.toDoubleOrNull() ?: grade.priceOver1kg
                        )
                    )
                }
            ) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

@Composable
private fun AddCustomGradeDialog(
    onDismiss: () -> Unit,
    onAdd: (MarketPriceGradeEntity) -> Unit
) {
    var nameBn by remember { mutableStateOf("") }
    var p1 by remember { mutableStateOf("200") }
    var p2 by remember { mutableStateOf("260") }
    var p3 by remember { mutableStateOf("320") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন মাছের বাজার দর যোগ করুন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nameBn,
                    onValueChange = { nameBn = it },
                    label = { Text("মাছের নাম (যেমন: বোয়াল / ট্যাংরা)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = p1,
                    onValueChange = { p1 = it },
                    label = { Text("<৬০০ গ্রাম (৳/কেজি)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = p2,
                    onValueChange = { p2 = it },
                    label = { Text("৬০০–১ কেজি (৳/কেজি)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = p3,
                    onValueChange = { p3 = it },
                    label = { Text("১ কেজি+ (৳/কেজি)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = nameBn.trim()
                    if (clean.isNotBlank()) {
                        val key = "custom_${System.currentTimeMillis()}"
                        onAdd(
                            MarketPriceGradeEntity(
                                speciesKey = key,
                                speciesBn = clean,
                                priceUnder600g = p1.toDoubleOrNull() ?: 200.0,
                                price600to1kg = p2.toDoubleOrNull() ?: 260.0,
                                priceOver1kg = p3.toDoubleOrNull() ?: 320.0,
                                updatedAtMillis = System.currentTimeMillis()
                            )
                        )
                    }
                }
            ) {
                Text("যোগ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}
