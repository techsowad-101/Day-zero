package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ReferenceColorScheme = darkColorScheme(
    primary = GreenRing,
    onPrimary = PureBlack,
    primaryContainer = DarkCardElevated,
    onPrimaryContainer = GreenRing,
    secondary = PureWhite,
    onSecondary = PureBlack,
    secondaryContainer = DarkCardElevated,
    onSecondaryContainer = PureWhite,
    tertiary = AccentGold,
    onTertiary = PureBlack,
    tertiaryContainer = DarkCardElevated,
    onTertiaryContainer = AccentGold,
    background = PureBlack,
    onBackground = PureWhite,
    surface = DarkCard,
    onSurface = PureWhite,
    surfaceVariant = DarkCardElevated,
    onSurfaceVariant = TextMuted,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = AccentRed,
    onError = PureWhite,
)

private val ReferenceShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun StreakUpTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ReferenceColorScheme,
        typography = StreakTypography,
        shapes = ReferenceShapes,
        content = content,
    )
}
