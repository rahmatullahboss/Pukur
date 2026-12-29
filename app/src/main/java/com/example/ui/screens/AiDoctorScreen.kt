package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import com.example.core.BanglaUtils
import com.example.data.local.DiagnosisHistoryEntity
import com.example.data.local.PondProfile
import com.example.domain.FarmingSystem
import com.example.ui.AiDoctorUiState
import com.example.ui.AiQuotaState
import com.example.ui.components.AlertBanner
import com.example.ui.components.RiskBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedContainer
import java.io.File

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiDoctorScreen(
    pond: PondProfile?,
    quotaState: AiQuotaState,
    state: AiDoctorUiState,
    history: List<DiagnosisHistoryEntity>,
    onAnalyze: (Bitmap?, modeBn: String, noteBn: String) -> Unit,
    onRefreshQuota: () -> Unit,
    onDeleteHistory: (DiagnosisHistoryEntity) -> Unit,
    onOpenVoice: () -> Unit,
    onOpenSos: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val activeSystem = FarmingSystem.fromCode(pond?.farmingSystem ?: FarmingSystem.INTEGRATED_ZERO_WASTE.code)
    val modes = listOf("পানির রঙ পরীক্ষা", "মাছের রোগ নির্ণয়", "সাধারণ সমস্যা")
    var selectedMode by remember { mutableStateOf(modes.first()) }
    var note by remember { mutableStateOf("") }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showCameraDialog by remember { mutableStateOf(false) }
    var showCameraRationale by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedBitmap = decodeBitmapFromUri(context, uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) showCameraDialog = true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "AI ছবি ডক্টর",
                subtitle = "সক্রিয় পুকুর: ${pond?.name ?: "অনির্ধারিত"} • ${activeSystem.shortTitleBn}",
                icon = Icons.Rounded.AutoAwesome
            )
        }

        // Daily Quota Banner from Cloudflare Worker (/api/v1/quota)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (quotaState) {
                                is AiQuotaState.Available -> "আজকের AI কোটা বাকি: ${BanglaUtils.toBn(quotaState.info.remaining)} / ${BanglaUtils.toBn(quotaState.info.limit)} টি"
                                is AiQuotaState.Loading -> "আজকের AI কোটা যাচাই হচ্ছে..."
                                is AiQuotaState.Unconfigured -> "AI সেবা এখনো চালু হয়নি (অফলাইন ফিচার সচল)"
                                is AiQuotaState.Offline -> "অফলাইন মোড — কোটা তথ্য পাওয়া যায়নি"
                                AiQuotaState.Idle -> "AI সেবা সংযোগ পরীক্ষা করুন"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "ছবি পাঠানোর আগে স্বয়ংক্রিয়ভাবে ≤ ৩০০ KB করে ছোট করা হয় (ডেটা সাশ্রয়)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onRefreshQuota) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "কোটা রিফ্রেশ করুন")
                    }
                }
            }
        }

        item {
            com.example.ui.components.AiDisclaimerBanner()
        }

        // Capture mode selection
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "১. পরীক্ষার ধরন নির্বাচন করুন",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        modes.forEach { m ->
                            FilterChip(
                                selected = selectedMode == m,
                                onClick = { selectedMode = m },
                                label = { Text(m) }
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) showCameraDialog = true
                                else showCameraRationale = true
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_open_camera_button")
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("ক্যামেরা")
                        }
                        FilledTonalButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_pick_gallery_button")
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("গ্যালারি")
                        }
                    }

                    selectedBitmap?.let { bmp ->
                        Spacer(Modifier.height(12.dp))
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "নির্বাচিত ছবি",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            IconButton(
                                onClick = { selectedBitmap = null },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                ) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "ছবি সরান",
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("লক্ষণ বা প্রশ্ন লিখুন (ঐচ্ছিক)") },
                        placeholder = { Text("যেমন: সকাল থেকে মাছ ওপরে ভাসছে...") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_note_input")
                    )

                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onAnalyze(selectedBitmap, selectedMode, note.trim()) },
                            enabled = state !is AiDoctorUiState.Loading && (selectedBitmap != null || note.isNotBlank()),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(50.dp)
                                .testTag("ai_analyze_button")
                        ) {
                            if (state is AiDoctorUiState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("বিশ্লেষণ চলছে...")
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("AI দিয়ে পরীক্ষা করুন")
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenVoice,
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text("ভয়েস")
                        }
                    }
                }
            }
        }

        // Result card
        when (state) {
            is AiDoctorUiState.Success -> {
                val res = state.result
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
                                Text(
                                    text = "পরীক্ষার ফলাফল (${state.modeBn})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                RiskBadge(res.riskBadgeBn)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "সম্ভাব্য সমস্যা:",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(text = res.diagnosisBn, style = MaterialTheme.typography.bodyMedium)

                            if (res.actionStepsBn.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "এখনই করণীয়:",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                res.actionStepsBn.forEachIndexed { idx, s ->
                                    Text(
                                        text = "${BanglaUtils.toBn(idx + 1)}. $s",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }

                            if (res.dontsBn.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "কী করা যাবে না:",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                        res.dontsBn.forEach { d ->
                                            Text(
                                                text = "✕ $d",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            is AiDoctorUiState.RateLimited -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AlertBanner(message = state.messageBn, severity = "WARNING", title = "দৈনিক AI সীমা শেষ (429)")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onOpenSos, modifier = Modifier.weight(1f)) {
                                Text("অফলাইন SOS গাইড")
                            }
                            OutlinedButton(onClick = onOpenGuide, modifier = Modifier.weight(1f)) {
                                Text("অফলাইন গাইড")
                            }
                        }
                    }
                }
            }
            is AiDoctorUiState.NotConfigured -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AlertBanner(message = state.messageBn, severity = "INFO", title = "AI সেবা এখনো চালু হয়নি")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onOpenSos, modifier = Modifier.weight(1f)) {
                                Text("অফলাইন SOS গাইড")
                            }
                            OutlinedButton(onClick = onOpenGuide, modifier = Modifier.weight(1f)) {
                                Text("অফলাইন গাইড")
                            }
                        }
                    }
                }
            }
            is AiDoctorUiState.Error -> {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AlertBanner(message = state.messageBn, severity = "EMERGENCY", title = "AI বিশ্লেষণ ব্যর্থ")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onOpenSos, modifier = Modifier.weight(1f)) {
                                Text("অফলাইন SOS গাইড")
                            }
                            OutlinedButton(onClick = onOpenGuide, modifier = Modifier.weight(1f)) {
                                Text("অফলাইন গাইড")
                            }
                        }
                    }
                }
            }
            else -> Unit
        }

        // Offline Diagnosis History
        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader(
                title = "আগের পরামর্শের ইতিহাস (অফলাইন)",
                subtitle = "${BanglaUtils.toBn(history.size)}টি রেকর্ড সংরক্ষিত",
                icon = Icons.Rounded.History
            )
        }

        if (history.isEmpty()) {
            item {
                Text(
                    text = "এখনো কোনো AI পরীক্ষা করা হয়নি। ইন্টারনেট থাকাকালীন পরীক্ষা করলে তা এখানে অফলাইনে জমা থাকবে।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(history, key = { it.id }) { h ->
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
                                text = "${h.modeBn} • ${BanglaUtils.formatDateBn(h.timestampMillis)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RiskBadge(h.riskBadgeBn)
                                IconButton(onClick = { onDeleteHistory(h) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        if (h.questionOrNoteBn.isNotBlank()) {
                            Text(
                                text = "প্রশ্ন/নোট: ${h.questionOrNoteBn}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(text = h.diagnosisBn, style = MaterialTheme.typography.bodyMedium)
                        if (h.actionStepsBn.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "করণীয়:\n${h.actionStepsBn}",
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

    if (showCameraDialog) {
        CameraXCaptureDialog(
            onDismiss = { showCameraDialog = false },
            onPhotoCaptured = { bmp ->
                selectedBitmap = bmp
                showCameraDialog = false
            }
        )
    }

    if (showCameraRationale) {
        com.example.ui.components.PermissionRationaleDialog(
            titleBn = "ক্যামেরার অনুমতি প্রয়োজন",
            messageBn = "পুকুরের পানি বা অসুস্থ মাছের ছবি তুলে AI বিশ্লেষণ করার জন্য ক্যামেরার অনুমতি দিন। চাইলে 'গ্যালারি' দিয়ে অনুমতি ছাড়াই ছবি বাছতে পারবেন।",
            onConfirm = {
                showCameraRationale = false
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onDismiss = { showCameraRationale = false }
        )
    }
}

@Composable
private fun CameraXCaptureDialog(
    onDismiss: () -> Unit,
    onPhotoCaptured: (Bitmap) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val imageCapture = remember { ImageCapture.Builder().build() }
    val previewView = remember { PreviewView(context) }

    DisposableEffect(Unit) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var provider: ProcessCameraProvider? = null
        future.addListener({
            try {
                provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                provider?.unbindAll()
                provider?.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
            } catch (_: Exception) {
                onDismiss()
            }
        }, executor)
        onDispose {
            try { provider?.unbindAll() } catch (_: Exception) {}
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                Surface(shape = RoundedCornerShape(50.dp), color = MaterialTheme.colorScheme.surface) {
                    Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন", modifier = Modifier.padding(8.dp))
                }
            }
            Button(
                onClick = {
                    val file = File(context.cacheDir, "pukur_capture_${System.currentTimeMillis()}.jpg")
                    val outputOpts = ImageCapture.OutputFileOptions.Builder(file).build()
                    imageCapture.takePicture(
                        outputOpts,
                        ContextCompat.getMainExecutor(context),
                        object : ImageCapture.OnImageSavedCallback {
                            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                val bmp = BitmapFactory.decodeFile(file.absolutePath)
                                if (bmp != null) onPhotoCaptured(bmp) else onDismiss()
                            }

                            override fun onError(exception: ImageCaptureException) {
                                onDismiss()
                            }
                        }
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .height(54.dp)
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("ছবি তুলুন")
            }
        }
    }
}

private fun decodeBitmapFromUri(context: Context, uri: Uri): Bitmap? {
    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        }
    }.getOrNull()
}
