package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.RingAppearance
import com.example.model.Streak
import com.example.model.calculateCycleDuration
import com.example.ui.theme.AccentRed
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.GlassBorderBottom
import com.example.ui.theme.GlassBorderTop
import com.example.ui.theme.GlassFillBottom
import com.example.ui.theme.GlassFillElevatedBottom
import com.example.ui.theme.GlassFillElevatedTop
import com.example.ui.theme.GlassFillTop
import com.example.ui.theme.GlassSurfaceSolid
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiquidGlassBackground(
    accentColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBg),
    ) {
        // Subtle ambient lighting behind UI (lightweight radial gradients, no expensive blur)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.14f),
                        accentColor.copy(alpha = 0.04f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.36f),
                    radius = size.minDimension * 0.75f,
                ),
                radius = size.minDimension * 0.75f,
                center = Offset(size.width * 0.5f, size.height * 0.36f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.05f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.12f),
                    radius = size.minDimension * 0.55f,
                ),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.18f, size.height * 0.12f),
            )
        }
        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 22.dp,
    accentRim: Color? = null,
    elevated: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMedium),
        label = "glassCardScale",
    )

    val topBorder = if (accentRim != null) {
        lerp(GlassBorderTop, accentRim.copy(alpha = 0.65f), 0.5f)
    } else {
        GlassBorderTop
    }
    val bottomBorder = if (accentRim != null) {
        accentRim.copy(alpha = 0.18f)
    } else {
        GlassBorderBottom
    }

    val fillTop = if (elevated) GlassFillElevatedTop else GlassFillTop
    val fillBottom = if (elevated) GlassFillElevatedBottom else GlassFillBottom

    val baseModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .background(GlassSurfaceSolid.copy(alpha = 0.82f))
        .background(
            Brush.verticalGradient(
                colors = listOf(fillTop, fillBottom),
            ),
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(topBorder, bottomBorder),
            ),
            shape = shape,
        )

    val clickableModifier = if (onClick != null) {
        baseModifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
    } else {
        baseModifier
    }

    Box(modifier = clickableModifier, content = content)
}

@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentColor: Color = PureWhite,
    filled: Boolean = false,
    enabled: Boolean = true,
    testTag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "glassButtonScale",
    )

    val shape = RoundedCornerShape(16.dp)
    val contentColor = if (filled) ObsidianBg else accentColor
    val bgBrush = if (filled) {
        Brush.verticalGradient(
            colors = listOf(
                lerp(accentColor, PureWhite, 0.18f),
                accentColor,
            ),
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.18f),
                accentColor.copy(alpha = 0.08f),
            ),
        )
    }

    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            if (filled) PureWhite.copy(alpha = 0.6f) else accentColor.copy(alpha = 0.55f),
            if (filled) accentColor.copy(alpha = 0.4f) else accentColor.copy(alpha = 0.18f),
        ),
    )

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.5f
            }
            .heightIn(min = 50.dp)
            .clip(shape)
            .background(if (filled) Color.Transparent else GlassSurfaceSolid.copy(alpha = 0.75f))
            .background(bgBrush)
            .border(1.dp, borderBrush, shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                ),
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun LiquidGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = GlassTextPrimary,
    accentRim: Color? = null,
    testTag: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
        label = "glassIconScale",
    )
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(GlassSurfaceSolid.copy(alpha = 0.78f))
            .background(Brush.verticalGradient(listOf(GlassFillElevatedTop, GlassFillBottom)))
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(
                        accentRim?.copy(alpha = 0.55f) ?: GlassBorderTop,
                        GlassBorderBottom,
                    ),
                ),
                shape = shape,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

/**
 * Isolated live stopwatch & 24-hour circular glass timer.
 * Owns its own 1-second ticker so parent screens do not recompose every second.
 */
