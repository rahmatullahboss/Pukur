package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.WarningOnContainerDark
import com.example.ui.theme.WarningOnContainerLight
import com.example.ui.theme.WarningOrange
import com.example.ui.theme.WarningOrangeContainer
import com.example.ui.theme.WarningOrangeContainerDark
import com.example.ui.theme.WarningOrangeDark

@Composable
fun AiDisclaimerBanner(modifier: Modifier = Modifier) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val bg = if (isDark) WarningOrangeContainerDark else WarningOrangeContainer
    val accent = if (isDark) WarningOrangeDark else WarningOrange
    val textColor = if (isDark) WarningOnContainerDark else WarningOnContainerLight
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = bg,
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "AI পরামর্শ প্রাথমিক নির্দেশনার জন্য; গুরুতর সমস্যায় নিকটস্থ উপজেলা মৎস্য কর্মকর্তার পরামর্শ নিন।",
                style = MaterialTheme.typography.bodySmall,
                color = textColor
            )
        }
    }
}

@Composable
fun LegalDocumentDialog(
    titleBn: String,
    bodyBn: String,
    externalUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titleBn, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(bodyBn, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("বুঝেছি")
            }
        },
        dismissButton = {
            if (externalUrl.startsWith("https://")) {
                TextButton(
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(externalUrl)))
                        }
                    }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("ওয়েবসাইটে দেখুন")
                }
            }
        }
    )
}

@Composable
fun PermissionRationaleDialog(
    titleBn: String,
    messageBn: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titleBn, fontWeight = FontWeight.Bold) },
        text = { Text(messageBn, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("অনুমতি দিন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("এখন নয়")
            }
        }
    )
}

@Composable
fun DeleteAccountConfirmDialog(
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("অ্যাকাউন্ট ও সকল ডেটা মুছবেন?", fontWeight = FontWeight.Bold, color = EmergencyRed) },
        text = {
            Text(
                text = "এই কাজটি ফিরিয়ে নেওয়া যাবে না। আপনার পুকুরের তথ্য, চেক-ইন লগ, খরচ-সাশ্রয় খাতা, AI ইতিহাস ও সংরক্ষিত নম্বর স্থায়ীভাবে মুছে যাবে।",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
            ) {
                Text("হ্যাঁ, সব মুছে ফেলুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল")
            }
        }
    )
}

object LegalTextsBn {
    const val PRIVACY_POLICY = """
পুকুরবন্ধু (PukurBondhu) আপনার ব্যক্তিগত তথ্যের গোপনীয়তাকে সর্বোচ্চ গুরুত্ব দেয়।

১. তথ্য সংরক্ষণ:
আপনার পুকুরের মাপ, আয়-ব্যয়ের হিসাব, নমুনা ওজন, চেক-ইন লগ ও সংরক্ষিত ফোন নম্বর আপনার ফোনের ভেতরেই (অফলাইন Room Database) সংরক্ষিত থাকে।

২. ঐচ্ছিক অনুমতিসমূহ:
• ক্যামেরা: কেবল আপনি যখন AI ছবি ডক্টরে মাছ বা পানির ছবি তুলতে চান।
• মাইক্রোফোন: কেবল বাংলা ভয়েস সহায়কে প্রশ্ন করার সময়।
• অবস্থান (Location): কেবল আবহাওয়া আপডেটের জন্য (না দিলেও ৬৪ জেলার তালিকা থেকে অফলাইনে ব্যবহার করা যায়)।
• নোটিফিকেশন: কেবল আপনি চালু করলে অক্সিজেন ও পরিচর্যার সতর্কতা পাঠাতে।

৩. AI বিশ্লেষণ ও তৃতীয় পক্ষ:
আপনি AI ছবি ডক্টর বা ভয়েস সহায়ক ব্যবহার করলে আপনার প্রশ্ন ও নির্বাচিত ছবি নিরাপদ HTTPS সংযোগে AI সার্ভারে পাঠানো হয়। আমরা কোনো বিজ্ঞাপন নেটওয়ার্কে আপনার ব্যক্তিগত তথ্য বিক্রি বা শেয়ার করি না।

৪. ডেটা মুছে ফেলার অধিকার:
সেটিংস থেকে যেকোনো সময় 'অ্যাকাউন্ট ও সকল ডেটা মুছুন' চেপে আপনার সকল তথ্য স্থায়ীভাবে মুছে ফেলতে পারবেন।
"""

    const val TERMS = """
পুকুরবন্ধু ব্যবহারের শর্তাবলি:

১. পরামর্শমূলক সেবা:
এই অ্যাপে প্রদত্ত সকল হিসাব, চুন-লবণ ও ওষুধের মাত্রা এবং AI পরামর্শ কেবল প্রাথমিক নির্দেশনার জন্য। গুরুতর রোগ, ব্যাপক মাছের মৃত্যু বা জটিল পরিস্থিতিতে সর্বদা নিকটস্থ উপজেলা মৎস্য কর্মকর্তার সরাসরি পরামর্শ নিন।

২. ব্যবহারকারীর দায়িত্ব:
পুকুরের সঠিক আয়তন ও গভীরতা প্রদান করা এবং রাসায়নিক ব্যবহারের আগে সতর্কতা পড়ে নেওয়া ব্যবহারকারীর নিজ দায়িত্ব।

৩. সেবা ও সীমা:
অফলাইন ক্যালকুলেটর ও SOS গাইড ইন্টারনেট ছাড়াই চলবে। AI ও আবহাওয়া সেবার জন্য ইন্টারনেট সংযোগ প্রয়োজন এবং ন্যায্য ব্যবহারের দৈনিক সীমা প্রযোজ্য হতে পারে।
"""
}
