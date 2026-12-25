package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorMixBorderElevated = androidx.compose.ui.graphics.Color(0xFF283448)
private val ColorMixBorderSubtle = androidx.compose.ui.graphics.Color(0xFF1F2A3A)

private val PhysDarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = ObsidianBg,
    primaryContainer = CyanSoftBg,
    onPrimaryContainer = CyanAccent,
    secondary = AmberStreak,
    onSecondary = ObsidianBg,
    secondaryContainer = AmberSoftBg,
    onSecondaryContainer = AmberStreak,
    tertiary = VioletBuilder,
    onTertiary = ObsidianBg,
    tertiaryContainer = VioletSoftBg,
    onTertiaryContainer = VioletBuilder,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateCardElevated,
    surfaceContainerHighest = ColorMixBorderElevated,
    outline = HairlineBorder,
    outlineVariant = ColorMixBorderSubtle,
    error = RoseError,
    onError = ObsidianBg,
    errorContainer = RoseSoftBg,
    onErrorContainer = RoseError,
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PhysFormulaTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PhysDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
