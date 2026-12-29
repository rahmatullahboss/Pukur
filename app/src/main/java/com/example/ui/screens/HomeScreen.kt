package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.automirrored.rounded.EventNote
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.BanglaUtils
import com.example.core.BangladeshDistricts
import com.example.data.local.CheckInLogEntity
import com.example.data.local.DuckVaccineEntity
import com.example.data.local.PondProfile
import com.example.data.local.RoadmapStepEntity
import com.example.data.local.WeatherCacheEntity
import com.example.data.remote.OpenMeteoClient
import com.example.domain.ActiveTakeoverAnalyzer
import com.example.domain.FarmingSystem
import com.example.ui.components.AlertBanner
import com.example.ui.components.AsyncDrawableBanner
import com.example.ui.components.RiskBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.SafeGreen

@Composable
fun HomeScreen(
    pond: PondProfile?,
    allPonds: List<PondProfile>,
    weather: WeatherCacheEntity?,
    weatherLoading: Boolean,
    weatherError: String?,
    roadmapSteps: List<RoadmapStepEntity>,
    duckVaccines: List<DuckVaccineEntity>,
    checkInLogs: List<CheckInLogEntity>,
    stockingReadyBadge: Boolean,
    onSwitchPond: (Long) -> Unit,
    onAddPond: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenCheckIn: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenAiDoctor: () -> Unit,
    onOpenTools: () -> Unit,
    onOpenSos: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val risk = OpenMeteoClient.assessRisk(weather)
    val forecast = OpenMeteoClient.parseForecast(weather)
    val districtName = pond?.let { BangladeshDistricts.findById(it.districtId).nameBn } ?: "জেলা নির্বাচিত নয়"
    val completedSteps = roadmapSteps.count { it.isCompleted }
    val nextStep = roadmapSteps.firstOrNull { !it.isCompleted }
    val dueVaccines = duckVaccines.filter { !it.isDone }
    val lastCheckIn = checkInLogs.firstOrNull()
    val activeSystem = FarmingSystem.fromCode(pond?.farmingSystem ?: FarmingSystem.INTEGRATED_ZERO_WASTE.code)
    var switcherOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Multi-Pond Switcher + "+ নতুন পুকুর" bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .clickable(enabled = allPonds.isNotEmpty()) { switcherOpen = true }
                            .testTag("home_pond_switcher")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = pond?.name ?: "কোনো পুকুর নেই",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = activeSystem.shortTitleBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (allPonds.isNotEmpty()) {
                                Icon(Icons.Rounded.ArrowDropDown, contentDescription = "পুকুর বদলান")
                            }
                        }
                    }
                    DropdownMenu(
                        expanded = switcherOpen,
                        onDismissRequest = { switcherOpen = false }
                    ) {
                        allPonds.forEach { p ->
                            val sys = FarmingSystem.fromCode(p.farmingSystem)
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = p.name + if (p.id == pond?.id) " (সক্রিয়)" else "",
                                            fontWeight = if (p.id == pond?.id) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Text(
                                            text = "${sys.shortTitleBn} • ${BanglaUtils.formatDecimal(p.areaDecimal, 1)} শতাংশ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                },
                                onClick = {
                                    switcherOpen = false
                                    onSwitchPond(p.id)
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onAddPond,
                    modifier = Modifier.testTag("home_add_pond_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("নতুন পুকুর")
                }
            }
        }

        // Hero Pond Card
        item {
            val photoUriStr = pond?.photoUri
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenSettings)
                    .testTag("home_pond_hero_card")
            ) {
                if (!photoUriStr.isNullOrBlank()) {
                    coil.compose.AsyncImage(
                        model = android.net.Uri.parse(photoUriStr),
                        contentDescription = pond.name,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF0B5B42))
                    )
                } else {
                    AsyncDrawableBanner(
                        resId = R.drawable.img_pond_hero,
                        contentDescription = "সমন্বিত মাছ ও হাঁসের পুকুর",
                        aspectRatio = 16f / 9.2f
                    )
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xCC062B1D))
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = pond?.name ?: "আপনার প্রথম পুকুর যুক্ত করুন",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (pond != null) {
                            "${BanglaUtils.formatDecimal(pond.areaDecimal, 1)} শতাংশ • গড় গভীরতা ${BanglaUtils.formatDecimal(pond.avgDepthFeet, 1)} ফুট • $districtName"
                        } else {
                            "ট্যাপ করে পুকুরের আয়তন, গভীরতা ও জেলা লিখুন"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFE6F9EE)
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            color = Color(0x44FFFFFF),
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = activeSystem.shortTitleBn,
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (pond?.isActiveFarmTakeover == true) {
                            Surface(
                                color = Color(0xDD0284C7),
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Text(
                                    text = "চলমান খামার",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (stockingReadyBadge) {
                            Surface(
                                color = Color(0xDD15803D),
                                shape = RoundedCornerShape(50.dp)
                            ) {
                                Text(
                                    text = "★ প্রস্তুত খামারি",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // System-specific critical rule banner
        if (pond != null) {
            item {
                AlertBanner(
                    title = activeSystem.keyRuleBannerTitleBn,
                    message = activeSystem.keyRuleBannerBodyBn,
                    severity = if (activeSystem.needsPerimeterNetting || activeSystem.needsHighDensityAmmonia || activeSystem.needsSalinityMolting) "WARNING" else "INFO"
                )
            }
        }

        // Active Farm Takeover Insights Card (Path B)
        if (pond != null && pond.isActiveFarmTakeover) {
            val snap = ActiveTakeoverAnalyzer.analyze(pond, risk)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "চলমান খামার: আজকের ব্যবস্থাপনা",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(
                            text = "মাছ: ${pond.currentSpeciesBn.ifBlank { activeSystem.defaultSpeciesBn }} • বয়স: ${BanglaUtils.toBn(pond.fishAgeMonths)} মাস • গড় ওজন: ${BanglaUtils.formatDecimal(pond.currentAvgWeightG, 0)} গ্রাম",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("আজকের খাবার সমন্বয়:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Text(snap.feedAdjustmentBn, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = snap.fcrHealthLabelBn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (snap.fcrSeverity == "WARNING") EmergencyRed else SafeGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Text("সূচি: ${snap.upcomingScheduleBn}", style = MaterialTheme.typography.bodySmall)
                        Text("সম্ভাব্য আহরণ: ${snap.projectedHarvestBn}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }

        // Pond Reality & Constraint Adaptive Banners
        if (pond != null && pond.avgDepthFeet < 3.5) {
            item {
                AlertBanner(
                    title = "অগভীর পুকুর সতর্কতা (< ৩.৫ ফুট)",
                    message = "পোনা মজুদ স্বয়ংক্রিয়ভাবে ২০% কমানো হয়েছে ও মোড ৩ লক রাখা হয়েছে। গরমে ছায়ার জন্য এক কোণে বাঁশের ফ্রেমে ১০–১৫% কচুরিপানা রাখুন ও ৬ মাসের ছোট সাইকেল বেছে নিন।",
                    severity = "WARNING"
                )
            }
        }
        if (pond != null && !pond.hasRoadAccess) {
            item {
                AlertBanner(
                    title = "সীমিত পরিবহন ও নৌকাবিহীন মোড চালু",
                    message = "চুন/সার/ফিড ১০–২৫ কেজির ছোট লটে কেনার হিসাব দেখানো হচ্ছে এবং পাড় থেকেই বাঁশ দিয়ে হররা ও খাবার দেওয়ার নির্দেশনা চালু আছে।",
                    severity = "INFO"
                )
            }
        }
        if (pond != null && pond.sunlightHours < 6) {
            item {
                AlertBanner(
                    title = "কম রোদ (${BanglaUtils.toBn(pond.sunlightHours)} ঘণ্টা/দিন)",
                    message = "প্রতিদিন ৬ ঘণ্টার কম রোদ পড়লে প্রাকৃতিক খাবার কম তৈরি হয় — সার দেওয়ার আগে পাড়ের ছায়াযুক্ত ডাল ছেঁটে দিন।",
                    severity = "WARNING"
                )
            }
        }

        // Seasonal Winter Stocking Warning (Dec-Jan)
        if (BanglaUtils.isPeakWinterStockingRisk()) {
            item {
                AlertBanner(
                    title = "শীতকালীন পোনা মজুদ সতর্কতা (ডিসেম্বর–জানুয়ারি)",
                    message = "এখন তীব্র শীতের মৌসুম। এই সময়ে পুকুর প্রস্তুতি ও চুন-লবণ শেষ করুন, তবে ক্ষত রোগের ঝুঁকি এড়াতে নতুন পোনা ফেব্রুয়ারির মাঝামাঝি বা মার্চে ছাড়ুন।",
                    severity = "WARNING"
                )
            }
        }

        // Emergency Check-In Result Banner if latest check-in was emergency
        if (lastCheckIn?.riskLevel == "EMERGENCY") {
            item {
                AlertBanner(
                    title = "সর্বশেষ ভোরের চেক-ইনে জরুরি সংকেত!",
                    message = "${lastCheckIn.summaryBn} (${BanglaUtils.formatShortDateBn(lastCheckIn.timestampMillis)})",
                    severity = "EMERGENCY",
                    modifier = Modifier.clickable(onClick = onOpenSos)
                )
            }
        }

        // Quick 30-sec Dawn Check-In CTA
        item {
            Button(
                onClick = onOpenCheckIn,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("home_checkin_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.WbSunny, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "৩০-সেকেন্ড ভোরের চেক-ইন শুরু করুন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Live Open-Meteo Weather & Dawn Oxygen Risk Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "আবহাওয়া ও ভোরের অক্সিজেন ঝুঁকি",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$districtName • ${if (weather != null) "আপডেট: ${BanglaUtils.formatTimeBn(weather.fetchedAtMillis)}" else "অফলাইন"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (weatherLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            IconButton(
                                onClick = onRefreshWeather,
                                modifier = Modifier.testTag("weather_refresh_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "আবহাওয়া রিফ্রেশ করুন")
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    if (weather != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${BanglaUtils.formatDecimal(weather.currentTempC, 1)}° সেঃ",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            RiskBadge(
                                labelBn = when {
                                    risk.oxygenCrashRisk -> "জরুরি ঝুঁকি"
                                    risk.heavyRainRisk || risk.winterColdRisk -> "মাঝারি সতর্কতা"
                                    else -> "নিরাপদ"
                                }
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            WeatherStatPill("আর্দ্রতা", "${BanglaUtils.toBn(weather.currentHumidity)}%", Icons.Rounded.WaterDrop)
                            WeatherStatPill("মেঘলা", "${BanglaUtils.toBn(weather.currentCloudCover)}%", Icons.Rounded.Cloud)
                            WeatherStatPill("২৪ ঘণ্টায় বৃষ্টি", "${BanglaUtils.formatDecimal(weather.precipitation24hMm, 0)} মিমি", Icons.Rounded.WaterDrop)
                        }
                        Spacer(Modifier.height(10.dp))
                        AlertBanner(
                            message = if (risk.alertsBn.isNotEmpty()) risk.alertsBn.joinToString("\n") else risk.summaryBn,
                            severity = when {
                                risk.oxygenCrashRisk -> "EMERGENCY"
                                risk.heavyRainRisk || risk.winterColdRisk -> "WARNING"
                                else -> "SAFE"
                            }
                        )

                        if (forecast.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                forecast.forEachIndexed { idx, day ->
                                    Surface(
                                        modifier = Modifier.weight(1f),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = when (idx) {
                                                    0 -> "আজ"
                                                    1 -> "আগামীকাল"
                                                    else -> "পরশু"
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${BanglaUtils.formatDecimal(day.minTempC, 0)}°–${BanglaUtils.formatDecimal(day.maxTempC, 0)}°",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                text = "বৃষ্টি ${BanglaUtils.formatDecimal(day.rainMm, 0)} মিমি",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = weatherError ?: "আবহাওয়া ও ভোরের অক্সিজেন ঝুঁকি দেখতে রিফ্রেশ বোতামে ট্যাপ করুন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick Action Grid
        item {
            SectionHeader(title = "দ্রুত শর্টকাট", icon = Icons.AutoMirrored.Rounded.EventNote)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionCard(
                    label = "AI ছবি ডক্টর",
                    icon = Icons.Rounded.CameraAlt,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenAiDoctor,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    label = "পুকুরের হিসাব",
                    icon = Icons.Rounded.Calculate,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary,
                    onClick = onOpenTools,
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    label = "জরুরি SOS",
                    icon = Icons.Rounded.Emergency,
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.error,
                    onClick = onOpenSos,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Today's Reminders & Roadmap Progress
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenGuide),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "আজকের করণীয় ও অগ্রগতি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = "${BanglaUtils.toBn(completedSteps)}/${BanglaUtils.toBn(roadmapSteps.size)} ধাপ",
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (nextStep != null) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "পরবর্তী ধাপ ${BanglaUtils.toBn(nextStep.stepNumber)}: ${nextStep.titleBn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = nextStep.subtitleBn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "অভিনন্দন! সব প্রস্তুতির ধাপ সম্পন্ন হয়েছে — নিয়মিত হররা ও চুন-লবণ পরিচর্যা চালু রাখুন।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (activeSystem.hasDucks && pond?.duckEnabled == true && dueVaccines.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        val v = dueVaccines.first()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Vaccines,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "হাঁসের টিকা বাকি: ${v.titleBn} (${BanglaUtils.formatShortDateBn(v.dueDateMillis)})",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(76.dp)) }
    }
}

@Composable
private fun WeatherStatPill(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun QuickActionCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(92.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}
