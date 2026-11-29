package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NeoBrutalColorScheme = lightColorScheme(
    primary = BrightYellow,
    onPrimary = InkBlack,
    primaryContainer = SoftYellow,
    onPrimaryContainer = InkBlack,
    secondary = HotPink,
    onSecondary = InkBlack,
    secondaryContainer = SoftPink,
    onSecondaryContainer = InkBlack,
    tertiary = LimeGreen,
    onTertiary = InkBlack,
    tertiaryContainer = ElectricBlue,
    onTertiaryContainer = InkBlack,
    background = CreamBackground,
    onBackground = InkBlack,
    surface = CardSurface,
    onSurface = InkBlack,
    surfaceVariant = WarmSand,
    onSurfaceVariant = MutedInk,
    outline = InkBlack,
    outlineVariant = InkBlack,
    error = AlertRed,
    onError = CardSurface,
)

private val NeoBrutalShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun StreakUpTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = NeoBrutalColorScheme,
        typography = StreakTypography,
        shapes = NeoBrutalShapes,
        content = content,
    )
}
