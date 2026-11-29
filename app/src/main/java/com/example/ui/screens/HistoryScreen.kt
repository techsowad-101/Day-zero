package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.StreakHistoryEntry
import com.example.model.UiState
import com.example.ui.StreakViewModel
import com.example.ui.components.GlassSidebar
import com.example.ui.theme.GlassCyan
import com.example.ui.theme.GlassGold
import com.example.ui.theme.LiquidBorder
import com.example.ui.theme.LiquidCardSurface
import com.example.ui.theme.LiquidCardSurfaceElevated
import com.example.ui.theme.LiquidDarkBackground
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMutedGray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    viewModel: StreakViewModel,
    onNavigateHome: () -> Unit,
    onNavigateNewStreak: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateAchievements: () -> Unit,
    onNavigateSettings: () -> Unit,
) {
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val streaksState by viewModel.streaksState.collectAsStateWithLifecycle()
    var selectedStreakId by remember { mutableStateOf<String?>(null) }
    var isSidebarOpen by remember { mutableStateOf(false) }

    val entries = (historyState as? UiState.Success)?.data.orEmpty()
    val streaks = (streaksState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(entries, selectedStreakId) {
        if (selectedStreakId == null) entries
        else entries.filter { it.streakId == selectedStreakId }
    }
    val bestLoggedDays = remember(entries) { entries.maxOfOrNull { it.daysAchieved } ?: 0L }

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
                    selected = true,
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
                    selected = false,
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            text = "STREAK HISTORY",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = PureWhite,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(LiquidCardSurface)
                            .border(1.dp, LiquidBorder, RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Record: $bestLoggedDays Days",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = GlassGold,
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
                                    onClick = { selectedStreakId = null },
                                )
                                streaks.forEach { s ->
                                    FilterChipItem(
                                        label = s.title,
                                        selected = selectedStreakId == s.id,
                                        onClick = { selectedStreakId = s.id },
                                    )
                                }
                            }
                        }
                    }

                    if (filtered.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 60.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text("📜", style = MaterialTheme.typography.displayMedium)
                                Text(
                                    text = "NO HISTORY YET",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = PureWhite,
                                )
                                Text(
                                    text = "Completed and broken streaks will appear here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMutedGray,
                                )
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { entry ->
                            HistoryCard(
                                entry = entry,
                                onDelete = { viewModel.deleteHistoryEntry(entry.id) },
                            )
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

@Composable
fun FilterChipItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) GlassCyan else LiquidCardSurface)
            .border(1.dp, if (selected) GlassCyan else LiquidBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (selected) LiquidDarkBackground else PureWhite,
        )
    }
}

@Composable
fun HistoryCard(
    entry: StreakHistoryEntry,
    onDelete: () -> Unit,
) {
    val formatter = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    val startDateStr = formatter.format(Date(entry.startedAtMillis))
    val endDateStr = formatter.format(Date(entry.endedAtMillis))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(LiquidCardSurface)
            .border(1.dp, LiquidBorder, RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(entry.streakColor.accent)
                )
                Text(
                    text = entry.streakTitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                    color = PureWhite,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(LiquidCardSurfaceElevated)
            ) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = TextMutedGray, modifier = Modifier.size(16.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("DURATION", style = MaterialTheme.typography.labelSmall, color = TextMutedGray)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${entry.daysAchieved} Days",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = GlassGold,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("DATES", style = MaterialTheme.typography.labelSmall, color = TextMutedGray)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$startDateStr - $endDateStr",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = TextMutedGray,
                )
            }
        }

        if (!entry.note.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(LiquidCardSurfaceElevated)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Reflection: \"${entry.note}\"",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMutedGray,
                )
            }
        }
    }
}
