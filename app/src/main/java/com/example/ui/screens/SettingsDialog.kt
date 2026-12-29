package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.core.BanglaUtils
import com.example.core.BangladeshDistricts
import com.example.data.local.PondProfile
import com.example.data.local.UserPrefs
import com.example.domain.FarmingMode
import com.example.domain.FarmingSystem
import com.example.domain.WaterType
import com.example.ui.components.AlertBanner
import com.example.ui.components.DeleteAccountConfirmDialog
import com.example.ui.components.LegalDocumentDialog
import com.example.ui.components.LegalTextsBn
import com.example.ui.components.PermissionRationaleDialog
import com.example.ui.theme.EmergencyRed
import com.google.android.gms.location.LocationServices

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    pond: PondProfile?,
    allPonds: List<PondProfile>,
    userPrefs: UserPrefs,
    syncInProgress: Boolean,
    onSavePond: (PondProfile) -> Unit,
    onSwitchPond: (Long) -> Unit,
    onDeletePond: (PondProfile) -> Unit,
    onUpdateNotification: (enabled: Boolean, hour: Int) -> Unit,
    onUpdateVoiceAutoRead: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccountAndData: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var name by remember(pond) { mutableStateOf(pond?.name ?: "") }
    var areaText by remember(pond) { mutableStateOf(pond?.areaDecimal?.toString() ?: "") }
    var depthText by remember(pond) { mutableStateOf(pond?.avgDepthFeet?.toString() ?: "") }
    var farmingSystem by remember(pond) {
        mutableStateOf(FarmingSystem.fromCode(pond?.farmingSystem ?: FarmingSystem.INTEGRATED_ZERO_WASTE.code))
    }
    var systemMenuOpen by remember { mutableStateOf(false) }
    var waterType by remember(pond) {
        mutableStateOf(WaterType.fromCode(pond?.waterType ?: WaterType.FRESH.code))
    }
    var waterMenuOpen by remember { mutableStateOf(false) }
    var salinityText by remember(pond) { mutableStateOf(pond?.salinityPpt?.takeIf { it > 0.0 }?.toString() ?: "0") }
    var electricityAvailable by remember(pond) { mutableStateOf(pond?.electricityAvailable ?: false) }
    var budgetText by remember(pond) { mutableStateOf(pond?.budgetBdt?.takeIf { it > 0.0 }?.toInt()?.toString() ?: "") }
    var duckEnabled by remember(pond) { mutableStateOf(pond?.duckEnabled ?: false) }
    var districtId by remember(pond) { mutableStateOf(pond?.districtId ?: "") }
    var farmingMode by remember(pond) { mutableIntStateOf(pond?.farmingMode ?: 1) }
    var hasRoadAccess by remember(pond) { mutableStateOf(pond?.hasRoadAccess ?: true) }
    var sunlightHours by remember(pond) { mutableIntStateOf(pond?.sunlightHours ?: 7) }
    var photoUri by remember(pond) { mutableStateOf(pond?.photoUri) }
    var customLat by remember(pond) { mutableDoubleStateOf(pond?.customLat ?: 0.0) }
    var customLon by remember(pond) { mutableDoubleStateOf(pond?.customLon ?: 0.0) }
    var hasCustomGps by remember(pond) { mutableStateOf(pond?.customLat != null && pond.customLon != null) }

    var districtMenuOpen by remember { mutableStateOf(false) }
    var notifEnabled by remember(userPrefs.notificationsEnabled) { mutableStateOf(userPrefs.notificationsEnabled) }
    var notifHourText by remember(userPrefs.weatherCheckHour) { mutableStateOf(userPrefs.weatherCheckHour.toString()) }
    var gpsStatus by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }

    var showLocationRationale by remember { mutableStateOf(false) }
    var showNotifRationale by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var pondPendingDelete by remember { mutableStateOf<PondProfile?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            photoUri = uri.toString()
        }
    }

    val fetchGps: () -> Unit = {
        @SuppressLint("MissingPermission")
        fun readLocation() {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) {
                    customLat = loc.latitude
                    customLon = loc.longitude
                    hasCustomGps = true
                    gpsStatus = "GPS অবস্থান পাওয়া গেছে!"
                } else {
                    gpsStatus = "GPS পাওয়া যায়নি, জেলার অবস্থান ব্যবহৃত হবে।"
                }
            }.addOnFailureListener {
                gpsStatus = "GPS ব্যর্থ, জেলার অবস্থান ব্যবহৃত হবে।"
            }
        }
        readLocation()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_FINE_LOCATION] == true
        ) {
            fetchGps()
        } else {
            gpsStatus = "অনুমতি ছাড়াই নিচের ৬৪ জেলার তালিকা থেকে বেছে নিন।"
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            notifEnabled = true
            onUpdateNotification(true, notifHourText.toIntOrNull() ?: 17)
        } else {
            notifEnabled = false
            onUpdateNotification(false, notifHourText.toIntOrNull() ?: 17)
        }
    }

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
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "সেটিংস ও পুকুর প্রোফাইল",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
                    }
                }

                // Active account summary
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = if (userPrefs.authMode == "ACCOUNT") {
                                "অ্যাকাউন্ট: ${userPrefs.userDisplayName.ifBlank { userPrefs.userEmail }}"
                            } else {
                                "অফলাইন মোড (Guest)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (userPrefs.userEmail.isNotBlank()) {
                            Text(userPrefs.userEmail, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }

                if (allPonds.size > 1) {
                    Text("পুকুর পরিবর্তন বা ব্যবস্থাপনা:", style = MaterialTheme.typography.labelLarge)
                    allPonds.forEach { p ->
                        val isActive = p.id == pond?.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSwitchPond(p.id) }
                                .padding(vertical = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.name, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal)
                                Text(
                                    text = if (isActive) "সক্রিয় পুকুর" else "${FarmingSystem.fromCode(p.farmingSystem).shortTitleBn} • ${BanglaUtils.formatDecimal(p.areaDecimal, 1)} শতাংশ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { pondPendingDelete = p }) {
                                Icon(
                                    Icons.Rounded.Delete,
                                    contentDescription = "${p.name} মুছুন",
                                    tint = EmergencyRed
                                )
                            }
                        }
                    }
                    HorizontalDivider()
                }

                // Optional pond photo via Android Photo Picker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (!photoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(photoUri),
                            contentDescription = "পুকুরের ছবি",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(100.dp)
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(6.dp))
                            Text("পুকুরের ছবি পরিবর্তন / যুক্ত করুন", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; formError = null },
                    label = { Text("পুকুরের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = areaText,
                        onValueChange = { areaText = it; formError = null },
                        label = { Text("আয়তন (শতাংশ)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = depthText,
                        onValueChange = { depthText = it; formError = null },
                        label = { Text("গভীরতা (ফুট)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 64 Bangladesh Districts Dropdown
                val districtLabel = districtId.takeIf { it.isNotBlank() }?.let {
                    val d = BangladeshDistricts.findById(it)
                    "${d.nameBn} (${d.divisionBn})"
                } ?: ""
                ExposedDropdownMenuBox(
                    expanded = districtMenuOpen,
                    onExpandedChange = { districtMenuOpen = it }
                ) {
                    OutlinedTextField(
                        value = districtLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("জেলা (৬৪ জেলা অফলাইন)") },
                        placeholder = { Text("জেলা নির্বাচন করুন") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtMenuOpen) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = districtMenuOpen,
                        onDismissRequest = { districtMenuOpen = false }
                    ) {
                        BangladeshDistricts.all.forEach { d ->
                            DropdownMenuItem(
                                text = { Text("${d.nameBn} (${d.divisionBn})") },
                                onClick = {
                                    districtId = d.id
                                    hasCustomGps = false
                                    districtMenuOpen = false
                                    formError = null
                                }
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                        if (fine || coarse) fetchGps() else showLocationRationale = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("বর্তমান GPS অবস্থান ব্যবহার করুন (ঐচ্ছিক)")
                }
                gpsStatus?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }

                // Universal Farming System selector (Phase 6)
                ExposedDropdownMenuBox(
                    expanded = systemMenuOpen,
                    onExpandedChange = { systemMenuOpen = it }
                ) {
                    OutlinedTextField(
                        value = farmingSystem.shortTitleBn,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("চাষ পদ্ধতি (Farming System)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = systemMenuOpen) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = systemMenuOpen,
                        onDismissRequest = { systemMenuOpen = false }
                    ) {
                        FarmingSystem.entries.forEach { sys ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(sys.shortTitleBn, fontWeight = FontWeight.Bold)
                                        Text(sys.subtitleBn, style = MaterialTheme.typography.labelSmall)
                                    }
                                },
                                onClick = {
                                    farmingSystem = sys
                                    duckEnabled = sys.hasDucks && duckEnabled
                                    systemMenuOpen = false
                                }
                            )
                        }
                    }
                }

                // Water Type selector
                ExposedDropdownMenuBox(
                    expanded = waterMenuOpen,
                    onExpandedChange = { waterMenuOpen = it }
                ) {
                    OutlinedTextField(
                        value = waterType.labelBn,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("পানির ধরন") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = waterMenuOpen) },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = waterMenuOpen,
                        onDismissRequest = { waterMenuOpen = false }
                    ) {
                        WaterType.entries.forEach { wt ->
                            DropdownMenuItem(
                                text = { Text(wt.labelBn) },
                                onClick = {
                                    waterType = wt
                                    waterMenuOpen = false
                                }
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = salinityText,
                        onValueChange = { salinityText = it },
                        label = { Text("লবণাক্ততা (ppt)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it },
                        label = { Text("বাজেট (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (farmingSystem.hasDucks) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("হাঁসসহ সমন্বিত চাষ", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = duckEnabled, onCheckedChange = { duckEnabled = it })
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("পুকুরপাড়ে বিদ্যুৎ সংযোগ আছে", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = electricityAvailable, onCheckedChange = { electricityAvailable = it })
                }

                val isCarpSystem = farmingSystem == FarmingSystem.INTEGRATED_ZERO_WASTE ||
                    farmingSystem == FarmingSystem.COMMERCIAL_CARP_POLY
                if (isCarpSystem) {
                    HorizontalDivider()
                    Text("কার্প চাষের মোড নির্বাচন করুন:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FarmingMode.entries.forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { farmingMode = mode.code }
                                .padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = farmingMode == mode.code,
                                onClick = { farmingMode = mode.code }
                            )
                            Column {
                                Text(mode.titleBn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(mode.subtitleBn, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                HorizontalDivider()
                Text("পুকুরের পরিবেশ ও সুবিধা", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("পুকুরপাড়ে গাড়ি ঢোকার রাস্তা নেই", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = !hasRoadAccess, onCheckedChange = { hasRoadAccess = !it })
                }
                Text(
                    text = "দৈনিক রোদ পড়ার সময়: ${BanglaUtils.toBn(sunlightHours)} ঘণ্টা",
                    style = MaterialTheme.typography.bodyMedium
                )
                Slider(
                    value = sunlightHours.toFloat(),
                    onValueChange = { sunlightHours = it.toInt() },
                    valueRange = 2f..10f,
                    steps = 7
                )
                if (sunlightHours < 6) {
                    AlertBanner(
                        message = "৬ ঘণ্টার কম রোদ পড়লে শেওলা/প্রাকৃতিক খাবার কম তৈরি হয়। সার দেওয়ার আগে পাড়ের ডাল ছেঁটে দিন।",
                        severity = "WARNING"
                    )
                }

                formError?.let {
                    AlertBanner(message = it, severity = "EMERGENCY")
                }

                Button(
                    onClick = {
                        val area = areaText.trim().toDoubleOrNull()
                        val depth = depthText.trim().toDoubleOrNull()
                        when {
                            name.isBlank() -> formError = "পুকুরের নাম লিখুন।"
                            area == null || area <= 0.0 -> formError = "সঠিক আয়তন (শতাংশ) লিখুন।"
                            depth == null || depth < 1.0 || depth > 20.0 -> formError = "সঠিক গভীরতা (১–২০ ফুট) লিখুন।"
                            districtId.isBlank() -> formError = "জেলা নির্বাচন করুন।"
                            else -> {
                                val now = System.currentTimeMillis()
                                val effectiveDuck = farmingSystem.hasDucks && duckEnabled
                                onSavePond(
                                    PondProfile(
                                        id = pond?.id ?: 0L,
                                        name = name.trim(),
                                        areaDecimal = area,
                                        avgDepthFeet = depth,
                                        districtId = districtId,
                                        duckEnabled = effectiveDuck,
                                        startDateMillis = pond?.startDateMillis ?: now,
                                        duckArrivalDateMillis = pond?.duckArrivalDateMillis ?: if (effectiveDuck) now else null,
                                        isPrimary = true,
                                        customLat = if (hasCustomGps) customLat else null,
                                        customLon = if (hasCustomGps) customLon else null,
                                        farmingMode = farmingMode,
                                        hasRoadAccess = hasRoadAccess,
                                        sunlightHours = sunlightHours,
                                        userId = userPrefs.activeUserId,
                                        photoUri = photoUri,
                                        farmingSystem = farmingSystem.code,
                                        waterType = waterType.code,
                                        electricityAvailable = electricityAvailable,
                                        budgetBdt = budgetText.toDoubleOrNull() ?: pond?.budgetBdt ?: 0.0,
                                        isActiveFarmTakeover = pond?.isActiveFarmTakeover ?: false,
                                        fishAgeMonths = pond?.fishAgeMonths ?: 0,
                                        currentSpeciesBn = pond?.currentSpeciesBn ?: "",
                                        currentAvgWeightG = pond?.currentAvgWeightG ?: 0.0,
                                        currentDailyFeedKg = pond?.currentDailyFeedKg ?: 0.0,
                                        currentFeedTypeBn = pond?.currentFeedTypeBn ?: "",
                                        currentWaterConditionBn = pond?.currentWaterConditionBn ?: "",
                                        salinityPpt = salinityText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                                    )
                                )
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_pond_profile_button")
                ) {
                    Text("পুকুরের তথ্য সংরক্ষণ করুন")
                }

                HorizontalDivider()

                // Notifications & Voice prefs (opt-in runtime permission!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("দৈনিক অক্সিজেন ও পরিচর্যা সতর্কতা", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Text("বিকাল ${BanglaUtils.toBn(notifHourText.toIntOrNull() ?: 17)}:০০ টায় আবহাওয়া যাচাই", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = notifEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    notifEnabled = true
                                    onUpdateNotification(true, notifHourText.toIntOrNull() ?: 17)
                                } else {
                                    showNotifRationale = true
                                }
                            } else {
                                notifEnabled = enable
                                onUpdateNotification(enable, notifHourText.toIntOrNull() ?: 17)
                            }
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("ভয়েস উত্তর স্বয়ংক্রিয়ভাবে পড়ে শোনান", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = userPrefs.voiceAutoRead, onCheckedChange = onUpdateVoiceAutoRead)
                }

                HorizontalDivider()

                // Offline-First Local Storage & Automatic Cloudflare D1 Cloud Sync Status
                val isAccount = userPrefs.authMode == "ACCOUNT"
                Text("স্টোরেজ ও ক্লাউড সিঙ্ক", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when {
                                    !isAccount -> Icons.Rounded.CloudOff
                                    userPrefs.pendingSync -> Icons.Rounded.CloudSync
                                    else -> Icons.Rounded.CloudDone
                                },
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = when {
                                    !isAccount -> "লোকাল স্টোরেজ (অফলাইন Guest)"
                                    userPrefs.pendingSync -> "অপেক্ষমান পরিবর্তন আছে — নেট এলে সিঙ্ক হবে"
                                    userPrefs.lastSyncMillis > 0L -> "ক্লাউডে সিঙ্ক করা আছে"
                                    else -> "অ্যাকাউন্ট যুক্ত — ফোনে সেভ হচ্ছে"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (isAccount) {
                                val lastText = if (userPrefs.lastSyncMillis > 0L) {
                                    "সর্বশেষ সিঙ্ক: ${BanglaUtils.formatDateBn(userPrefs.lastSyncMillis)}।"
                                } else {
                                    "ইন্টারনেট না থাকলেও সব তথ্য আগে ফোনে সেভ থাকে; নেট ফিরলেই স্বয়ংক্রিয়ভাবে ক্লাউডে সিঙ্ক হবে।"
                                }
                                lastText
                            } else {
                                "আপনার সব তথ্য ফোনের লোকাল স্টোরেজে নিরাপদ আছে। অন্য ফোনে ডেটা রাখতে সাইন-আউট করে Google বা ইমেইল দিয়ে লগইন করুন।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isAccount) {
                            FilledTonalButton(
                                onClick = onSyncNow,
                                enabled = !syncInProgress,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_sync_now_button")
                            ) {
                                if (syncInProgress) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("সিঙ্ক হচ্ছে...")
                                } else {
                                    Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("এখনই সিঙ্ক করুন")
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Offline JSON Backup & Restore
                Text("অফলাইন ব্যাকআপ ও রিস্টোর (JSON)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilledTonalButton(
                        onClick = onExportJson,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("backup_export_button")
                    ) {
                        Icon(Icons.Rounded.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("ব্যাকআপ")
                    }
                    OutlinedButton(
                        onClick = onImportJson,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("backup_import_button")
                    ) {
                        Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("রিস্টোর")
                    }
                }

                HorizontalDivider()

                // Mandatory Google Play Legal Links & Account Controls
                Text("আইনি তথ্য ও অ্যাকাউন্ট নিয়ন্ত্রণ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showPrivacyDialog = true }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("গোপনীয়তা নীতি (Privacy Policy)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showTermsDialog = true }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("ব্যবহারের শর্তাবলি (Terms of Service)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onSignOut()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("সাইন-আউট / প্রারম্ভিক পর্দায় যান")
                }

                Button(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("delete_account_button")
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("অ্যাকাউন্ট ও সকল ডেটা মুছুন")
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("বন্ধ করুন")
                }
            }
        }
    }

    if (showLocationRationale) {
        PermissionRationaleDialog(
            titleBn = "অবস্থান (Location) অনুমতি প্রয়োজন",
            messageBn = "আপনার পুকুরের নির্ভুল আবহাওয়া ও ভোরের অক্সিজেন ঝুঁকি দেখানোর জন্য GPS অবস্থান ব্যবহার করা হবে। অনুমতি না দিলেও ৬৪ জেলার তালিকা থেকে অফলাইনে ব্যবহার করতে পারবেন।",
            onConfirm = {
                showLocationRationale = false
                locationPermissionLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
                )
            },
            onDismiss = { showLocationRationale = false }
        )
    }

    if (showNotifRationale) {
        PermissionRationaleDialog(
            titleBn = "নোটিফিকেশন অনুমতি প্রয়োজন",
            messageBn = "ভোরবেলা অক্সিজেন কমে যাওয়ার ঝুঁকি, ভারী বৃষ্টি ও হাঁসের টিকার রিমাইন্ডার পাঠানোর জন্য নোটিফিকেশন অনুমতি দিন।",
            onConfirm = {
                showNotifRationale = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onDismiss = {
                showNotifRationale = false
                notifEnabled = false
            }
        )
    }

    if (showPrivacyDialog) {
        LegalDocumentDialog(
            titleBn = "গোপনীয়তা নীতি",
            bodyBn = LegalTextsBn.PRIVACY_POLICY,
            externalUrl = userPrefs.privacyPolicyUrl,
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showTermsDialog) {
        LegalDocumentDialog(
            titleBn = "ব্যবহারের শর্তাবলি",
            bodyBn = LegalTextsBn.TERMS,
            externalUrl = userPrefs.termsUrl,
            onDismiss = { showTermsDialog = false }
        )
    }

    if (showDeleteConfirm) {
        DeleteAccountConfirmDialog(
            onConfirmDelete = {
                showDeleteConfirm = false
                onDismiss()
                onDeleteAccountAndData()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    pondPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pondPendingDelete = null },
            title = { Text("পুকুরটি মুছে ফেলবেন?") },
            text = { Text("'${target.name}' পুকুরটি তালিকা থেকে মুছে যাবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePond(target)
                        pondPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) {
                    Text("মুছুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { pondPendingDelete = null }) {
                    Text("বাতিল")
                }
            }
        )
    }
}
