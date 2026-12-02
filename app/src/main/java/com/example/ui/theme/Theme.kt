package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LiquidGlassColorScheme = darkColorScheme(
    primary = RingGreen,
    onPrimary = ObsidianBg,
    primaryContainer = CharcoalElevated,
    onPrimaryContainer = RingGreen,
    secondary = PureWhite,
    onSecondary = ObsidianBg,
    secondaryContainer = CharcoalElevated,
    onSecondaryContainer = GlassTextPrimary,
    tertiary = AccentGold,
    onTertiary = ObsidianBg,
    tertiaryContainer = CharcoalElevated,
    onTertiaryContainer = AccentGold,
    background = ObsidianBg,
    onBackground = GlassTextPrimary,
    surface = GlassSurfaceSolid,
    onSurface = GlassTextPrimary,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = GlassTextMuted,
    outline = GlassBorderTop,
    outlineVariant = GlassBorderBottom,
    error = AccentRed,
    onError = PureWhite,
)

private val LiquidGlassShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun StreakUpTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = LiquidGlassColorScheme,
        typography = StreakTypography,
        shapes = LiquidGlassShapes,
        content = content,
    )
}
