package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.RingAppearance
import com.example.model.UiState
import com.example.ui.StreakViewModel
import com.example.ui.components.BottomNavTab
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassBottomBar
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.RankSidebar
import com.example.ui.components.RingAppearanceEditor
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.GlassBorderTop
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite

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
    val ringAppearance = profile?.ringAppearance ?: RingAppearance()
    val ringColor = ringAppearance.resolvedColor
    val milestoneOptions = remember { listOf(7L, 21L, 30L, 60L, 100L) }
    var isSidebarOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = isSidebarOpen) {
        isSidebarOpen = false
    }

    val historyEntries = (historyState as? UiState.Success)?.data.orEmpty()
    val activeStreaks = (streaksState as? UiState.Success)?.data.orEmpty()
    val bestDays = remember(historyEntries, activeStreaks) {
        val now = System.currentTimeMillis()
        maxOf(
            historyEntries.maxOfOrNull { it.daysAchieved } ?: 0L,
            activeStreaks.maxOfOrNull { (now - it.startedAtMillis).coerceAtLeast(0L) / 86_400_000L } ?: 0L,
        )
    }

    LiquidGlassBackground(accentColor = ringColor) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                LiquidGlassBottomBar(
                    selectedTab = BottomNavTab.SETTINGS,
                    accentColor = ringColor,
                    onSelectHome = onNavigateHome,
                    onSelectHistory = onNavigateHistory,
                    onSelectSettings = onNavigateSettings,
                )
            },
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
                            .widthIn(max = 600.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LiquidGlassIconButton(
                            icon = Icons.Outlined.Menu,
                            contentDescription = "Open Rank Sidebar",
                            onClick = { isSidebarOpen = true },
                            testTag = "settings_menu_button",
                        )
                        Text(
                            text = "SETTINGS",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.4.sp,
                            ),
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
                        // Dedicated Ring Appearance Section with Live Preview & Local Persistence
                        item {
                            RingAppearanceEditor(
                                savedAppearance = ringAppearance,
                                onAppearanceCommitted = { updated ->
                                    viewModel.updateRingAppearance(updated)
                                },
                            )
                        }

                        // Preferences Card
                        item {
                            LiquidGlassCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    Text(
                                        text = "TIMER PREFERENCES",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp,
                                        ),
                                        color = GlassTextMuted,
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Show Live Seconds",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = GlassTextPrimary,
                                            )
                                            Text(
                                                text = "Display HH:MM:SS inside the circular timer",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = GlassTextMuted,
                                            )
                                        }
                                        Switch(
                                            checked = showSeconds,
                                            onCheckedChange = { checked ->
                                                viewModel.updatePreferences(checked, defaultMilestone)
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = ObsidianBg,
                                                checkedTrackColor = ringColor,
                                                uncheckedThumbColor = PureWhite,
                                                uncheckedTrackColor = CharcoalElevated,
                                            ),
                                            modifier = Modifier.testTag("show_seconds_switch"),
                                        )
                                    }
                                }
                            }
                        }

                        // Default Milestone Card
                        item {
                            LiquidGlassCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Text(
                                        text = "DEFAULT MILESTONE GOAL",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp,
                                        ),
                                        color = GlassTextMuted,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        milestoneOptions.forEach { days ->
                                            val selected = days == defaultMilestone
                                            val shape = RoundedCornerShape(12.dp)
                                            Box(
                                                modifier = Modifier
                                                    .testTag("default_milestone_$days")
                                                    .minimumInteractiveComponentSize()
                                                    .clip(shape)
                                                    .background(
                                                        if (selected) ringColor.copy(alpha = 0.22f)
                                                        else CharcoalElevated.copy(alpha = 0.65f),
                                                    )
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (selected) ringColor else GlassBorderTop,
                                                        shape = shape,
                                                    )
                                                    .clickable { viewModel.updatePreferences(showSeconds, days) }
                                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "$days DAYS",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = if (selected) PureWhite else GlassTextSecondary,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Starter Streaks Card
                        item {
                            LiquidGlassCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = "STARTER DATA",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp,
                                        ),
                                        color = GlassTextMuted,
                                    )
                                    Text(
                                        text = "Restore default discipline streaks offline anytime.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = GlassTextMuted,
                                    )
                                    LiquidGlassButton(
                                        text = "RESTORE STARTER STREAKS",
                                        icon = Icons.Outlined.Refresh,
                                        onClick = { viewModel.restoreStarterStreaks() },
                                        enabled = !isMutating,
                                        accentColor = GlassTextPrimary,
                                        testTag = "restore_starters_button",
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(18.dp))
                        }
                    }
                }

                RankSidebar(
                    isOpen = isSidebarOpen,
                    currentBestDays = bestDays,
                    accentColor = ringColor,
                    onClose = { isSidebarOpen = false },
                    onNavigateHome = onNavigateHome,
                    onNavigateNewStreak = onNavigateNewStreak,
                    onNavigateHistory = onNavigateHistory,
                    onNavigateSettings = {},
                )
            }
        }
    }
}
