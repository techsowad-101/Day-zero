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
import androidx.compose.material.icons.outlined.EmojiEvents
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
import com.example.ui.components.GlassSidebar
import com.example.ui.theme.GlassCyan
import com.example.ui.theme.LiquidBorder
import com.example.ui.theme.LiquidCardSurface
import com.example.ui.theme.LiquidCardSurfaceElevated
import com.example.ui.theme.LiquidDarkBackground
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMutedGray

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: StreakViewModel,
    onNavigateHome: () -> Unit,
    onNavigateNewStreak: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateAchievements: () -> Unit,
    onNavigateSettings: () -> Unit,
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data
    val showSeconds = profile?.showSeconds ?: true
    val defaultMilestone = profile?.defaultMilestoneDays ?: 30L
    val milestoneOptions = listOf(7L, 21L, 30L, 60L, 100L)
    var isSidebarOpen by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = LiquidDarkBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            NavigationBar(
                containerColor = LiquidDarkBackground,
                tonalElevation = 0.dp,
                modifier = Modifier.border(1.dp, LiquidBorder)
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateHome,
                    icon = { Icon(Icons.Outlined.Menu, contentDescription = "Menu") },
                    label = { Text("Home") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GlassCyan,
                        unselectedIconColor = TextMutedGray,
                        selectedTextColor = GlassCyan,
                        unselectedTextColor = TextMutedGray,
                        indicatorColor = LiquidCardSurfaceElevated,
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateHistory,
                    icon = { Icon(Icons.Outlined.History, contentDescription = "History") },
                    label = { Text("History") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GlassCyan,
                        unselectedIconColor = TextMutedGray,
                        selectedTextColor = GlassCyan,
                        unselectedTextColor = TextMutedGray,
                        indicatorColor = LiquidCardSurfaceElevated,
                    )
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateAchievements,
                    icon = { Icon(Icons.Outlined.EmojiEvents, contentDescription = "Achievements") },
                    label = { Text("Badges") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GlassCyan,
                        unselectedIconColor = TextMutedGray,
                        selectedTextColor = GlassCyan,
                        unselectedTextColor = TextMutedGray,
                        indicatorColor = LiquidCardSurfaceElevated,
                    )
                )
                NavigationBarItem(
                    selected = true,
                    onClick = onNavigateSettings,
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = GlassCyan,
                        unselectedIconColor = TextMutedGray,
                        selectedTextColor = GlassCyan,
                        unselectedTextColor = TextMutedGray,
                        indicatorColor = LiquidCardSurfaceElevated,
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
                            .background(LiquidCardSurface)
                            .border(1.dp, LiquidBorder, RoundedCornerShape(12.dp))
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
                        // Preferences Card (Liquid Glass)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(LiquidCardSurface)
                                .border(1.dp, LiquidBorder, RoundedCornerShape(20.dp))
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Text(
                                text = "PREFERENCES",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextMutedGray,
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
                                        color = TextMutedGray,
                                    )
                                }
                                Switch(
                                    checked = showSeconds,
                                    onCheckedChange = { checked ->
                                        viewModel.updatePreferences(checked, defaultMilestone)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = LiquidDarkBackground,
                                        checkedTrackColor = GlassCyan,
                                        uncheckedThumbColor = PureWhite,
                                        uncheckedTrackColor = LiquidCardSurfaceElevated,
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
                                .clip(RoundedCornerShape(20.dp))
                                .background(LiquidCardSurface)
                                .border(1.dp, LiquidBorder, RoundedCornerShape(20.dp))
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = "DEFAULT MILESTONE GOAL",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextMutedGray,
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
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) GlassCyan else LiquidCardSurfaceElevated)
                                            .border(
                                                width = 1.dp,
                                                color = if (selected) GlassCyan else LiquidBorder,
                                                shape = RoundedCornerShape(12.dp),
                                            )
                                            .clickable { viewModel.updatePreferences(showSeconds, days) }
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                            .testTag("default_milestone_$days"),
                                    ) {
                                        Text(
                                            text = "$days DAYS",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) LiquidDarkBackground else PureWhite,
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
                                .clip(RoundedCornerShape(20.dp))
                                .background(LiquidCardSurface)
                                .border(1.dp, LiquidBorder, RoundedCornerShape(20.dp))
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = "STARTER DATA",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextMutedGray,
                            )
                            Text(
                                text = "Restore default sample streaks (Study Focus, Fitness, No Phone) if you need inspiration.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMutedGray,
                            )
                            Button(
                                onClick = { viewModel.restoreStarterStreaks() },
                                enabled = !isMutating,
                                colors = ButtonDefaults.buttonColors(containerColor = LiquidCardSurfaceElevated),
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

            GlassSidebar(
                isOpen = isSidebarOpen,
                onClose = { isSidebarOpen = false },
                onNavigateHome = onNavigateHome,
                onNavigateNewStreak = onNavigateNewStreak,
                onNavigateHistory = onNavigateHistory,
                onNavigateAchievements = onNavigateAchievements,
                onNavigateSettings = onNavigateSettings,
            )
        }
    }
}
