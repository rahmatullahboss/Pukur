package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldOnContainer,
    secondary = PondTealSecondary,
    onSecondary = PondTealOnSecondary,
    secondaryContainer = PondTealContainer,
    onSecondaryContainer = PondTealOnContainer,
    tertiary = HarvestAmberTertiary,
    onTertiary = HarvestAmberOnTertiary,
    tertiaryContainer = HarvestAmberContainer,
    onTertiaryContainer = HarvestAmberOnContainer,
    error = EmergencyRed,
    onError = EmergencyOnRed,
    errorContainer = EmergencyRedContainer,
    onErrorContainer = EmergencyOnRedContainer,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val DarkColors = darkColorScheme(
    primary = EmeraldPrimaryDark,
    onPrimary = EmeraldOnPrimaryDark,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldOnContainerDark,
    secondary = PondTealSecondaryDark,
    onSecondary = PondTealOnContainer,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = HarvestAmberContainer,
    onTertiary = HarvestAmberOnContainer,
    tertiaryContainer = HarvestAmberTertiary,
    onTertiaryContainer = HarvestAmberContainer,
    error = EmergencyRedDark,
    onError = EmergencyOnRedContainer,
    errorContainer = EmergencyRedContainerDark,
    onErrorContainer = EmergencyRedContainer,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineLight,
    outlineVariant = SurfaceVariantDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PukurBondhuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
