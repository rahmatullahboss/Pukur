package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.BanglaUtils
import com.example.data.local.ChecklistItemEntity
import com.example.data.local.DuckVaccineEntity
import com.example.data.local.PondProfile
import com.example.data.local.RoadmapStepEntity
import com.example.domain.FarmingSystem
import com.example.domain.GuideContent
import com.example.ui.components.AlertBanner
import com.example.ui.components.AsyncDrawableBanner
import com.example.ui.components.SectionHeader
import kotlinx.coroutines.delay

@Composable
fun GuideScreen(
    pond: PondProfile?,
    roadmapSteps: List<RoadmapStepEntity>,
    hatcheryChecklist: List<ChecklistItemEntity>,
    biosecurityChecklist: List<ChecklistItemEntity>,
    duckVaccines: List<DuckVaccineEntity>,
    academyProgress: List<com.example.data.local.AcademyProgressEntity>,
    quizAttempts: List<com.example.data.local.QuizAttemptEntity>,
    onToggleRoadmap: (RoadmapStepEntity) -> Unit,
    onToggleChecklist: (ChecklistItemEntity) -> Unit,
    onToggleVaccine: (DuckVaccineEntity) -> Unit,
    onToggleLesson: (lessonId: String, level: Int, completed: Boolean) -> Unit,
    onQuizCompleted: (score: Int, total: Int) -> Unit
) {
    val activeSystem = FarmingSystem.fromCode(pond?.farmingSystem ?: FarmingSystem.INTEGRATED_ZERO_WASTE.code)
    val showDuckTab = activeSystem.hasDucks && (pond?.duckEnabled ?: true)
    val tabs = remember(showDuckTab) {
        buildList {
            add("roadmap" to "ধাপে ধাপে রোডম্যাপ")
            add("academy" to "শিখুন ও কুইজ")
            add("hatchery" to "হ্যাচারি পোনা চেক")
            if (showDuckTab) add("duck" to "হাঁস ও টিকা")
            add("bank" to "পাড় ও নিরাপত্তা")
        }
    }
    var selectedTab by remember(showDuckTab) { mutableIntStateOf(0) }
    val safeIndex = selectedTab.coerceIn(0, tabs.lastIndex)
    val currentTabKey = tabs[safeIndex].first

    // Acclimatization timer state (20 minutes = 1200 seconds)
    var timerSecondsLeft by remember { mutableIntStateOf(20 * 60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && timerSecondsLeft > 0) {
            delay(1000L)
            timerSecondsLeft--
        }
        if (timerSecondsLeft == 0) timerRunning = false
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryScrollableTabRow(
            selectedTabIndex = safeIndex,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, (_, title) ->
                Tab(
                    selected = safeIndex == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (safeIndex == idx) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                )
            }
        }

        when (currentTabKey) {
            "roadmap" -> RoadmapTab(
                pond = pond,
                activeSystem = activeSystem,
                steps = roadmapSteps,
                timerSecondsLeft = timerSecondsLeft,
                timerRunning = timerRunning,
                onToggleTimer = { timerRunning = !timerRunning },
                onResetTimer = {
                    timerRunning = false
                    timerSecondsLeft = 20 * 60
                },
                onToggleStep = onToggleRoadmap
            )
            "academy" -> AcademyTab(
                progressList = academyProgress,
                quizAttempts = quizAttempts,
                onToggleLesson = onToggleLesson,
                onQuizCompleted = onQuizCompleted
            )
            "hatchery" -> ChecklistTab(
                title = "হ্যাচারি থেকে ভালো পোনা চেনার চেকলিস্ট",
                subtitle = "পোনা কেনার আগে এই ৬টি বিষয় অবশ্যই যাচাই করুন।",
                items = hatcheryChecklist,
                onToggle = onToggleChecklist,
                bannerMessage = if (showDuckTab) {
                    "হাঁসসহ চাষ করলে পোনা অবশ্যই কমপক্ষে ৪ ইঞ্চি লম্বা হতে হবে!"
                } else {
                    "${activeSystem.shortTitleBn}: এক সাইজের সুস্থ ও সচল পোনা বেছে নিন।"
                }
            )
            "duck" -> DuckVaccineTab(
                vaccines = duckVaccines,
                onToggle = onToggleVaccine
            )
            "bank" -> BankAndBiosecurityTab(
                biosecurityChecklist = biosecurityChecklist,
                onToggleBiosecurity = onToggleChecklist
            )
        }
    }
}

