package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Menu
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.UiState
import com.example.model.calculatePreciseDuration
import com.example.model.calculateUserRank
import com.example.ui.StreakViewModel
import com.example.ui.components.AmoledBreakStreakDialog
import com.example.ui.components.GlassVideoPlayerCard
import com.example.ui.components.RankSidebar
import com.example.ui.theme.AccentRed
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkCard
import com.example.ui.theme.DarkCardElevated
import com.example.ui.theme.GreenRing
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextLightGray
import kotlinx.coroutines.delay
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

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val streaks = (streaksState as? UiState.Success)?.data.orEmpty()
    val historyEntries = (historyState as? UiState.Success)?.data.orEmpty()
    val featuredStreak = streaks.firstOrNull { it.featured } ?: streaks.firstOrNull()

    val maxHistoryDays = historyEntries.maxOfOrNull { it.daysAchieved } ?: 0L
    val featuredDays = featuredStreak?.let { (nowMillis - it.startedAtMillis).coerceAtLeast(0L) / 86_400_000L } ?: 0L
    val bestDays = maxOf(maxHistoryDays, featuredDays)
    val userRank = calculateUserRank(bestDays)

    var showBreakDialog by remember { mutableStateOf(false) }
    var isSidebarOpen by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        containerColor = PureBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = PureBlack,
                tonalElevation = 0.dp,
                modifier = Modifier.border(1.dp, DarkBorder)
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Outlined.Menu, contentDescription = "Home") },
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
                    onClick = onNavigateToHistory,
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
                    selected = false,
                    onClick = onNavigateToSettings,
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            text = "DAYZERO",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black, letterSpacing = 2.sp),
                            color = PureWhite,
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onNavigateToHistory,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkCard)
                                .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.Outlined.History, contentDescription = "History", tint = PureWhite, modifier = Modifier.size(20.dp))
                        }
                        IconButton(
                            onClick = onNavigateToSettings,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkCard)
                                .border(1.dp, DarkBorder, RoundedCornerShape(12.dp))
                        ) {
                            Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = PureWhite, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    item {
                        // Current Rank Card near top
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(DarkCard)
                                .border(1.dp, GreenRing.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                .clickable { isSidebarOpen = true }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(GreenRing.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(userRank.emoji, style = TextStyle(fontSize = 24.sp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "RANK: ${userRank.title.uppercase()}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    color = GreenRing,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Tap to view rank progression • $bestDays days",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                )
                            }
                        }
                    }

                    if (featuredStreak != null) {
                        item {
                            val breakdown = remember(featuredStreak.startedAtMillis, nowMillis / 1000L) {
                                calculatePreciseDuration(featuredStreak.startedAtMillis, nowMillis)
                            }
                            val milestone = featuredStreak.milestoneDays.toFloat().coerceAtLeast(1f)
                            val progressFraction = (breakdown.totalMillis / (milestone * 86_400_000f)).coerceIn(0f, 1f)

                            // Center Circular Timer Card with Green Animated Ring
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(DarkCard)
                                    .border(1.dp, DarkBorder, RoundedCornerShape(24.dp))
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = featuredStreak.title.uppercase(),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                        color = PureWhite,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(GreenRing.copy(alpha = 0.2f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "ACTIVE",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = GreenRing,
                                        )
                                    }
                                }

                                // Large Circular Timer in the Center with Green Ring
                                Box(
                                    modifier = Modifier
                                        .size(240.dp)
                                        .padding(8.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    val animatedProgress by animateFloatAsState(targetValue = progressFraction, label = "greenRingAnim")

                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawCircle(
                                            color = DarkCardElevated,
                                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = GreenRing,
                                            startAngle = -90f,
                                            sweepAngle = 360f * animatedProgress,
                                            useCenter = false,
                                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }

                                    // Display months, days, hours, minutes, and seconds inside the circle (No years!)
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "${breakdown.days}",
                                            style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Black, fontSize = 48.sp),
                                            color = PureWhite,
                                        )
                                        Text(
                                            text = if (breakdown.days == 1L) "DAY" else "DAYS",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 2.sp),
                                            color = TextMuted,
                                        )
                                    }
                                }

                                // Stopwatch Breakdown inside the card (Months, Days, Hours, Minutes, Seconds - No Years)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(DarkCardElevated)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                    ) {
                                        TimeUnitCell(value = breakdown.months, label = "MONTHS")
                                        TimeUnitCell(value = breakdown.days, label = "DAYS")
                                        TimeUnitCell(value = breakdown.hours, label = "HOURS")
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                    ) {
                                        TimeUnitCell(value = breakdown.minutes, label = "MINS")
                                        TimeUnitCell(value = breakdown.seconds, label = "SECS")
                                    }
                                }

                                Text(
                                    text = "Started on ${SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault()).format(Date(featuredStreak.startedAtMillis))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                )

                                // Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Button(
                                        onClick = onNavigateToNewStreak,
                                        colors = ButtonDefaults.buttonColors(containerColor = GreenRing),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("home_start_new_button"),
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = null, tint = PureBlack, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("START NEW", color = PureBlack, fontWeight = FontWeight.Black)
                                    }

                                    Button(
                                        onClick = { showBreakDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = AccentRed.copy(alpha = 0.2f)),
                                        shape = RoundedCornerShape(12.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, AccentRed.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("home_break_streak_button"),
                                    ) {
                                        Text("BREAK STREAK", color = AccentRed, fontWeight = FontWeight.Black)
                                    }
                                }
                            }
                        }
                    } else {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(DarkCard)
                                    .border(1.dp, DarkBorder, RoundedCornerShape(20.dp))
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                Text("⚡", style = TextStyle(fontSize = 48.sp))
                                Text(
                                    text = "NO ACTIVE STREAK",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                    color = PureWhite,
                                )
                                Text(
                                    text = "Start your journey today and build unbreakable daily discipline.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = onNavigateToNewStreak,
                                    colors = ButtonDefaults.buttonColors(containerColor = GreenRing),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("home_start_first_streak_button"),
                                ) {
                                    Text("START NEW JOURNEY", color = PureBlack, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }

                    item {
                        // Local Educational Video Player Section at the bottom corner
                        GlassVideoPlayerCard()
                    }

                    item {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }

            // Rank & Navigation Sidebar
            RankSidebar(
                isOpen = isSidebarOpen,
                currentBestDays = bestDays,
                onClose = { isSidebarOpen = false },
                onNavigateHome = { },
                onNavigateNewStreak = onNavigateToNewStreak,
                onNavigateHistory = onNavigateToHistory,
                onNavigateSettings = onNavigateToSettings,
            )
        }
    }

    if (showBreakDialog && featuredStreak != null) {
        AmoledBreakStreakDialog(
            streak = featuredStreak,
            isMutating = isMutating,
            onDismiss = { showBreakDialog = false },
            onConfirmBreak = { note ->
                showBreakDialog = false
                viewModel.restartStreak(featuredStreak, note)
            }
        )
    }
}

@Composable
fun TimeUnitCell(value: Long, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = String.format(Locale.getDefault(), "%02d", value),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
            color = PureWhite,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
            color = TextMuted,
        )
    }
}
