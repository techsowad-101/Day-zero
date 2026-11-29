package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.StreakColor
import com.example.model.StreakIcon
import com.example.ui.StreakViewModel
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSubtle
import com.example.ui.theme.WarmGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewStreakScreen(
    viewModel: StreakViewModel,
    onBack: () -> Unit,
) {
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(StreakColor.BLUE) }
    var selectedIcon by remember { mutableStateOf(StreakIcon.STAR) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val nowMillis = remember { System.currentTimeMillis() }
    var selectedStartedAt by remember { mutableLongStateOf(nowMillis) }

    val startOptions = listOf(
        "Right Now" to nowMillis,
        "Yesterday" to (nowMillis - 24 * 3600 * 1000L),
        "3 Days Ago" to (nowMillis - 3 * 24 * 3600 * 1000L),
        "1 Week Ago" to (nowMillis - 7 * 24 * 3600 * 1000L),
        "1 Month Ago" to (nowMillis - 30L * 24 * 3600 * 1000L),
    )

    val milestoneDays = 30L

    Scaffold(
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp))
                        .testTag("new_streak_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = PureWhite, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = "NEW STREAK",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = PureWhite,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                item {
                    // Streak Name Input
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(DarkSurface)
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "STREAK TITLE",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextSubtle,
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                if (it.length <= 50) {
                                    title = it
                                    validationError = null
                                }
                            },
                            placeholder = { Text("e.g., Daily Discipline, No Sugar", color = TextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedContainerColor = DarkSurfaceVariant,
                                unfocusedContainerColor = DarkSurfaceVariant,
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("streak_name_input"),
                        )
                        if (validationError != null) {
                            Text(
                                text = validationError!!,
                                style = MaterialTheme.typography.labelMedium,
                                color = AlertRed,
                            )
                        }
                    }
                }

                item {
                    // Color Theme Picker
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(DarkSurface)
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "ACCENT COLOR",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextSubtle,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            StreakColor.entries.forEach { color ->
                                val selected = color == selectedColor
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(color.accent)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) PureWhite else DarkCardBorder,
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .clickable { selectedColor = color }
                                        .testTag("color_option_${color.name}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "${color.label} selected",
                                            tint = DarkBackground,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    // Custom Icon Picker
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(DarkSurface)
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "STREAK ICON",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextSubtle,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StreakIcon.entries.forEach { icon ->
                                val selected = icon == selectedIcon
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) DarkSurfaceVariant else DarkBackground)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) NeonCyan else DarkCardBorder,
                                            shape = RoundedCornerShape(14.dp),
                                        )
                                        .clickable { selectedIcon = icon }
                                        .testTag("icon_option_${icon.name}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = icon.vector,
                                        contentDescription = icon.label,
                                        tint = if (selected) NeonCyan else PureWhite,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    // Starting Point (Old Start Date)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(DarkSurface)
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(20.dp))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = "STARTING POINT",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextSubtle,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            startOptions.forEach { (label, millis) ->
                                val selected = millis == selectedStartedAt
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) NeonCyan else DarkSurfaceVariant)
                                        .border(
                                            width = 1.dp,
                                            color = if (selected) NeonCyan else DarkCardBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { selectedStartedAt = millis }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("start_option_${label.lowercase().replace(" ", "_")}"),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) DarkBackground else PureWhite,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            val trimmed = title.trim()
                            if (trimmed.isEmpty()) {
                                validationError = "Please enter a streak title."
                            } else {
                                viewModel.createStreak(
                                    title = trimmed,
                                    color = selectedColor,
                                    icon = selectedIcon,
                                    milestoneDays = milestoneDays,
                                    startedAtMillis = selectedStartedAt,
                                    onSuccess = onBack,
                                )
                            }
                        },
                        enabled = !isMutating,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("create_streak_submit_button"),
                    ) {
                        Text(
                            text = if (isMutating) "STARTING..." else "START JOURNEY",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                            color = DarkBackground,
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