@Composable
fun LiquidGlassCircularTimer(
    startedAtMillis: Long,
    showSeconds: Boolean,
    ringAppearance: RingAppearance,
    modifier: Modifier = Modifier,
) {
    var nowMillis by remember(startedAtMillis) { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(startedAtMillis) {
        while (true) {
            val current = System.currentTimeMillis()
            nowMillis = current
            // Align closely to next whole second so live seconds tick crisply
            val remainder = current % 1000L
            delay((1000L - remainder).coerceIn(250L, 1000L))
        }
    }

    val cycle = remember(startedAtMillis, nowMillis) {
        calculateCycleDuration(startedAtMillis, nowMillis)
    }

    val ringColor = ringAppearance.resolvedColor
    val glowIntensity = ringAppearance.glowIntensity.coerceIn(0f, 1f)
    val thicknessDp = ringAppearance.thicknessDp.coerceIn(6f, 24f)
    val speed = ringAppearance.animationSpeed.coerceIn(0.25f, 2.0f)
    val bgOpacity = ringAppearance.backgroundOpacity.coerceIn(0.05f, 0.6f)

    // Smooth 24-hour progress animation with clean rollover (never spins backwards at midnight)
    val animatedProgress = remember(startedAtMillis) { Animatable(cycle.cycleProgress) }
    LaunchedEffect(cycle.cycleProgress, speed) {
        val target = cycle.cycleProgress
        if (target < animatedProgress.value - 0.5f) {
            // 24-hour cycle rollover completed: snap cleanly to start of new 24h cycle
            animatedProgress.snapTo(0f)
        }
        val durationMs = (500f / speed).toInt().coerceIn(180, 1800)
        animatedProgress.animateTo(
            targetValue = target,
            animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
        )
    }

    Box(
        modifier = modifier.size(276.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = thicknessDp.dp.toPx()
            val inset = strokePx * 1.4f
            val ringRadius = (size.minDimension - inset * 2f) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Ambient soft radial glow behind the ring
            if (glowIntensity > 0.01f) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ringColor.copy(alpha = 0.22f * glowIntensity),
                            ringColor.copy(alpha = 0.06f * glowIntensity),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = size.minDimension * 0.55f,
                    ),
                    radius = size.minDimension * 0.55f,
                    center = center,
                )
            }

            // Inner frosted glass disc
            val innerDiscRadius = (ringRadius - strokePx * 0.65f).coerceAtLeast(10f)
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.09f),
                        Color(0xFF101218).copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.03f),
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height),
                ),
                radius = innerDiscRadius,
                center = center,
            )
            // Specular inner rim highlight
            drawCircle(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        Color.White.copy(alpha = 0.05f),
                    ),
                ),
                radius = innerDiscRadius,
                center = center,
                style = Stroke(width = 1.dp.toPx()),
            )

            // Background 24-hour track ring
            drawCircle(
                color = ringColor.copy(alpha = bgOpacity),
                radius = ringRadius,
                center = center,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = ringRadius,
                center = center,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            val sweepAngle = (360f * animatedProgress.value).coerceIn(0.8f, 360f)
            val topLeft = Offset(center.x - ringRadius, center.y - ringRadius)
            val arcSize = androidx.compose.ui.geometry.Size(ringRadius * 2f, ringRadius * 2f)

            // Lightweight layered glow arcs (60fps-friendly, no BlurMaskFilter)
            if (glowIntensity > 0.02f) {
                drawArc(
                    color = ringColor.copy(alpha = 0.12f * glowIntensity),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 2.15f, cap = StrokeCap.Round),
                )
                drawArc(
                    color = ringColor.copy(alpha = 0.24f * glowIntensity),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 1.45f, cap = StrokeCap.Round),
                )
            }

            // Primary luminous progress arc
            drawArc(
                brush = Brush.sweepGradient(
                    0.0f to ringColor.copy(alpha = 0.78f),
                    0.5f to ringColor,
                    1.0f to lerp(ringColor, PureWhite, 0.32f),
                    center = center,
                ),
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )

            // Luminous leading tip highlight dot
            val tipAngleRad = (-90.0 + sweepAngle.toDouble()) * (PI / 180.0)
            val tipX = center.x + (ringRadius * cos(tipAngleRad)).toFloat()
            val tipY = center.y + (ringRadius * sin(tipAngleRad)).toFloat()
            drawCircle(
                color = PureWhite.copy(alpha = 0.9f),
                radius = strokePx * 0.26f,
                center = Offset(tipX, tipY),
            )
        }

        // Inside Circle: Days + Live HH:MM:SS
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 24.dp),
        ) {
            val formattedDays = String.format(Locale.getDefault(), "%02d", cycle.totalDays)
            AnimatedContent(
                targetState = formattedDays,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                },
                label = "dayCountFade",
            ) { dayText ->
                Text(
                    text = dayText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 58.sp,
                        lineHeight = 60.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFeatureSettings = "tnum",
                        letterSpacing = (-1.5).sp,
                    ),
                    color = PureWhite,
                )
            }

            Text(
                text = if (cycle.totalDays == 1L) "DAY" else "DAYS",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.2.sp,
                ),
                color = ringColor,
            )

            Spacer(modifier = Modifier.height(14.dp))

            val timeString = if (showSeconds) {
                String.format(
                    Locale.getDefault(),
                    "%02d:%02d:%02d",
                    cycle.hours,
                    cycle.minutes,
                    cycle.seconds,
                )
            } else {
                String.format(
                    Locale.getDefault(),
                    "%02d:%02d",
                    cycle.hours,
                    cycle.minutes,
                )
            }

            Text(
                text = timeString,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                    letterSpacing = 1.2.sp,
                ),
                color = GlassTextPrimary,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = if (showSeconds) "HOUR:MIN:SEC" else "HOUR:MIN",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = GlassTextMuted,
            )
        }
    }
}

