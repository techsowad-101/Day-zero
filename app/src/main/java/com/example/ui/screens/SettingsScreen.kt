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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.UiState
import com.example.ui.StreakViewModel
import com.example.ui.components.RankSidebar
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardElevated
import com.example.ui.theme.GreenRing
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: StreakViewModel,
    onNavigateHome: () -> Unit,
    onNavigateNewStreak: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateSettings: () -> Unit,
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val streaksState by viewModel.streaksState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val showSeconds = profile?.showSeconds ?: true
    val defaultMilestone = profile?.defaultMilestoneDays ?: 30L
    val milestoneOptions = listOf(7L, 21L, 30L, 60L, 100L)
    var isSidebarOpen by remember { mutableStateOf(false) }

    val historyEntries = (historyState as? UiState.Success)?.data.orEmpty()
    val activeStreaks = (streaksState as? UiState.Success)?.data.orEmpty()
    val bestDays = maxOf(
        historyEntries.maxOfOrNull { it.daysAchieved } ?: 0L,
        activeStreaks.maxOfOrNull { (System.currentTimeMillis() - it.startedAtMillis) / 86_400_000L } ?: 0L
    )

    Scaffold(
        containerColor = PureBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                containerColor = PureBlack,
                tonalElevation = 0.dp,
                modifier = Modifier.border(1.dp, DarkBorder)
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateHome,
                    icon = { Icon(Icons.Outlined.Menu, contentDescription = "Menu") },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenRing,
                        unselectedIconColor = TextMuted,
                        selectedTextColor = GreenRing,
                        unselectedTextColor = TextMuted,
                        indicatorColor = DarkCardElevated,
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateHistory,
                    icon = { Icon(Icons.Outlined.History, contentDescription = "History") },
                    label = { Text("History") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenRing,
                        unselectedIconColor = TextMuted,
                        selectedTextColor = GreenRing,
                        unselectedTextColor = TextMuted,
                        indicatorColor = DarkCardElevated,
                    )
                )
                NavigationBarItem(
                    selected = true,
                    onClick = onNavigateSettings,
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GreenRing,
                        unselectedIconColor = TextMuted,
                        selectedTextColor = GreenRing,
                        unselectedTextColor = TextMuted,
                        indicatorColor = DarkCardElevated,
                    )
                )
            }
        }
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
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
                    Text(
                        text = "SETTINGS",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = PureWhite,
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        // Preferences Card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(DarkCard)
                                .border(1.dp, DarkBorder, RoundedCornerShape(18.dp))
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Text(
                                text = "PREFERENCES",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextMuted,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Show Seconds Counter",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite,
                                    )
                                    Text(
                                        text = "Update live stopwatch every second",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                    )
                                }
                                Switch(
                                    checked = showSeconds,
                                    onCheckedChange = { checked ->
                                        viewModel.updatePreferences(checked, defaultMilestone)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureBlack,
                                        checkedTrackColor = GreenRing,
                                        uncheckedThumbColor = PureWhite,
                                        uncheckedTrackColor = DarkCardElevated,
                                    ),
                                    modifier = Modifier.testTag("show_seconds_switch"),
                                )
                            }
                        }
                    }

                    item {
                        // Default Milestone Card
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
                                text = "DEFAULT MILESTONE GOAL",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextMuted,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                milestoneOptions.forEach { days ->
                                    val selected = days == defaultMilestone
                                    Box(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) GreenRing else DarkCardElevated)
                                            .border(
                                                width = 1.dp,
                                                color = if (selected) GreenRing else DarkBorder,
                                                shape = RoundedCornerShape(10.dp),
                                            )
                                            .clickable { viewModel.updatePreferences(showSeconds, days) }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                            .testTag("default_milestone_$days"),
                                    ) {
                                        Text(
                                            text = "$days DAYS",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) PureBlack else PureWhite,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        // Starter Streaks Card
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
                                text = "STARTER DATA",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextMuted,
                            )
                            Text(
                                text = "Restore default sample streaks if you need inspiration.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                            )
                            Button(
                                onClick = { viewModel.restoreStarterStreaks() },
                                enabled = !isMutating,
                                colors = ButtonDefaults.buttonColors(containerColor = DarkCardElevated),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("restore_starters_button"),
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(8.dp))
                                Text("RESTORE STARTER STREAKS", color = PureWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            RankSidebar(
                isOpen = isSidebarOpen,
                currentBestDays = bestDays,
                onClose = { isSidebarOpen = false },
                onNavigateHome = onNavigateHome,
                onNavigateNewStreak = onNavigateNewStreak,
                onNavigateHistory = onNavigateHistory,
                onNavigateSettings = {},
            )
        }
    }
}
