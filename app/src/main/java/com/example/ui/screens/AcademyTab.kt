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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.local.AcademyProgressEntity
import com.example.data.local.QuizAttemptEntity
import com.example.domain.AcademyContent
import com.example.ui.components.AlertBanner
import com.example.ui.components.SectionHeader
import com.example.ui.theme.SafeGreen

@Composable
fun AcademyTab(
    progressList: List<AcademyProgressEntity>,
    quizAttempts: List<QuizAttemptEntity>,
    onToggleLesson: (lessonId: String, level: Int, completed: Boolean) -> Unit,
    onQuizCompleted: (score: Int, total: Int) -> Unit
) {
    var modeQuiz by remember { mutableStateOf(false) }
    val completedMap = remember(progressList) { progressList.associate { it.lessonId to it.completed } }
    val totalLessons = AcademyContent.lessons.size
    val doneCount = AcademyContent.lessons.count { completedMap[it.id] == true }
    val hasBadge = quizAttempts.any { it.passed }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !modeQuiz,
                onClick = { modeQuiz = false },
                label = { Text("৪-লেভেল একাডেমি") },
                leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            FilterChip(
                selected = modeQuiz,
                onClick = { modeQuiz = true },
                label = { Text("প্রস্তুতি কুইজ") },
                leadingIcon = { Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
        }

        if (!modeQuiz) {
            LessonsListView(
                completedMap = completedMap,
                doneCount = doneCount,
                totalLessons = totalLessons,
                hasBadge = hasBadge,
                onToggleLesson = onToggleLesson,
                onStartQuiz = { modeQuiz = true }
            )
        } else {
            QuizView(
                attempts = quizAttempts,
                onQuizCompleted = onQuizCompleted
            )
        }
    }
}

@Composable
private fun LessonsListView(
    completedMap: Map<String, Boolean>,
    doneCount: Int,
    totalLessons: Int,
    hasBadge: Boolean,
    onToggleLesson: (String, Int, Boolean) -> Unit,
    onStartQuiz: () -> Unit
) {
    var expandedId by remember { mutableStateOf<String?>(AcademyContent.lessons.first().id) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("শেখার অগ্রগতি", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("${BanglaUtils.toBn(doneCount)}/${BanglaUtils.toBn(totalLessons)} পাঠ", fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { if (totalLessons > 0) doneCount.toFloat() / totalLessons else 0f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                    )
                    if (hasBadge) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = SafeGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("অর্জিত ব্যাজ: প্রস্তুত খামারি (Stocking Ready)", style = MaterialTheme.typography.labelLarge, color = SafeGreen)
                        }
                    } else {
                        Text("পোনা ছাড়ার আগে কুইজে ৮০%+ পেলে 'প্রস্তুত খামারি' ব্যাজ পাবেন!", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        AcademyContent.levels.forEach { (levelNum, levelTitle) ->
            val levelLessons = AcademyContent.lessons.filter { it.level == levelNum }
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeader(title = levelTitle, icon = Icons.Rounded.School)
            }
            items(levelLessons, key = { it.id }) { lesson ->
                val isDone = completedMap[lesson.id] == true
                val expanded = expandedId == lesson.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedId = if (expanded) null else lesson.id },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isDone) SafeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clickable { onToggleLesson(lesson.id, lesson.level, !isDone) }
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lesson.titleBn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(lesson.readTimeBn, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(lesson.summaryBn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                lesson.keyPointsBn.forEach { pt ->
                                    Text("• $pt", style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(Modifier.height(8.dp))
                                Button(
                                    onClick = { onToggleLesson(lesson.id, lesson.level, !isDone) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (isDone) "অপঠিত করুন" else "পড়া শেষ হয়েছে")
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Button(onClick = onStartQuiz, modifier = Modifier.fillMaxWidth()) {
                Text("এখন প্রস্তুতি পরীক্ষা (কুইজ) দিন")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun QuizView(
    attempts: List<QuizAttemptEntity>,
    onQuizCompleted: (score: Int, total: Int) -> Unit
) {
    val questions = AcademyContent.quizQuestions
    var qIndex by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (finished) {
            val pct = (score * 100) / questions.size
            val passed = pct >= 80
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (passed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = if (passed) SafeGreen else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = if (passed) "অভিনন্দন! প্রস্তুত খামারি" else "আরও একটু অনুশীলন করুন",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "স্কোর: ${BanglaUtils.toBn(score)}/${BanglaUtils.toBn(questions.size)} (${BanglaUtils.toBn(pct)}%)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (passed) {
                                "আপনি নিরাপদে পুকুর প্রস্তুতি ও পোনা মজুদ করার জন্য প্রস্তুত! হোম স্ক্রিনে আপনার ব্যাজ যুক্ত হয়েছে।"
                            } else {
                                "৮০%+ পেলে 'প্রস্তুত খামারি' ব্যাজ পাবেন। পাঠগুলো আবার দেখে চেষ্টা করুন।"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = {
                                qIndex = 0
                                selectedOpt = null
                                score = 0
                                finished = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("আবার পরীক্ষা দিন")
                        }
                    }
                }
            }
        } else {
            val q = questions[qIndex]
            item {
                Text(
                    text = "প্রশ্ন ${BanglaUtils.toBn(qIndex + 1)} / ${BanglaUtils.toBn(questions.size)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (qIndex + 1).toFloat() / questions.size },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(q.questionBn, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        q.optionsBn.forEachIndexed { idx, opt ->
                            val isSelected = selectedOpt == idx
                            val isCorrect = idx == q.correctIndex
                            val btnModifier = Modifier.fillMaxWidth()
                            if (selectedOpt == null) {
                                OutlinedButton(
                                    onClick = {
                                        selectedOpt = idx
                                        if (idx == q.correctIndex) score++
                                    },
                                    modifier = btnModifier,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(opt)
                                }
                            } else {
                                Surface(
                                    modifier = btnModifier,
                                    shape = RoundedCornerShape(12.dp),
                                    color = when {
                                        isCorrect -> MaterialTheme.colorScheme.primaryContainer
                                        isSelected -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                ) {
                                    Text(
                                        text = when {
                                            isCorrect -> "✓ $opt"
                                            isSelected -> "✕ $opt"
                                            else -> opt
                                        },
                                        modifier = Modifier.padding(12.dp),
                                        fontWeight = if (isCorrect || isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }

                        if (selectedOpt != null) {
                            AlertBanner(
                                title = if (selectedOpt == q.correctIndex) "সঠিক উত্তর!" else "সঠিক তথ্য:",
                                message = q.explanationBn,
                                severity = if (selectedOpt == q.correctIndex) "SAFE" else "WARNING"
                            )
                            Button(
                                onClick = {
                                    if (qIndex < questions.lastIndex) {
                                        qIndex++
                                        selectedOpt = null
                                    } else {
                                        finished = true
                                        onQuizCompleted(score, questions.size)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (qIndex < questions.lastIndex) "পরবর্তী প্রশ্ন" else "ফলাফল দেখুন")
                            }
                        }
                    }
                }
            }
        }

        if (attempts.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text("আগের পরীক্ষার ফলাফল:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
            items(attempts.take(5), key = { it.id }) { a ->
                val pct = if (a.totalQuestions > 0) (a.score * 100) / a.totalQuestions else 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(BanglaUtils.formatDateBn(a.timestampMillis), style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "${BanglaUtils.toBn(a.score)}/${BanglaUtils.toBn(a.totalQuestions)} (${BanglaUtils.toBn(pct)}%)",
                            fontWeight = FontWeight.Bold,
                            color = if (a.passed) SafeGreen else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
