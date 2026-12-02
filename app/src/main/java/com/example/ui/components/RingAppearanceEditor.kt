package com.example.ui.components

import android.graphics.Color as AndroidColor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RingAppearance
import com.example.model.RingPresetColor
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.GlassBorderBottom
import com.example.ui.theme.GlassBorderTop
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.PureWhite
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RingAppearanceEditor(
    savedAppearance: RingAppearance,
    onAppearanceCommitted: (RingAppearance) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Keep snappy local state during slider / HSV dragging so UI responds at 60fps
    var draft by remember(savedAppearance) { mutableStateOf(savedAppearance) }
    var showCustomPicker by remember(savedAppearance.preset) {
        mutableStateOf(savedAppearance.preset == RingPresetColor.CUSTOM)
    }

    val ringColor = draft.resolvedColor

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        accentRim = ringColor,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = ringColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "RING APPEARANCE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                        ),
                        color = GlassTextMuted,
                    )
                }

                Box(
                    modifier = Modifier
                        .testTag("reset_ring_appearance_button")
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CharcoalElevated.copy(alpha = 0.8f))
                        .border(1.dp, GlassBorderTop, RoundedCornerShape(10.dp))
                        .clickable {
                            val reset = RingAppearance()
                            draft = reset
                            showCustomPicker = false
                            onAppearanceCommitted(reset)
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = "Reset ring defaults",
                            tint = GlassTextSecondary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlassTextSecondary,
                        )
                    }
                }
            }

            // Live Instant Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, GlassBorderBottom, RoundedCornerShape(18.dp))
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                LiveRingPreview(appearance = draft)
            }

            // Color Presets + Custom Color
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ring Color",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = GlassTextPrimary,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RingPresetColor.entries.forEach { preset ->
                        val isSelected = draft.preset == preset
                        val chipColor = if (preset == RingPresetColor.CUSTOM) {
                            Color(draft.customColorArgb.toInt())
                        } else {
                            preset.color
                        }

                        Row(
                            modifier = Modifier
                                .testTag("ring_preset_${preset.name.lowercase()}")
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) chipColor.copy(alpha = 0.2f)
                                    else CharcoalElevated.copy(alpha = 0.7f),
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) chipColor else GlassBorderTop,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable {
                                    val updated = draft.copy(preset = preset)
                                    draft = updated
                                    showCustomPicker = (preset == RingPresetColor.CUSTOM)
                                    onAppearanceCommitted(updated)
                                }
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(chipColor)
                                    .border(1.dp, PureWhite.copy(alpha = 0.55f), CircleShape),
                            )
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (isSelected) GlassTextPrimary else GlassTextSecondary,
                            )
                        }
                    }
                }
            }

            // Custom Interactive HSV Color Picker
            AnimatedVisibility(visible = showCustomPicker) {
                HsvColorPickerCard(
                    initialColor = Color(draft.customColorArgb.toInt()),
                    onColorPreview = { color ->
                        draft = draft.copy(
                            preset = RingPresetColor.CUSTOM,
                            customColorArgb = color.toArgb().toLong() and 0xFFFFFFFFL,
                        )
                    },
                    onColorCommit = { color ->
                        val updated = draft.copy(
                            preset = RingPresetColor.CUSTOM,
                            customColorArgb = color.toArgb().toLong() and 0xFFFFFFFFL,
                        )
                        draft = updated
                        onAppearanceCommitted(updated)
                    },
                )
            }

            // Ring Thickness Slider
            AppearanceSlider(
                label = "Ring Thickness",
                valueLabel = "${draft.thicknessDp.roundToInt()} dp",
                value = draft.thicknessDp,
                valueRange = 6f..24f,
                accentColor = ringColor,
                onValueChange = { draft = draft.copy(thicknessDp = it) },
                onValueChangeFinished = { onAppearanceCommitted(draft) },
                testTag = "ring_thickness_slider",
            )

            // Glow Intensity Slider
            AppearanceSlider(
                label = "Glow Intensity",
                valueLabel = "${(draft.glowIntensity * 100f).roundToInt()}%",
                value = draft.glowIntensity,
                valueRange = 0f..1f,
                accentColor = ringColor,
                onValueChange = { draft = draft.copy(glowIntensity = it) },
                onValueChangeFinished = { onAppearanceCommitted(draft) },
                testTag = "ring_glow_slider",
            )

            // Animation Speed Slider
            AppearanceSlider(
                label = "Animation Speed",
                valueLabel = String.format(Locale.getDefault(), "%.2fx", draft.animationSpeed),
                value = draft.animationSpeed,
                valueRange = 0.25f..2.0f,
                accentColor = ringColor,
                onValueChange = { draft = draft.copy(animationSpeed = it) },
                onValueChangeFinished = { onAppearanceCommitted(draft) },
                testTag = "ring_speed_slider",
            )

            // Background Ring Opacity Slider
            AppearanceSlider(
                label = "Background Ring Opacity",
                valueLabel = "${(draft.backgroundOpacity * 100f).roundToInt()}%",
                value = draft.backgroundOpacity,
                valueRange = 0.05f..0.60f,
                accentColor = ringColor,
                onValueChange = { draft = draft.copy(backgroundOpacity = it) },
                onValueChangeFinished = { onAppearanceCommitted(draft) },
                testTag = "ring_opacity_slider",
            )
        }
    }
}

