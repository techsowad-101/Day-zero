package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Menu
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
import com.example.model.UiState
import com.example.ui.StreakViewModel
import com.example.ui.components.RankSidebar
import com.example.ui.theme.AccentRed
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardElevated
import com.example.ui.theme.GreenRing
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewStreakScreen(
    viewModel: StreakViewModel,
    onNavigateHome: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateSettings: () -> Unit,
    onBack: () -> Unit,
) {
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val streaksState by viewModel.streaksState.collectAsStateWithLifecycle()

    var title by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(StreakColor.CYAN) }
    var selectedIcon by remember { mutableStateOf(StreakIcon.STAR) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var isSidebarOpen by remember { mutableStateOf(false) }

    val historyEntries = (historyState as? UiState.Success)?.data.orEmpty()
    val activeStreaks = (streaksState as? UiState.Success)?.data.orEmpty()
    val bestDays = maxOf(
        historyEntries.maxOfOrNull { it.daysAchieved } ?: 0L,
        activeStreaks.maxOfOrNull { (System.currentTimeMillis() - it.startedAtMillis) / 86_400_000L } ?: 0L
    )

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
        containerColor = PureBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkCard)
                                .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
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

                    IconButton(
                        onClick = { isSidebarOpen = true },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkCard)
                            .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                    ) {
                        Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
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
                                .clip(RoundedCornerShape(18.dp))
                                .background(DarkCard)
                                .border(1.dp, DarkBorder, RoundedCornerShape(18.dp))
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "STREAK TITLE",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextMuted,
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
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GreenRing,
                                    unfocusedBorderColor = DarkBorder,
                                    focusedContainerColor = DarkCardElevated,
                                    unfocusedContainerColor = DarkCardElevated,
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
                                    color = AccentRed,
                                )
                            }
                        }
                    }

                    item {
                        // Color Theme Picker
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(DarkCard)
                                .border(1.dp, DarkBorder, RoundedCornerShape(18.dp))
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = "ACCENT COLOR",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextMuted,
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
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(color.accent)
                                            .border(
                                                width = if (selected) 2.dp else 1.dp,
                                                color = if (selected) PureWhite else DarkBorder,
                                                shape = RoundedCornerShape(12.dp),
                                            )
                                            .clickable { selectedColor = color }
                                            .testTag("color_option_${color.name}"),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Outlined.Check,
                                                contentDescription = "${color.label} selected",
                                                tint = PureBlack,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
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
                                .clip(RoundedCornerShape(18.dp))
                                .background(DarkCard)
                                .border(1.dp, DarkBorder, RoundedCornerShape(18.dp))
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = "STARTING POINT (OLD START DATE)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextMuted,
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
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) GreenRing else DarkCardElevated)
                                            .border(
                                                width = 1.dp,
                                                color = if (selected) GreenRing else DarkBorder,
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .clickable { selectedStartedAt = millis }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                            .testTag("start_option_${label.lowercase().replace(" ", "_")}"),
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) PureBlack else PureWhite,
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
                            colors = ButtonDefaults.buttonColors(containerColor = GreenRing),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("create_streak_submit_button"),
                        ) {
                            Text(
                                text = if (isMutating) "STARTING..." else "START JOURNEY",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = PureBlack,
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            RankSidebar(
                isOpen = isSidebarOpen,
                currentBestDays = bestDays,
                onClose = { isSidebarOpen = false },
                onNavigateHome = onNavigateHome,
                onNavigateNewStreak = {},
                onNavigateHistory = onNavigateHistory,
                onNavigateSettings = onNavigateSettings,
            )
        }
    }
}