@Composable
private fun RoadmapTab(
    pond: PondProfile?,
    activeSystem: FarmingSystem,
    steps: List<RoadmapStepEntity>,
    timerSecondsLeft: Int,
    timerRunning: Boolean,
    onToggleTimer: () -> Unit,
    onResetTimer: () -> Unit,
    onToggleStep: (RoadmapStepEntity) -> Unit
) {
    var expandedStep by remember { mutableIntStateOf(1) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AsyncDrawableBanner(
                resId = R.drawable.img_guide_banner,
                contentDescription = "৪-স্তরের মাছ চাষ পদ্ধতি",
                aspectRatio = 16f / 8.5f
            )
        }

        if (pond?.isActiveFarmTakeover == true) {
            item {
                AlertBanner(
                    title = "চলমান খামার মোড চালু আছে",
                    message = "আপনার পুকুরে ইতিমধ্যে মাছ আছে, তাই পুকুর প্রস্তুতি ও পোনা ছাড়ার আগের ধাপগুলো ঐচ্ছিক। নিচে '${activeSystem.shortTitleBn}' পদ্ধতির জরুরি চেকলিস্ট দেখুন।",
                    severity = "INFO"
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${activeSystem.shortTitleBn}: বিশেষ চেকলিস্ট",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    activeSystem.systemChecklistBn.forEach { (title, detail) ->
                        Column {
                            Text("• $title", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text("  $detail", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        if (BanglaUtils.isPeakWinterStockingRisk()) {
            item {
                AlertBanner(
                    title = "শীতকালীন নিরাপত্তা সতর্কতা",
                    message = "ডিসেম্বর–জানুয়ারি মাসে পুকুর প্রস্তুতি ও চুন-লবণ শেষ করুন, তবে নতুন পোনা ফেব্রুয়ারির মাঝামাঝি বা মার্চে ছাড়ুন।",
                    severity = "WARNING"
                )
            }
        }

        items(steps, key = { it.stepNumber }) { step ->
            val isExpanded = expandedStep == step.stepNumber
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expandedStep = if (isExpanded) -1 else step.stepNumber },
                colors = CardDefaults.cardColors(
                    containerColor = if (step.isCompleted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface
                )
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (step.isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (step.isCompleted) "সম্পন্ন" else "অসম্পন্ন",
                            tint = if (step.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
                                .clickable { onToggleStep(step) }
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ধাপ ${BanglaUtils.toBn(step.stepNumber)}: ${step.titleBn}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = step.subtitleBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Text(
                                text = step.detailsBn,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(Modifier.height(10.dp))
                            AlertBanner(message = step.safetyTipBn, severity = "WARNING")

                            // Step 5: Built-in 20-minute Bag-Floating Acclimatization Timer
                            if (step.stepNumber == 5) {
                                Spacer(Modifier.height(12.dp))
                                val mins = timerSecondsLeft / 60
                                val secs = timerSecondsLeft % 60
                                val timeText = "${BanglaUtils.toBn(mins.toString().padStart(2, '0'))}:${BanglaUtils.toBn(secs.toString().padStart(2, '0'))}"
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "পোনা ব্যাগ ভাসানোর টাইমার (১৫–২০ মিনিট)",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = timeText,
                                            style = MaterialTheme.typography.displaySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        if (timerSecondsLeft == 0) {
                                            Text(
                                                text = "সময় শেষ! এখন ধীরে ধীরে পুকুরের পানি ব্যাগে মিশিয়ে পোনা ছাড়ুন।",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Button(
                                                onClick = onToggleTimer,
                                                modifier = Modifier.testTag("acclimatization_timer_toggle")
                                            ) {
                                                Icon(
                                                    if (timerRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(if (timerRunning) "থামান" else "শুরু করুন")
                                            }
                                            FilledTonalButton(onClick = onResetTimer) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("রিসেট")
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { onToggleStep(step) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("roadmap_step_${step.stepNumber}_toggle")
                            ) {
                                Text(if (step.isCompleted) "অসম্পন্ন হিসেবে চিহ্নিত করুন" else "এই ধাপ সম্পন্ন হয়েছে")
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun ChecklistTab(
    title: String,
    subtitle: String,
    items: List<ChecklistItemEntity>,
    onToggle: (ChecklistItemEntity) -> Unit,
    bannerMessage: String
) {
    val checkedCount = items.count { it.isChecked }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionHeader(
                title = title,
                subtitle = "$subtitle (${BanglaUtils.toBn(checkedCount)}/${BanglaUtils.toBn(items.size)} সম্পন্ন)"
            )
            Spacer(Modifier.height(8.dp))
            AlertBanner(message = bannerMessage, severity = "WARNING")
        }
        items(items, key = { it.id }) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(item) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.isChecked,
                        onCheckedChange = { onToggle(item) }
                    )
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text(
                            text = item.titleBn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = item.subtitleBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DuckVaccineTab(
    vaccines: List<DuckVaccineEntity>,
    onToggle: (DuckVaccineEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "হাঁসের ভ্যাকসিন ট্র্যাকার",
                subtitle = "ডাক প্লেগ ও ডাক কলেরা টিকার সময়সূচি (WorkManager রিমাইন্ডার)",
                icon = Icons.Rounded.Vaccines
            )
        }
        item {
            AlertBanner(
                title = "হাঁসের ঘর পরিষ্কার রাখার নিয়ম",
                message = "প্রতি শতাংশে সর্বোচ্চ ২–৩টি হাঁস রাখুন। ঘরের বাঁশের মাচা প্রতিদিন পরিষ্কার করুন যাতে অতিরিক্ত মল জমে পানিতে অ্যামোনিয়া না বাড়ে।",
                severity = "INFO"
            )
        }
        items(vaccines, key = { it.id }) { vac ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(vac) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = vac.isDone,
                        onCheckedChange = { onToggle(vac) }
                    )
                    Spacer(Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vac.titleBn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = vac.timingNoteBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "সম্ভাব্য তারিখ: ${BanglaUtils.formatDateBn(vac.dueDateMillis)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BankAndBiosecurityTab(
    biosecurityChecklist: List<ChecklistItemEntity>,
    onToggleBiosecurity: (ChecklistItemEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "পাড়ের জিরো-ওয়েস্ট সবজি ও ঘাস প্ল্যানার",
                subtitle = "পুকুরের পচা কাদা সার হিসেবে ব্যবহার করে খরচ শূন্যে নামান",
                icon = Icons.Rounded.Agriculture
            )
        }
        items(GuideContent.bankCropGuides) { crop ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(crop.titleBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = crop.seasonBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(crop.benefitBn, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Text(crop.tipsBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Spacer(Modifier.height(6.dp))
            SectionHeader(
                title = "বক, সাপ ও চোর প্রতিরোধ (বায়োসিকিউরিটি)",
                subtitle = "কম খরচে পুকুরের সার্বিক নিরাপত্তা নিশ্চিত করুন",
                icon = Icons.Rounded.Shield
            )
        }
        items(biosecurityChecklist, key = { it.id }) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleBiosecurity(item) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = item.isChecked, onCheckedChange = { onToggleBiosecurity(item) })
                    Spacer(Modifier.width(6.dp))
                    Column {
                        Text(item.titleBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(item.subtitleBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
