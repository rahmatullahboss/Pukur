package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.theme.EmergencyOnContainerDark
import com.example.ui.theme.EmergencyOnContainerLight
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.EmergencyRedContainer
import com.example.ui.theme.EmergencyRedContainerDark
import com.example.ui.theme.EmergencyRedDark
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SafeGreenContainer
import com.example.ui.theme.SafeGreenContainerDark
import com.example.ui.theme.SafeGreenDark
import com.example.ui.theme.SafeGreenOnContainerDark
import com.example.ui.theme.SafeGreenOnContainerLight
import com.example.ui.theme.WarningOnContainerDark
import com.example.ui.theme.WarningOnContainerLight
import com.example.ui.theme.WarningOrange
import com.example.ui.theme.WarningOrangeContainer
import com.example.ui.theme.WarningOrangeContainerDark
import com.example.ui.theme.WarningOrangeDark

@Composable
fun AsyncDrawableBanner(
    @DrawableRes resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 16f / 9f
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(20.dp))
    )
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

@Composable
fun AlertBanner(
    message: String,
    severity: String, // "EMERGENCY", "WARNING", "INFO", "SAFE"
    modifier: Modifier = Modifier,
    title: String? = null
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val bg: Color
    val accent: Color
    val textColor: Color
    val icon: ImageVector
    when (severity) {
        "EMERGENCY" -> {
            bg = if (isDark) EmergencyRedContainerDark else EmergencyRedContainer
            accent = if (isDark) EmergencyRedDark else EmergencyRed
            textColor = if (isDark) EmergencyOnContainerDark else EmergencyOnContainerLight
            icon = Icons.Rounded.ErrorOutline
        }
        "WARNING" -> {
            bg = if (isDark) WarningOrangeContainerDark else WarningOrangeContainer
            accent = if (isDark) WarningOrangeDark else WarningOrange
            textColor = if (isDark) WarningOnContainerDark else WarningOnContainerLight
            icon = Icons.Rounded.WarningAmber
        }
        "SAFE" -> {
            bg = if (isDark) SafeGreenContainerDark else SafeGreenContainer
            accent = if (isDark) SafeGreenDark else SafeGreen
            textColor = if (isDark) SafeGreenOnContainerDark else SafeGreenOnContainerLight
            icon = Icons.Rounded.Info
        }
        else -> {
            bg = MaterialTheme.colorScheme.secondaryContainer
            accent = MaterialTheme.colorScheme.secondary
            textColor = MaterialTheme.colorScheme.onSecondaryContainer
            icon = Icons.Rounded.Info
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(22.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor
                )
            }
        }
    }
}

@Composable
fun RiskBadge(labelBn: String) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val (bg, fg) = when {
        labelBn.contains("জরুরি") || labelBn.contains("উচ্চ") -> {
            if (isDark) EmergencyRedContainerDark to EmergencyRedDark
            else EmergencyRedContainer to EmergencyRed
        }
        labelBn.contains("মাঝারি") || labelBn.contains("সতর্ক") -> {
            if (isDark) WarningOrangeContainerDark to WarningOrangeDark
            else WarningOrangeContainer to WarningOrange
        }
        else -> {
            if (isDark) SafeGreenContainerDark to SafeGreenDark
            else SafeGreenContainer to SafeGreen
        }
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.4f))
    ) {
        Text(
            text = labelBn,
            color = fg,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}
