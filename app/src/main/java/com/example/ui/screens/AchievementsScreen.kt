package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.RANK_TIERS
import com.example.model.UiState
import com.example.model.calculateUserRank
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

@Composable
fun AchievementsScreen(
    viewModel: StreakViewModel,
    onNavigateHome: () -> Unit,
    onNavigateNewStreak: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateAchievements: () -> Unit,
    onNavigateSettings: () -> Unit,
) {
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val streaksState by viewModel.streaksState.collectAsStateWithLifecycle()

    val historyEntries = (historyState as? UiState.Success)?.data.orEmpty()
    val activeStreaks = (streaksState as? UiState.Success)?.data.orEmpty()

    val maxHistoryDays = historyEntries.maxOfOrNull { it.daysAchieved } ?: 0L
    val maxActiveDays = activeStreaks.maxOfOrNull { s ->
        val now = System.currentTimeMillis()
        (now - s.startedAtMillis).coerceAtLeast(0L) / 86_400_000L
    } ?: 0L
    val bestDays = maxOf(maxHistoryDays, maxActiveDays)
    val currentRank = calculateUserRank(bestDays)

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
                    selected = true,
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
                            text = "BADGES & RANKS",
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
                            text = "Best: $bestDays Days",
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
                    item {
                        // Current rank banner card (Liquid Glass)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(LiquidCardSurface)
                                .border(1.dp, GlassGold.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = currentRank.emoji,
                                style = TextStyle(fontSize = 48.sp),
                            )
                            Text(
                                text = currentRank.title.uppercase(),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                color = GlassGold,
                            )
                            Text(
                                text = currentRank.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMutedGray,
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "RANK PROGRESSION TIERS",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextMutedGray,
                        )
                    }

                    items(RANK_TIERS) { tier ->
                        val unlocked = bestDays >= tier.requiredDays
                        val progress = if (unlocked) 1f else (bestDays.toFloat() / tier.requiredDays.toFloat()).coerceIn(0f, 1f)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(LiquidCardSurface)
                                .border(
                                    width = 1.dp,
                                    color = if (unlocked) GlassGold.copy(alpha = 0.4f) else LiquidBorder,
                                    shape = RoundedCornerShape(18.dp)
                                )
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (unlocked) GlassGold.copy(alpha = 0.15f) else LiquidCardSurfaceElevated),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = tier.emoji,
                                    style = TextStyle(fontSize = 26.sp),
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = tier.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (unlocked) PureWhite else TextMutedGray,
                                    )
                                    Text(
                                        text = "${tier.requiredDays} Days",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (unlocked) GlassGold else TextMutedGray,
                                    )
                                }
                                Text(
                                    text = tier.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMutedGray,
                                )
                                if (!unlocked) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = GlassGold,
                                        trackColor = LiquidCardSurfaceElevated,
                                    )
                                }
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
