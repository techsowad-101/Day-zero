package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LiquidGlassColorScheme = darkColorScheme(
    primary = GlassCyan,
    onPrimary = LiquidDarkBackground,
    primaryContainer = LiquidCardSurfaceElevated,
    onPrimaryContainer = GlassCyan,
    secondary = GlassSilver,
    onSecondary = LiquidDarkBackground,
    secondaryContainer = LiquidCardSurfaceElevated,
    onSecondaryContainer = GlassSilver,
    tertiary = GlassGold,
    onTertiary = LiquidDarkBackground,
    tertiaryContainer = LiquidCardSurfaceElevated,
    onTertiaryContainer = GlassGold,
    background = LiquidDarkBackground,
    onBackground = PureWhite,
    surface = LiquidCardSurface,
    onSurface = PureWhite,
    surfaceVariant = LiquidCardSurfaceElevated,
    onSurfaceVariant = TextMutedGray,
    outline = LiquidBorder,
    outlineVariant = LiquidBorderHighlight,
    error = GlassRed,
    onError = PureWhite,
)

private val LiquidGlassShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(38.dp),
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
