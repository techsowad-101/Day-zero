package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.Streak
import com.example.model.computeDurationBreakdown
import com.example.ui.theme.BrightYellow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SoftPurple
import com.example.ui.theme.WarmSand
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val BorderWidth = 2.5.dp

@Composable
fun NeoBrutalSurface(
    modifier: Modifier = Modifier,
    backgroundColor: Color = CardSurface,
    cornerRadius: Dp = 18.dp,
    shadowOffset: Dp = 4.dp,
    borderWidth: Dp = BorderWidth,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && onClick != null) shadowOffset * 0.75f else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "neoPressOffset",
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        // Hard solid black offset shadow (zero blur)
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(InkBlack, shape)
        )

        val clickableModifier = if (onClick != null) {
            Modifier
                .clip(shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
        } else {
            Modifier.clip(shape)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = pressOffset, y = pressOffset)
                .background(backgroundColor, shape)
                .border(borderWidth, InkBlack, shape)
                .then(clickableModifier),
            content = content,
        )
    }
}

@Composable
fun NeoBrutalIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = CardSurface,
    iconTint: Color = InkBlack,
    size: Dp = 48.dp,
    shadowOffset: Dp = 3.5.dp,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) shadowOffset * 0.75f else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "iconPressOffset",
    )
    val shape = RoundedCornerShape(13.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .offset(x = shadowOffset, y = shadowOffset)
                .background(InkBlack, shape)
        )
        Box(
            modifier = Modifier
                .size(size)
                .offset(x = pressOffset, y = pressOffset)
                .clip(shape)
                .background(containerColor, shape)
                .border(BorderWidth, InkBlack, shape)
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
                tint = iconTint,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
fun NeoBrutalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = BrightYellow,
    contentColor: Color = InkBlack,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    shadowOffset: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) shadowOffset * 0.75f else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "btnPressOffset",
    )
    val shape = RoundedCornerShape(14.dp)
    val fillColor = if (enabled) containerColor else WarmSand

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .padding(end = shadowOffset, bottom = shadowOffset)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(InkBlack, shape)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset(x = pressOffset, y = pressOffset)
                .clip(shape)
                .background(fillColor, shape)
                .border(BorderWidth, InkBlack, shape)
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
                .padding(contentPadding),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp,
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun NeoBrutalFolderCard(
    streak: Streak,
    nowMillis: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shadowOffset = 4.dp
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) shadowOffset * 0.75f else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "folderCardPress",
    )

    val breakdown = remember(streak.startedAtMillis, nowMillis / 60_000L) {
        computeDurationBreakdown(streak.startedAtMillis, nowMillis)
    }
    val dateLabel = remember(streak.startedAtMillis) {
        formatShortDate(streak.startedAtMillis)
    }
    val accentColor = streak.streakColor.accent
    val cardShape = RoundedCornerShape(16.dp)
    val tabShape = RoundedCornerShape(topStart = 9.dp, topEnd = 9.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .offset(x = pressOffset, y = pressOffset)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
    ) {
        // Folder tab sticking out on top-left (direct reference to "My Collections" cards)
        Box(
            modifier = Modifier
                .padding(start = 12.dp)
                .width(64.dp)
                .height(12.dp)
                .background(accentColor, tabShape)
                .border(BorderWidth, InkBlack, tabShape)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-2).dp)
                .padding(end = shadowOffset, bottom = shadowOffset)
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = shadowOffset, y = shadowOffset)
                    .background(InkBlack, cardShape)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(cardShape)
                    .background(CardSurface, cardShape)
                    .border(BorderWidth, InkBlack, cardShape)
                    .padding(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(accentColor, RoundedCornerShape(11.dp))
                            .border(2.dp, InkBlack, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = streak.streakIcon.vector,
                            contentDescription = streak.title,
                            tint = InkBlack,
                            modifier = Modifier.size(22.dp),
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${breakdown.days} ${if (breakdown.days == 1L) "day" else "days"}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MutedInk,
                        )
                        if (streak.featured) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(BrightYellow, RoundedCornerShape(6.dp))
                                    .border(1.5.dp, InkBlack, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = InkBlack,
                                )
                            }
                        } else if (breakdown.days == 0L) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .background(HotPink, RoundedCornerShape(6.dp))
                                    .border(1.5.dp, InkBlack, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = "NEW",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = InkBlack,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = streak.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = InkBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Started $dateLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun NeoBrutalSegmentedProgress(
    currentDays: Long,
    milestoneDays: Long,
    modifier: Modifier = Modifier,
) {
    val safeMilestone = milestoneDays.coerceAtLeast(1L)
    val fraction = (currentDays.toFloat() / safeMilestone.toFloat()).coerceIn(0f, 1f)
    val percent = (fraction * 100f).toInt()
    val totalSegments = 10
    val filledSegments = (fraction * totalSegments).toInt().coerceIn(0, totalSegments)
    val segmentColors = listOf(
        ElectricBlue,
        ElectricBlue,
        LimeGreen,
        LimeGreen,
        BrightYellow,
        BrightYellow,
        HotPink,
        HotPink,
        SoftPurple,
        SoftPurple,
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "MILESTONE PROGRESS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = MutedInk,
            )
            Text(
                text = "$currentDays / $safeMilestone DAYS ($percent%)",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = InkBlack,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CreamBackground)
                .border(2.dp, InkBlack, RoundedCornerShape(8.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            for (index in 0 until totalSegments) {
                val isFilled = index < filledSegments || (currentDays > 0 && index == 0)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (isFilled) segmentColors[index] else WarmSand)
                        .then(
                            if (isFilled) Modifier.border(1.dp, InkBlack, RoundedCornerShape(4.dp))
                            else Modifier
                        )
                )
            }
        }
    }
}

@Composable
fun RestartStreakDialog(
    streak: Streak,
    isMutating: Boolean,
    onDismiss: () -> Unit,
    onConfirmRestart: (String?) -> Unit,
) {
    var note by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        NeoBrutalSurface(
            backgroundColor = CardSurface,
            cornerRadius = 20.dp,
            shadowOffset = 5.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Surface(
                    color = HotPink,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(2.dp, InkBlack),
                ) {
                    Text(
                        text = "RESTART STREAK",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkBlack,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Reset \"${streak.title}\" back to Day 000?",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkBlack,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Your current progress will be saved to Streak History before resetting the timer.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk,
                )
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { if (it.length <= 200) note = it },
                    label = { Text("Reflection note (optional)") },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = InkBlack,
                        unfocusedBorderColor = InkBlack,
                        focusedContainerColor = CreamBackground,
                        unfocusedContainerColor = CreamBackground,
                        focusedTextColor = InkBlack,
                        unfocusedTextColor = InkBlack,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("restart_note_input"),
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NeoBrutalButton(
                        text = "CANCEL",
                        onClick = onDismiss,
                        containerColor = CreamBackground,
                        enabled = !isMutating,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cancel_restart_button"),
                    )
                    NeoBrutalButton(
                        text = "RESTART",
                        onClick = { onConfirmRestart(note) },
                        containerColor = HotPink,
                        enabled = !isMutating,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_restart_button"),
                    )
                }
            }
        }
    }
}

fun formatShortDate(millis: Long): String {
    val formatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}
