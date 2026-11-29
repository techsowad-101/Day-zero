package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.Streak
import com.example.model.UiState
import com.example.model.calculatePreciseDuration
import com.example.ui.StreakViewModel
import com.example.ui.components.BreakStreakDialog
import com.example.ui.components.NeoBrutalButton
import com.example.ui.components.NeoBrutalFolderCard
import com.example.ui.components.NeoBrutalIconButton
import com.example.ui.components.NeoBrutalSegmentedProgress
import com.example.ui.components.NeoBrutalSurface
import com.example.ui.theme.BrightYellow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.MutedInk
import com.example.ui.theme.SoftPurple
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    viewModel: StreakViewModel,
    onNavigateToNewStreak: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val streaksState by viewModel.streaksState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearchVisible by viewModel.isSearchVisible.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val showSeconds = (profileState as? UiState.Success)?.data?.showSeconds ?: true
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showBreakDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    val allStreaks = (streaksState as? UiState.Success)?.data.orEmpty()
    val activeStreak = remember(allStreaks) {
        allStreaks.firstOrNull { it.featured } ?: allStreaks.firstOrNull()
    }
    val filteredStreaks = remember(allStreaks, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) allStreaks
        else allStreaks.filter { it.title.contains(q, ignoreCase = true) }
    }

    if (showBreakDialog && activeStreak != null) {
        BreakStreakDialog(
            streak = activeStreak,
            isMutating = isMutating,
            onDismiss = { showBreakDialog = false },
            onConfirmBreak = { note ->
                viewModel.restartStreak(activeStreak, note)
                showBreakDialog = false
            },
        )
    }

    Scaffold(
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding(),
            ) { data ->
                Snackbar(
                    modifier = Modifier
                        .padding(16.dp)
                        .border(2.5.dp, InkBlack, RoundedCornerShape(14.dp)),
                    containerColor = BrightYellow,
                    contentColor = InkBlack,
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        text = data.visuals.message,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Top Bar: Settings on left, History + Search on right
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NeoBrutalIconButton(
                            icon = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            onClick = onNavigateToSettings,
                            modifier = Modifier.testTag("settings_button"),
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            NeoBrutalIconButton(
                                icon = Icons.Outlined.History,
                                contentDescription = stringResource(R.string.cd_history),
                                onClick = onNavigateToHistory,
                                modifier = Modifier.testTag("history_button"),
                            )
                            NeoBrutalIconButton(
                                icon = if (isSearchVisible) Icons.Outlined.Close else Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                containerColor = if (isSearchVisible) BrightYellow else CardSurface,
                                onClick = { viewModel.toggleSearch() },
                                modifier = Modifier.testTag("search_button"),
                            )
                        }
                    }
                }

                // Main Heading
                item {
                    Text(
                        text = stringResource(R.string.home_headline),
                        style = MaterialTheme.typography.displayLarge,
                        color = InkBlack,
                    )
                }

                // Inline Search Bar
                item {
                    AnimatedVisibility(visible = isSearchVisible) {
                        NeoBrutalSurface(
                            backgroundColor = CardSurface,
                            cornerRadius = 14.dp,
                            shadowOffset = 3.5.dp,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Tag,
                                    contentDescription = null,
                                    tint = InkBlack,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = stringResource(R.string.search_placeholder),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MutedInk,
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { viewModel.updateSearchQuery(it) },
                                        singleLine = true,
                                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = InkBlack),
                                        cursorBrush = SolidColor(InkBlack),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("search_input"),
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Clear search",
                                        tint = InkBlack,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clickable { viewModel.updateSearchQuery("") },
                                    )
                                }
                            }
                        }
                    }
                }

                // Large Stopwatch Counter Card (Years, Months, Days, Hours, Minutes, Seconds)
                item {
                    when (val state = streaksState) {
                        is UiState.Loading -> {
                            NeoBrutalSurface(backgroundColor = CardSurface) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(210.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(color = InkBlack, strokeWidth = 3.dp)
                                }
                            }
                        }
                        is UiState.Error -> {
                            NeoBrutalSurface(backgroundColor = CardSurface) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Could not load streaks",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = InkBlack,
                                    )
                                    Text(
                                        text = state.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedInk,
                                    )
                                }
                            }
                        }
                        is UiState.Success -> {
                            HeroStreakCounterCard(
                                streak = activeStreak,
                                nowMillis = nowMillis,
                                showSeconds = showSeconds,
                                onDeleteActive = {
                                    if (activeStreak != null) viewModel.deleteStreak(activeStreak)
                                },
                            )
                        }
                    }
                }

                // START NEW & BREAK STREAK Action Buttons
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        NeoBrutalButton(
                            text = "START NEW",
                            leadingIcon = Icons.Outlined.Add,
                            containerColor = BrightYellow,
                            onClick = onNavigateToNewStreak,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_new_streak_button"),
                        )
                        NeoBrutalButton(
                            text = "BREAK STREAK",
                            leadingIcon = Icons.Outlined.Refresh,
                            containerColor = HotPink,
                            enabled = activeStreak != null && !isMutating,
                            onClick = { showBreakDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("break_streak_button"),
                        )
                    }
                }

                // MY STREAKS Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.my_streaks_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkBlack,
                        )
                        Box(
                            modifier = Modifier
                                .background(LimeGreen, RoundedCornerShape(8.dp))
                                .border(2.dp, InkBlack, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = "${filteredStreaks.size} ACTIVE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = InkBlack,
                            )
                        }
                    }
                }

                // 2-Column Grid of Folder-Tab Streak Cards
                if (streaksState is UiState.Success && filteredStreaks.isEmpty()) {
                    item {
                        NeoBrutalSurface(backgroundColor = CardSurface) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = if (searchQuery.isBlank()) "No streaks yet" else "No matching streaks",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = InkBlack,
                                )
                                Text(
                                    text = if (searchQuery.isBlank()) {
                                        "Tap START NEW above to launch your first stopwatch streak."
                                    } else {
                                        "Try another search term or clear your filter."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedInk,
                                )
                            }
                        }
                    }
                } else {
                    val rows = filteredStreaks.chunked(2)
                    items(rows, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            NeoBrutalFolderCard(
                                streak = pair[0],
                                nowMillis = nowMillis,
                                onClick = { viewModel.selectFeaturedStreak(pair[0]) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("streak_card_${pair[0].id}"),
                            )
                            if (pair.size > 1) {
                                NeoBrutalFolderCard(
                                    streak = pair[1],
                                    nowMillis = nowMillis,
                                    onClick = { viewModel.selectFeaturedStreak(pair[1]) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("streak_card_${pair[1].id}"),
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }
    }
}

@Composable
private fun HeroStreakCounterCard(
    streak: Streak?,
    nowMillis: Long,
    showSeconds: Boolean,
    onDeleteActive: () -> Unit,
) {
    val duration = remember(streak?.startedAtMillis, nowMillis) {
        if (streak != null) calculatePreciseDuration(streak.startedAtMillis, nowMillis)
        else calculatePreciseDuration(nowMillis, nowMillis)
    }
    val dayDigits = String.format("%03d", duration.days)
    val accent = streak?.streakColor?.accent ?: BrightYellow

    NeoBrutalSurface(
        backgroundColor = CardSurface,
        cornerRadius = 22.dp,
        shadowOffset = 5.dp,
        modifier = Modifier.testTag("hero_streak_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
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
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .background(accent, RoundedCornerShape(10.dp))
                            .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "DAY $dayDigits",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                            ),
                            color = InkBlack,
                        )
                    }

                    if (streak != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = streak.streakIcon.vector,
                                contentDescription = null,
                                tint = InkBlack,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = streak.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = InkBlack,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (streak != null) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(36.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(CreamBackground)
                            .border(1.5.dp, InkBlack, RoundedCornerShape(9.dp))
                            .clickable(onClick = onDeleteActive)
                            .testTag("delete_active_streak_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Delete streak",
                            tint = InkBlack,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Row 1: Years, Months, Days
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CounterUnitTile(
                    value = String.format("%02d", duration.years),
                    label = "YEARS",
                    bgColor = BrightYellow.copy(alpha = 0.3f),
                    modifier = Modifier.weight(1f),
                )
                CounterUnitTile(
                    value = String.format("%02d", duration.months),
                    label = "MONTHS",
                    bgColor = ElectricBlue.copy(alpha = 0.25f),
                    modifier = Modifier.weight(1f),
                )
                CounterUnitTile(
                    value = String.format("%02d", duration.days),
                    label = "DAYS",
                    bgColor = LimeGreen.copy(alpha = 0.28f),
                    modifier = Modifier.weight(1f),
                )
            }

            // Row 2: Hours, Minutes, Seconds
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CounterUnitTile(
                    value = String.format("%02d", duration.hours),
                    label = "HOURS",
                    bgColor = HotPink.copy(alpha = 0.22f),
                    modifier = Modifier.weight(1f),
                )
                CounterUnitTile(
                    value = String.format("%02d", duration.minutes),
                    label = "MINUTES",
                    bgColor = SoftPurple.copy(alpha = 0.24f),
                    modifier = Modifier.weight(1f),
                )
                if (showSeconds) {
                    CounterUnitTile(
                        value = String.format("%02d", duration.seconds),
                        label = "SECONDS",
                        bgColor = BrightYellow.copy(alpha = 0.4f),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            NeoBrutalSegmentedProgress(
                currentDays = duration.days + (duration.months * 30L) + (duration.years * 365L),
                milestoneDays = streak?.milestoneDays ?: 30L,
            )
        }
    }
}

@Composable
private fun CounterUnitTile(
    value: String,
    label: String,
    bgColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(12.dp))
            .border(2.dp, InkBlack, RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
            ),
            color = InkBlack,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = MutedInk,
            maxLines = 1,
        )
    }
}