@Composable
private fun LiveRingPreview(appearance: RingAppearance) {
    val speed = appearance.animationSpeed.coerceIn(0.25f, 2.0f)
    val cycleMs = (4000f / speed).toInt().coerceIn(1400, 16000)
    val transition = rememberInfiniteTransition(label = "ringPreviewLoop")
    val sweepFraction by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ringPreviewSweep",
    )

    val ringColor = appearance.resolvedColor
    val glow = appearance.glowIntensity.coerceIn(0f, 1f)
    val thicknessDp = appearance.thicknessDp.coerceIn(6f, 24f)
    val bgOpacity = appearance.backgroundOpacity.coerceIn(0.05f, 0.6f)

    Box(
        modifier = Modifier.size(152.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = (thicknessDp * 0.65f).dp.toPx()
            val inset = strokePx * 1.4f
            val ringRadius = (size.minDimension - inset * 2f) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            if (glow > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = 0.22f * glow),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = size.minDimension * 0.56f,
                    ),
                    radius = size.minDimension * 0.56f,
                    center = center,
                )
            }

            drawCircle(
                color = ringColor.copy(alpha = bgOpacity),
                radius = ringRadius,
                center = center,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            val sweepAngle = 360f * sweepFraction
            val topLeft = Offset(center.x - ringRadius, center.y - ringRadius)
            val arcSize = Size(ringRadius * 2f, ringRadius * 2f)

            if (glow > 0.02f) {
                drawArc(
                    color = ringColor.copy(alpha = 0.16f * glow),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 2f, cap = StrokeCap.Round),
                )
            }

            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to ringColor.copy(alpha = 0.78f),
                    1.0f to lerp(ringColor, PureWhite, 0.3f),
                    center = center,
                ),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            val tipRad = (-90.0 + sweepAngle.toDouble()) * (PI / 180.0)
            drawCircle(
                color = PureWhite.copy(alpha = 0.9f),
                radius = strokePx * 0.26f,
                center = Offset(
                    center.x + (ringRadius * cos(tipRad)).toFloat(),
                    center.y + (ringRadius * sin(tipRad)).toFloat(),
                ),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "07",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontFeatureSettings = "tnum",
                ),
                color = PureWhite,
            )
            Text(
                text = "DAYS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.sp,
                    letterSpacing = 1.6.sp,
                ),
                color = ringColor,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "08:32:45",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFeatureSettings = "tnum",
                ),
                color = GlassTextSecondary,
            )
        }
    }
}

@Composable
private fun AppearanceSlider(
    label: String,
    valueLabel: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    testTag: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = GlassTextPrimary,
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = accentColor,
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = PureWhite,
                activeTrackColor = accentColor,
                inactiveTrackColor = CharcoalElevated,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    }
}

