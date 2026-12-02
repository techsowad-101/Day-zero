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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.RingAppearance
import com.example.model.UiState
import com.example.model.calculateUserRank
import com.example.ui.StreakViewModel
import com.example.ui.components.BottomNavTab
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassBottomBar
import com.example.ui.components.LiquidGlassBreakStreakDialog
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassCircularTimer
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.RankSidebar
import com.example.ui.theme.AccentRed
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
fun HomeScreen(
    viewModel: StreakViewModel,
    onNavigateToNewStreak: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val streaksState by viewModel.streaksState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val ringAppearance = profile?.ringAppearance ?: RingAppearance()
    val ringColor = ringAppearance.resolvedColor
    val showSeconds = profile?.showSeconds ?: true

    val streaks = (streaksState as? UiState.Success)?.data.orEmpty()
    val historyEntries = (historyState as? UiState.Success)?.data.orEmpty()
    val featuredStreak = streaks.firstOrNull { it.featured } ?: streaks.firstOrNull()

    val bestDays = remember(historyEntries, streaks) {
        val now = System.currentTimeMillis()
        val maxHistoryDays = historyEntries.maxOfOrNull { it.daysAchieved } ?: 0L
        val maxActiveDays = streaks.maxOfOrNull {
            (now - it.startedAtMillis).coerceAtLeast(0L) / 86_400_000L
        } ?: 0L
        maxOf(maxHistoryDays, maxActiveDays)
    }
    val userRank = remember(bestDays) { calculateUserRank(bestDays) }

    var showBreakDialog by remember { mutableStateOf(false) }
    var isSidebarOpen by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = isSidebarOpen) {
        isSidebarOpen = false
    }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    LiquidGlassBackground(accentColor = ringColor) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                LiquidGlassBottomBar(
                    selectedTab = BottomNavTab.HOME,
                    accentColor = ringColor,
                    onSelectHome = {},
                    onSelectHistory = onNavigateToHistory,
                    onSelectSettings = onNavigateToSettings,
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
                                testTag = "home_menu_button",
                            )
                            Text(
                                text = "DAYZERO",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 2.4.sp,
                                ),
                                color = PureWhite,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LiquidGlassIconButton(
                                icon = Icons.Outlined.Palette,
                                contentDescription = "Customize Ring",
                                tint = ringColor,
                                accentRim = ringColor,
                                onClick = onNavigateToSettings,
                                testTag = "home_customize_ring_button",
                            )
                            LiquidGlassIconButton(
                                icon = Icons.Outlined.History,
                                contentDescription = "Streak History",
                                onClick = onNavigateToHistory,
                                testTag = "home_history_button",
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Current Rank Glass Card
                        item {
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_rank_card"),
                                cornerRadius = 20.dp,
                                accentRim = ringColor,
                                onClick = { isSidebarOpen = true },
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(ringColor.copy(alpha = 0.18f))
                                            .border(1.dp, ringColor.copy(alpha = 0.45f), CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(userRank.emoji, fontSize = 22.sp)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "RANK • ${userRank.title.uppercase()}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp,
                                            ),
                                            color = ringColor,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "$bestDays days record • Tap to view rank tiers",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GlassTextMuted,
                                        )
                                    }
                                }
                            }
                        }

                        if (featuredStreak != null) {
                            // Hero Circular Timer Glass Card
                            item {
                                val startedFormatted = remember(featuredStreak.startedAtMillis) {
                                    SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
                                        .format(Date(featuredStreak.startedAtMillis))
                                }

                                LiquidGlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 30.dp,
                                    accentRim = ringColor,
                                    elevated = true,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(22.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(16.dp),
                                    ) {
                                        // Streak Title Header
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clip(RoundedCornerShape(11.dp))
                                                        .background(ringColor.copy(alpha = 0.16f))
                                                        .border(1.dp, ringColor.copy(alpha = 0.35f), RoundedCornerShape(11.dp)),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = featuredStreak.streakIcon.vector,
                                                        contentDescription = null,
                                                        tint = ringColor,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                                Column {
                                                    Text(
                                                        text = featuredStreak.title,
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                        ),
                                                        color = GlassTextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    if (featuredStreak.description.isNotBlank()) {
                                                        Text(
                                                            text = featuredStreak.description,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = GlassTextMuted,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    }
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(ringColor.copy(alpha = 0.16f))
                                                    .border(1.dp, ringColor.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                            ) {
                                                Text(
                                                    text = "24H CYCLE",
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        letterSpacing = 0.8.sp,
                                                    ),
                                                    color = ringColor,
                                                )
                                            }
                                        }

                                        // Isolated 24-Hour Animated Liquid Glass Timer
                                        LiquidGlassCircularTimer(
                                            startedAtMillis = featuredStreak.startedAtMillis,
                                            showSeconds = showSeconds,
                                            ringAppearance = ringAppearance,
                                        )

                                        // Started Timestamp & Goal Glass Strip
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(CharcoalElevated.copy(alpha = 0.55f))
                                                .border(1.dp, GlassBorderTop.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = "Started $startedFormatted",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = GlassTextSecondary,
                                            )
                                            Text(
                                                text = "Goal ${featuredStreak.milestoneDays}d",
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.Bold,
                                                ),
                                                color = ringColor,
                                            )
                                        }

                                        // Action Buttons: START NEW & BREAK STREAK
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            LiquidGlassButton(
                                                text = "START NEW",
                                                icon = Icons.Outlined.Add,
                                                onClick = onNavigateToNewStreak,
                                                accentColor = ringColor,
                                                filled = true,
                                                testTag = "home_start_new_button",
                                                modifier = Modifier.weight(1f),
                                            )

                                            LiquidGlassButton(
                                                text = "BREAK STREAK",
                                                icon = Icons.Outlined.RestartAlt,
                                                onClick = { showBreakDialog = true },
                                                accentColor = AccentRed,
                                                filled = false,
                                                testTag = "home_break_streak_button",
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                    }
                                }
                            }

                            // Active Streak Switcher if multiple streaks exist
                            if (streaks.size > 1) {
                                item {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "ACTIVE STREAKS",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                letterSpacing = 1.4.sp,
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = GlassTextMuted,
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            streaks.forEach { streak ->
                                                val selected = streak.id == featuredStreak.id
                                                val shape = RoundedCornerShape(16.dp)
                                                Row(
                                                    modifier = Modifier
                                                        .testTag("streak_switcher_${streak.id}")
                                                        .minimumInteractiveComponentSize()
                                                        .clip(shape)
                                                        .background(
                                                            if (selected) ringColor.copy(alpha = 0.2f)
                                                            else CharcoalElevated.copy(alpha = 0.7f),
                                                        )
                                                        .border(
                                                            width = 1.dp,
                                                            color = if (selected) ringColor else GlassBorderTop,
                                                            shape = shape,
                                                        )
                                                        .clickable { viewModel.selectFeaturedStreak(streak) }
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = streak.streakIcon.vector,
                                                        contentDescription = null,
                                                        tint = if (selected) ringColor else GlassTextMuted,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                    Text(
                                                        text = streak.title,
                                                        style = MaterialTheme.typography.labelMedium.copy(
                                                            fontWeight = FontWeight.Bold,
                                                        ),
                                                        color = if (selected) GlassTextPrimary else GlassTextSecondary,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (streaksState is UiState.Success) {
                            // Empty Active Streak State
                            item {
                                LiquidGlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 28.dp,
                                    accentRim = ringColor,
                                    elevated = true,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(16.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape)
                                                .background(ringColor.copy(alpha = 0.16f))
                                                .border(1.dp, ringColor.copy(alpha = 0.4f), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text("⚡", fontSize = 28.sp)
                                        }
                                        Text(
                                            text = "NO ACTIVE STREAK",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                            ),
                                            color = GlassTextPrimary,
                                        )
                                        Text(
                                            text = "Begin your discipline counter now and track every 24-hour cycle in real time.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = GlassTextMuted,
                                            textAlign = TextAlign.Center,
                                        )
                                        LiquidGlassButton(
                                            text = "START NEW JOURNEY",
                                            icon = Icons.Outlined.Add,
                                            onClick = onNavigateToNewStreak,
                                            accentColor = ringColor,
                                            filled = true,
                                            testTag = "home_start_first_streak_button",
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }
                }

                RankSidebar(
                    isOpen = isSidebarOpen,
                    currentBestDays = bestDays,
                    accentColor = ringColor,
                    onClose = { isSidebarOpen = false },
                    onNavigateHome = {},
                    onNavigateNewStreak = onNavigateToNewStreak,
                    onNavigateHistory = onNavigateToHistory,
                    onNavigateSettings = onNavigateToSettings,
                )
            }
        }
    }

    if (showBreakDialog && featuredStreak != null) {
        LiquidGlassBreakStreakDialog(
            streak = featuredStreak,
            isMutating = isMutating,
            onDismiss = { showBreakDialog = false },
            onConfirmBreak = { note ->
                showBreakDialog = false
                viewModel.restartStreak(featuredStreak, note)
            },
        )
    }
}
