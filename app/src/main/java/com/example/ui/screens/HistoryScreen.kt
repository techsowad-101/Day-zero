package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.example.model.StreakHistoryEntry
import com.example.model.UiState
import com.example.ui.StreakViewModel
import com.example.ui.components.BottomNavTab
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassBottomBar
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.RankSidebar
import com.example.ui.theme.AccentGold
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.GlassBorderTop
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.PureWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    viewModel: StreakViewModel,
    onNavigateHome: () -> Unit,
    onNavigateNewStreak: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateSettings: () -> Unit,
) {
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val streaksState by viewModel.streaksState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()

    val ringColor = ((profileState as? UiState.Success)?.data?.ringAppearance ?: RingAppearance()).resolvedColor
    var selectedStreakId by remember { mutableStateOf<String?>(null) }
    var isSidebarOpen by remember { mutableStateOf(false) }

    BackHandler(enabled = isSidebarOpen) {
        isSidebarOpen = false
    }

    val entries = (historyState as? UiState.Success)?.data.orEmpty()
    val streaks = (streaksState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(entries, selectedStreakId) {
        if (selectedStreakId == null) entries
        else entries.filter { it.streakId == selectedStreakId }
    }
    val bestLoggedDays = remember(entries, streaks) {
        val now = System.currentTimeMillis()
        maxOf(
            entries.maxOfOrNull { it.daysAchieved } ?: 0L,
            streaks.maxOfOrNull { (now - it.startedAtMillis).coerceAtLeast(0L) / 86_400_000L } ?: 0L,
        )
    }

    LiquidGlassBackground(accentColor = ringColor) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                LiquidGlassBottomBar(
                    selectedTab = BottomNavTab.HISTORY,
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LiquidGlassIconButton(
                                icon = Icons.Outlined.Menu,
                                contentDescription = "Open Rank Sidebar",
                                onClick = { isSidebarOpen = true },
                                testTag = "history_menu_button",
                            )
                            Text(
                                text = "STREAK HISTORY",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp,
                                ),
                                color = PureWhite,
                            )
                        }

                        LiquidGlassCard(cornerRadius = 14.dp, accentRim = AccentGold) {
                            Text(
                                text = "Best: $bestLoggedDays d",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = AccentGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (streaks.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    FilterChipItem(
                                        label = "All Streaks",
                                        selected = selectedStreakId == null,
                                        accentColor = ringColor,
                                        onClick = { selectedStreakId = null },
                                    )
                                    streaks.forEach { s ->
                                        FilterChipItem(
                                            label = s.title,
                                            selected = selectedStreakId == s.id,
                                            accentColor = ringColor,
                                            onClick = { selectedStreakId = s.id },
                                        )
                                    }
                                }
                            }
                        }

                        if (filtered.isEmpty()) {
                            item {
                                LiquidGlassCard(cornerRadius = 24.dp) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 48.dp, horizontal = 24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Text("📜", fontSize = 36.sp)
                                        Text(
                                            text = "NO HISTORY YET",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = GlassTextPrimary,
                                        )
                                        Text(
                                            text = "Broken or completed streaks will be recorded here automatically.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = GlassTextMuted,
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { entry ->
                                HistoryCard(
                                    entry = entry,
                                    accentColor = ringColor,
                                    onDelete = { viewModel.deleteHistoryEntry(entry.id) },
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(18.dp))
                        }
                    }
                }

                RankSidebar(
                    isOpen = isSidebarOpen,
                    currentBestDays = bestLoggedDays,
                    accentColor = ringColor,
                    onClose = { isSidebarOpen = false },
                    onNavigateHome = onNavigateHome,
                    onNavigateNewStreak = onNavigateNewStreak,
                    onNavigateHistory = {},
                    onNavigateSettings = onNavigateSettings,
                )
            }
        }
    }
}

@Composable
fun FilterChipItem(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(
                if (selected) accentColor.copy(alpha = 0.22f)
                else CharcoalElevated.copy(alpha = 0.7f),
            )
            .border(
                width = 1.dp,
                color = if (selected) accentColor else GlassBorderTop,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) PureWhite else GlassTextSecondary,
        )
    }
}

@Composable
fun HistoryCard(
    entry: StreakHistoryEntry,
    accentColor: Color,
    onDelete: () -> Unit,
) {
    val formatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    val startDateStr = formatter.format(Date(entry.startedAtMillis))
    val endDateStr = formatter.format(Date(entry.endedAtMillis))
    val totalSeconds = (entry.durationMillis / 1000L).coerceAtLeast(0L)
    val hrs = (totalSeconds % 86400L) / 3600L
    val mins = (totalSeconds % 3600L) / 60L
    val secs = totalSeconds % 60L
    val clockSuffix = String.format(Locale.getDefault(), "%02d:%02d:%02d", hrs, mins, secs)

    LiquidGlassCard(cornerRadius = 22.dp) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(entry.streakColor.accent.copy(alpha = 0.16f))
                            .border(1.dp, entry.streakColor.accent.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = entry.streakIcon.vector,
                            contentDescription = null,
                            tint = entry.streakColor.accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = entry.streakTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GlassTextPrimary,
                    )
                }

                Box(
                    modifier = Modifier
                        .testTag("delete_history_${entry.id}")
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CharcoalElevated.copy(alpha = 0.7f))
                        .border(1.dp, GlassBorderTop.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete history entry",
                        tint = GlassTextMuted,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text("ACHIEVED", style = MaterialTheme.typography.labelSmall, color = GlassTextMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${entry.daysAchieved}d • $clockSuffix",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = accentColor,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("PERIOD", style = MaterialTheme.typography.labelSmall, color = GlassTextMuted)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$startDateStr – $endDateStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassTextSecondary,
                    )
                }
            }

            if (!entry.note.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CharcoalElevated.copy(alpha = 0.55f))
                        .border(1.dp, GlassBorderTop.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                ) {
                    Text(
                        text = "Reflection: \"${entry.note}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlassTextSecondary,
                    )
                }
            }
        }
    }
}