@Composable
private fun HsvColorPickerCard(
    initialColor: Color,
    onColorPreview: (Color) -> Unit,
    onColorCommit: (Color) -> Unit,
) {
    val hsv = remember {
        FloatArray(3).also { AndroidColor.colorToHSV(initialColor.toArgb(), it) }
    }
    var hue by remember { mutableFloatStateOf(hsv[0]) }
    var saturation by remember { mutableFloatStateOf(hsv[1].coerceAtLeast(0.2f)) }
    var brightness by remember { mutableFloatStateOf(hsv[2].coerceAtLeast(0.4f)) }

    LaunchedEffect(initialColor) {
        val arr = FloatArray(3)
        AndroidColor.colorToHSV(initialColor.toArgb(), arr)
        // Sync only if externally reset/changed significantly
        if (kotlin.math.abs(arr[0] - hue) > 2f) {
            hue = arr[0]
            saturation = arr[1]
            brightness = arr[2]
        }
    }

    fun currentColor(): Color {
        val argb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness))
        return Color(argb)
    }

    val pureHueColor = remember(hue) {
        Color(AndroidColor.HSVToColor(floatArrayOf(hue, 1f, 1f)))
    }
    val selectedColor = remember(hue, saturation, brightness) { currentColor() }
    val hexString = remember(selectedColor) {
        String.format(Locale.US, "#%06X", 0xFFFFFF and selectedColor.toArgb())
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CharcoalElevated.copy(alpha = 0.65f))
            .border(1.dp, GlassBorderTop, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Custom Color Picker",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = GlassTextPrimary,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(selectedColor)
                        .border(1.dp, PureWhite, CircleShape),
                )
                Text(
                    text = hexString,
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = GlassTextSecondary,
                )
            }
        }

        // 2D Saturation / Brightness Canvas
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, GlassBorderBottom, RoundedCornerShape(12.dp))
                .testTag("custom_sv_color_box")
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        saturation = (offset.x / size.width).coerceIn(0f, 1f)
                        brightness = 1f - (offset.y / size.height).coerceIn(0f, 1f)
                        val c = currentColor()
                        onColorPreview(c)
                        onColorCommit(c)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = { onColorCommit(currentColor()) },
                        onDragCancel = { onColorCommit(currentColor()) },
                    ) { change, _ ->
                        change.consume()
                        saturation = (change.position.x / size.width).coerceIn(0f, 1f)
                        brightness = 1f - (change.position.y / size.height).coerceIn(0f, 1f)
                        onColorPreview(currentColor())
                    }
                },
        ) {
            drawRect(
                brush = Brush.horizontalGradient(listOf(PureWhite, pureHueColor)),
            )
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black)),
            )

            val cx = saturation * size.width
            val cy = (1f - brightness) * size.height
            drawCircle(
                color = PureWhite,
                radius = 9.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 2.5.dp.toPx()),
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.6f),
                radius = 10.dp.toPx(),
                center = Offset(cx, cy),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        // Hue Spectrum Bar
        val hueSpectrum = remember {
            listOf(
                Color.Red,
                Color.Yellow,
                Color.Green,
                Color.Cyan,
                Color.Blue,
                Color.Magenta,
                Color.Red,
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, GlassBorderBottom, RoundedCornerShape(14.dp))
                .testTag("custom_hue_bar")
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        hue = ((offset.x / size.width).coerceIn(0f, 1f)) * 360f
                        val c = currentColor()
                        onColorPreview(c)
                        onColorCommit(c)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = { onColorCommit(currentColor()) },
                        onDragCancel = { onColorCommit(currentColor()) },
                    ) { change, _ ->
                        change.consume()
                        hue = ((change.position.x / size.width).coerceIn(0f, 1f)) * 360f
                        onColorPreview(currentColor())
                    }
                },
        ) {
            drawRoundRect(
                brush = Brush.horizontalGradient(hueSpectrum),
                cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
            )
            val hx = (hue / 360f).coerceIn(0f, 1f) * size.width
            drawCircle(
                color = PureWhite,
                radius = 11.dp.toPx(),
                center = Offset(hx, size.height / 2f),
                style = Stroke(width = 3.dp.toPx()),
            )
        }
    }
}