enum class BottomNavTab { HOME, HISTORY, SETTINGS }

@Composable
fun LiquidGlassBottomBar(
    selectedTab: BottomNavTab,
    accentColor: Color,
    onSelectHome: () -> Unit,
    onSelectHistory: () -> Unit,
    onSelectSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxWidth(),
            cornerRadius = 26.dp,
            elevated = true,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomBarPill(
                    icon = Icons.Outlined.Home,
                    label = "Home",
                    selected = selectedTab == BottomNavTab.HOME,
                    accentColor = accentColor,
                    onClick = onSelectHome,
                    testTag = "nav_home",
                    modifier = Modifier.weight(1f),
                )
                BottomBarPill(
                    icon = Icons.Outlined.History,
                    label = "History",
                    selected = selectedTab == BottomNavTab.HISTORY,
                    accentColor = accentColor,
                    onClick = onSelectHistory,
                    testTag = "nav_history",
                    modifier = Modifier.weight(1f),
                )
                BottomBarPill(
                    icon = Icons.Outlined.Settings,
                    label = "Settings",
                    selected = selectedTab == BottomNavTab.SETTINGS,
                    accentColor = accentColor,
                    onClick = onSelectSettings,
                    testTag = "nav_settings",
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BottomBarPill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(20.dp)
    val contentColor = if (selected) accentColor else GlassTextMuted
    Box(
        modifier = modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .clip(shape)
            .then(
                if (selected) {
                    Modifier
                        .background(accentColor.copy(alpha = 0.16f))
                        .border(1.dp, accentColor.copy(alpha = 0.35f), shape)
                } else {
                    Modifier
                },
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 11.sp,
                ),
                color = contentColor,
            )
        }
    }
}

@Composable
fun LiquidGlassBreakStreakDialog(
    streak: Streak,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirmBreak: (String?) -> Unit,
) {
    var note by remember { mutableStateOf("") }
    val achievedDays = remember(streak.startedAtMillis) {
        (System.currentTimeMillis() - streak.startedAtMillis).coerceAtLeast(0L) / 86_400_000L
    }

    Dialog(
        onDismissRequest = { if (!isMutating) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            cornerRadius = 26.dp,
            accentRim = AccentRed,
            elevated = true,
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(AccentRed.copy(alpha = 0.16f))
                        .border(1.dp, AccentRed.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = AccentRed,
                        modifier = Modifier.size(26.dp),
                    )
                }

                Text(
                    text = "Break \"${streak.title}\"?",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = GlassTextPrimary,
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = "Your $achievedDays-day progress will be logged to Streak History and the timer will restart from zero.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GlassTextSecondary,
                    textAlign = TextAlign.Center,
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 160) note = it },
                    label = { Text("Reason or reflection (optional)") },
                    placeholder = { Text("What triggered this reset?", color = GlassTextMuted) },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentRed.copy(alpha = 0.7f),
                        unfocusedBorderColor = GlassBorderTop,
                        focusedContainerColor = CharcoalElevated.copy(alpha = 0.8f),
                        unfocusedContainerColor = CharcoalElevated.copy(alpha = 0.6f),
                        focusedTextColor = GlassTextPrimary,
                        unfocusedTextColor = GlassTextPrimary,
                        focusedLabelColor = AccentRed,
                        unfocusedLabelColor = GlassTextMuted,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("break_streak_note_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LiquidGlassButton(
                        text = "KEEP GOING",
                        onClick = onDismiss,
                        enabled = !isMutating,
                        accentColor = GlassTextPrimary,
                        testTag = "break_dialog_cancel_button",
                        modifier = Modifier.weight(1f),
                    )
                    LiquidGlassButton(
                        text = if (isMutating) "SAVING..." else "BREAK",
                        onClick = { onConfirmBreak(note.trim().ifEmpty { null }) },
                        enabled = !isMutating,
                        accentColor = AccentRed,
                        filled = true,
                        testTag = "break_dialog_confirm_button",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
