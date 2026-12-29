package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.BanglaUtils
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.PondProfile
import com.example.domain.FarmingSystem
import com.example.domain.GuideContent
import com.example.domain.PondCalculator
import com.example.domain.SosPlaybook
import com.example.domain.SystemPlaybookProvider
import com.example.ui.components.SectionHeader
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedContainer

@Composable
fun SosScreen(
    pond: PondProfile?,
    contacts: List<EmergencyContactEntity>,
    onSaveContact: (EmergencyContactEntity) -> Unit,
    onDeleteContact: (EmergencyContactEntity) -> Unit
) {
    val context = LocalContext.current
    val area = pond?.areaDecimal
    val depth = pond?.avgDepthFeet
    val activeSystem = FarmingSystem.fromCode(pond?.farmingSystem ?: FarmingSystem.INTEGRATED_ZERO_WASTE.code)
    val systemPlaybooks = remember(activeSystem) {
        SystemPlaybookProvider.getPlaybooksFor(activeSystem).map { sp ->
            SosPlaybook(
                id = sp.id,
                titleBn = "[${activeSystem.shortTitleBn}] ${sp.titleBn}",
                symptomsBn = sp.symptomsBn,
                urgencyBn = sp.urgencyBn,
                stepsBn = sp.stepsBn,
                dontsBn = sp.dontsBn,
                dosageChemical = sp.dosageChemical
            )
        }
    }
    val allPlaybooks = remember(systemPlaybooks) { systemPlaybooks + GuideContent.sosPlaybooks }

    var editingContact by remember { mutableStateOf<EmergencyContactEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = EmergencyRed),
                shape = RoundedCornerShape(20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.Emergency,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "জরুরি SOS উদ্ধার গাইড (১০০% অফলাইন)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = if (area != null && depth != null) {
                                "পুকুর: ${BanglaUtils.formatDecimal(area, 1)} শতাংশ • গড় গভীরতা: ${BanglaUtils.formatDecimal(depth, 1)} ফুট — সব ডোজ আপনার পুকুর অনুযায়ী হিসাব করা হয়েছে।"
                            } else {
                                "সঠিক ডোজ দেখতে সেটিংস থেকে আপনার পুকুরের আয়তন ও গভীরতা যুক্ত করুন।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFFEAEA)
                        )
                    }
                }
            }
        }

        item {
            com.example.ui.components.AiDisclaimerBanner()
        }

        items(allPlaybooks, key = { it.id }) { pb ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = pb.titleBn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmergencyRed,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(50.dp)
                        ) {
                            Text(
                                text = pb.urgencyBn,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "লক্ষণ: ${pb.symptomsBn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Auto-calculated dosage box ONLY when user has entered their real pond dimensions
                    pb.dosageChemical?.let { chem ->
                        Spacer(Modifier.height(10.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                if (area != null && depth != null) {
                                    val (minG, maxG) = PondCalculator.calculateChemicalDosage(chem, area, depth)
                                    val dosageText = if ((maxG - minG) < 2.0) {
                                        BanglaUtils.formatWeightGrams(minG)
                                    } else {
                                        "${BanglaUtils.formatWeightGrams(minG)} – ${BanglaUtils.formatWeightGrams(maxG)}"
                                    }
                                    Text(
                                        text = "আপনার পুকুরের নিরাপদ ডোজ: ${chem.nameBn}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = dosageText,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Text(
                                        text = "${chem.nameBn}: নিরাপদ ডোজ দেখতে আগে পুকুরের মাপ যুক্ত করুন।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "এখনই করণীয়:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    pb.stepsBn.forEachIndexed { idx, step ->
                        Text(
                            text = "${BanglaUtils.toBn(idx + 1)}. $step",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "যা কখনোই করবেন না:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            pb.dontsBn.forEach { d ->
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

        // Local Emergency Directory
        item {
            Spacer(Modifier.height(6.dp))
            SectionHeader(
                title = "স্থানীয় জরুরি ফোন নম্বর",
                subtitle = "১ ট্যাপেই সরাসরি কল করুন",
                icon = Icons.Rounded.PhoneInTalk,
                trailing = {
                    FilledTonalButton(
                        onClick = { showAddDialog = true },
                        modifier = Modifier.testTag("add_emergency_contact_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("যোগ করুন")
                    }
                }
            )
        }

        if (contacts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = "এখনো কোনো জরুরি ফোন নম্বর যোগ করা হয়নি। 'যোগ করুন' বোতামে চেপে আপনার এলাকার উপজেলা মৎস্য কর্মকর্তা, হ্যাচারি বা ওষুধের দোকানের আসল নম্বর সংরক্ষণ করুন।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        items(contacts, key = { it.id }) { contact ->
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
                        Text(
                            text = contact.roleBn,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = contact.nameBn.ifBlank { "নাম যুক্ত করুন" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (contact.phoneNumber.isNotBlank()) {
                            Text(
                                text = BanglaUtils.toBn(contact.phoneNumber),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    IconButton(onClick = { editingContact = contact }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "সম্পাদনা")
                    }
                    if (contact.phoneNumber.isNotBlank()) {
                        Button(
                            onClick = {
                                val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phoneNumber}"))
                                context.startActivity(dialIntent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("call_contact_${contact.id}")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = "কল", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("কল")
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }

    if (showAddDialog || editingContact != null) {
        val current = editingContact
        ContactEditDialog(
            initial = current,
            onDismiss = {
                showAddDialog = false
                editingContact = null
            },
            onSave = { role, name, phone ->
                onSaveContact(
                    EmergencyContactEntity(
                        id = current?.id ?: 0L,
                        roleBn = role,
                        nameBn = name,
                        phoneNumber = phone
                    )
                )
                showAddDialog = false
                editingContact = null
            },
            onDelete = if (current != null) {
                {
                    onDeleteContact(current)
                    editingContact = null
                }
            } else null
        )
    }
}

@Composable
private fun ContactEditDialog(
    initial: EmergencyContactEntity?,
    onDismiss: () -> Unit,
    onSave: (role: String, name: String, phone: String) -> Unit,
    onDelete: (() -> Unit)?
) {
    var role by remember { mutableStateOf(initial?.roleBn ?: "") }
    var name by remember { mutableStateOf(initial?.nameBn ?: "") }
    var phone by remember { mutableStateOf(initial?.phoneNumber ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "নতুন নম্বর যোগ করুন" else "নম্বর সম্পাদনা করুন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("পদবি / ধরন (যেমন: মৎস্য কর্মকর্তা)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ব্যক্তি বা প্রতিষ্ঠানের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নম্বর (যেমন: 017...)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (role.isNotBlank()) onSave(role.trim(), name.trim(), phone.trim())
                }
            ) {
                Text("সংরক্ষণ")
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = EmergencyRed)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("বাতিল")
                }
            }
        }
    )
}
