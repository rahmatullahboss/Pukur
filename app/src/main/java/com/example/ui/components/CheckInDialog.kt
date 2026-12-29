package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.core.BanglaUtils
import com.example.domain.CheckInEvaluation
import com.example.domain.CheckInRiskEngine
import com.example.ui.theme.EmergencyRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DawnCheckInDialog(
    evaluation: CheckInEvaluation?,
    onSubmit: (weather: String, waterColor: String, secchiInches: Int, smell: String, behavior: String) -> Unit,
    onJumpSos: () -> Unit,
    onJumpAiDoctor: () -> Unit,
    onDismiss: () -> Unit
) {
    var weather by remember { mutableStateOf(CheckInRiskEngine.weatherOptions.first()) }
    var waterColor by remember { mutableStateOf(CheckInRiskEngine.waterColorOptions[1]) }
    var secchiInches by remember { mutableIntStateOf(14) }
    var smell by remember { mutableStateOf(CheckInRiskEngine.smellSurfaceOptions.first()) }
    var behavior by remember { mutableStateOf(CheckInRiskEngine.fishBehaviorOptions.first()) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "৩০-সেকেন্ড ভোরের চেক-ইন",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                if (evaluation != null) {
                    Spacer(Modifier.height(8.dp))
                    AlertBanner(
                        title = evaluation.headlineBn,
                        message = evaluation.actionsBn.joinToString("\n• ", prefix = "• "),
                        severity = evaluation.riskLevel
                    )
                    Spacer(Modifier.height(12.dp))
                    if (evaluation.recommendSos) {
                        Button(
                            onClick = {
                                onDismiss()
                                onJumpSos()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkin_open_sos_button")
                        ) {
                            Text("জরুরি SOS সমাধান খুলুন")
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    if (evaluation.recommendAiDoctor) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onJumpAiDoctor()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkin_open_ai_button")
                        ) {
                            Text("AI ডক্টরে ছবি দেখান")
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                    Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text("ঠিক আছে")
                    }
                } else {
                    Text(
                        text = "১. আজকের আবহাওয়া",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CheckInRiskEngine.weatherOptions.forEach { opt ->
                            FilterChip(
                                selected = weather == opt,
                                onClick = { weather = opt },
                                label = { Text(opt) }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "২. পানির রঙ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CheckInRiskEngine.waterColorOptions.forEach { opt ->
                            FilterChip(
                                selected = waterColor == opt,
                                onClick = { waterColor = opt },
                                label = { Text(opt) }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "৩. কনুই/সেকি ডিস্ক গভীরতা: ${BanglaUtils.toBn(secchiInches)} ইঞ্চি (আদর্শ: ১২–১৮)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = secchiInches.toFloat(),
                        onValueChange = { secchiInches = it.toInt() },
                        valueRange = 6f..24f,
                        steps = 17
                    )

                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "৪. পানির গন্ধ ও উপরিতল",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CheckInRiskEngine.smellSurfaceOptions.forEach { opt ->
                            FilterChip(
                                selected = smell == opt,
                                onClick = { smell = opt },
                                label = { Text(opt) }
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "৫. মাছের আচরণ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CheckInRiskEngine.fishBehaviorOptions.forEach { opt ->
                            FilterChip(
                                selected = behavior == opt,
                                onClick = { behavior = opt },
                                label = { Text(opt) }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                            Text("বাতিল")
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { onSubmit(weather, waterColor, secchiInches, smell, behavior) },
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("submit_checkin_button")
                        ) {
                            Text("ঝুঁকি পরীক্ষা করুন")
                        }
                    }
                }
            }
        }
    }
}
