package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.VoiceUiState
import com.example.ui.theme.EmergencyRed

@Composable
fun VoiceAssistantDialog(
    state: VoiceUiState,
    partialTranscript: String,
    isSpeaking: Boolean,
    onDismiss: () -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onSubmitTextQuestion: (String) -> Unit,
    onSpeak: (String) -> Unit,
    onStopSpeak: () -> Unit,
    onOpenSos: () -> Unit = {},
    onOpenGuide: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    var typedQuestion by remember { mutableStateOf("") }

    Dialog(onDismissRequest = {
        onStopListening()
        onStopSpeak()
        onDismiss()
    }) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "বাংলা ভয়েস সহায়ক",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = {
                        onStopListening()
                        onStopSpeak()
                        onDismiss()
                    }) {
                        Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Mic control
                val listening = state is VoiceUiState.Listening
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            if (listening) EmergencyRed.copy(alpha = 0.16f)
                            else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { if (listening) onStopListening() else onStartListening() },
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("voice_mic_toggle")
                    ) {
                        Icon(
                            imageVector = if (listening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                            contentDescription = if (listening) "শোনা বন্ধ করুন" else "কথা বলুন",
                            tint = if (listening) EmergencyRed else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    text = when (state) {
                        VoiceUiState.Listening -> partialTranscript.ifBlank { "শুনছি... বাংলায় আপনার প্রশ্ন বলুন" }
                        VoiceUiState.Thinking -> "উত্তর তৈরি হচ্ছে..."
                        else -> "ভেজা হাতেও মাইকে ট্যাপ করে প্রশ্ন করুন"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (listening) EmergencyRed else MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (state is VoiceUiState.Thinking) {
                    Spacer(Modifier.height(12.dp))
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }

                if (state is VoiceUiState.Streaming || state is VoiceUiState.Success) {
                    val q = if (state is VoiceUiState.Streaming) state.questionBn else (state as VoiceUiState.Success).questionBn
                    val a = if (state is VoiceUiState.Streaming) state.answerBn else (state as VoiceUiState.Success).answerBn
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "প্রশ্ন: $q",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = a,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (state is VoiceUiState.Success) {
                                Spacer(Modifier.height(10.dp))
                                FilledTonalButton(
                                    onClick = { if (isSpeaking) onStopSpeak() else onSpeak(a) },
                                    modifier = Modifier.testTag("voice_tts_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isSpeaking) "পড়া বন্ধ করুন" else "জোরে পড়ে শোনান")
                                }
                            }
                        }
                    }
                }

                if (state is VoiceUiState.RateLimited) {
                    Spacer(Modifier.height(10.dp))
                    AlertBanner(message = state.messageBn, severity = "WARNING", title = "দৈনিক AI সীমা শেষ (429)")
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onDismiss(); onOpenSos() }, modifier = Modifier.weight(1f)) {
                            Text("অফলাইন SOS")
                        }
                        FilledTonalButton(onClick = { onDismiss(); onOpenGuide() }, modifier = Modifier.weight(1f)) {
                            Text("অফলাইন গাইড")
                        }
                    }
                }

                if (state is VoiceUiState.NotConfigured) {
                    Spacer(Modifier.height(10.dp))
                    AlertBanner(message = state.messageBn, severity = "INFO", title = "AI সেবা এখনো চালু হয়নি")
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onDismiss(); onOpenSos() }, modifier = Modifier.weight(1f)) {
                            Text("অফলাইন SOS")
                        }
                        FilledTonalButton(onClick = { onDismiss(); onOpenGuide() }, modifier = Modifier.weight(1f)) {
                            Text("অফলাইন গাইড")
                        }
                    }
                }

                if (state is VoiceUiState.Error) {
                    Spacer(Modifier.height(10.dp))
                    AlertBanner(message = state.messageBn, severity = "WARNING")
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(onClick = { onDismiss(); onOpenSos() }, modifier = Modifier.weight(1f)) {
                            Text("অফলাইন SOS")
                        }
                        FilledTonalButton(onClick = { onDismiss(); onOpenGuide() }, modifier = Modifier.weight(1f)) {
                            Text("অফলাইন গাইড")
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = typedQuestion,
                        onValueChange = { typedQuestion = it },
                        placeholder = { Text("বা লিখে প্রশ্ন করুন...") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("voice_text_input")
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (typedQuestion.isNotBlank()) {
                                val q = typedQuestion.trim()
                                typedQuestion = ""
                                onSubmitTextQuestion(q)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("voice_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "পাঠান", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
