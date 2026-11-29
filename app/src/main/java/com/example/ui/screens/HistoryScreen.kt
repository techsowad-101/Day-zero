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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.StreakHistoryEntry
import com.example.model.UiState
import com.example.model.computeDurationBreakdown
import com.example.ui.StreakViewModel
import com.example.ui.components.NeoBrutalIconButton
import com.example.ui.components.NeoBrutalSurface
import com.example.ui.components.formatShortDate
import com.example.ui.theme.BrightYellow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.MutedInk

@Composable
fun HistoryScreen(
    viewModel: StreakViewModel,
    onBack: () -> Unit,
) {
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val streaksState by viewModel.streaksState.collectAsStateWithLifecycle()
    var selectedStreakId by remember { mutableStateOf<String?>(null) }

    val entries = (historyState as? UiState.Success)?.data.orEmpty()
    val streaks = (streaksState as? UiState.Success)?.data.orEmpty()
    val filtered = remember(entries, selectedStreakId) {
        if (selectedStreakId == null) entries
        else entries.filter { it.streakId == selectedStreakId }
    }
    val bestLoggedDays = remember(entries) { entries.maxOfOrNull { it.daysAchieved } ?: 0L }

    Scaffold(
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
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
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        NeoBrutalIconButton(
                            icon = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            onClick = onBack,
                            modifier = Modifier.testTag("history_back_button"),
                        )
                        Text(
                            text = stringResource(R.string.history_title),
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkBlack,
                        )
                    }
                }

                // Summary Stats Row
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StatChipCard(
                            label = "RESETS LOGGED",
                            value = entries.size.toString(),
                            color = ElectricBlue,
                            modifier = Modifier.weight(1f),
                        )
                        StatChipCard(
                            label = "BEST LOGGED",
                            value = "$bestLoggedDays DAYS",
                            color = LimeGreen,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Filter Chips
                if (streaks.isNotEmpty() || entries.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterPill(
                                label = "All",
                                selected = selectedStreakId == null,
                                color = BrightYellow,
                                onClick = { selectedStreakId = null },
                            )
                            streaks.forEach { streak ->
                                FilterPill(
                                    label = streak.title,
                                    selected = selectedStreakId == streak.id,
                                    color = streak.streakColor.accent,
                                    onClick = { selectedStreakId = streak.id },
                                )
                            }
                        }
                    }
                }

                when (val state = historyState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = InkBlack, strokeWidth = 3.dp)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            NeoBrutalSurface(backgroundColor = CardSurface) {
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkBlack,
                                    modifier = Modifier.padding(18.dp),
                                )
                            }
                        }
                    }
                    is UiState.Success -> {
                        if (filtered.isEmpty()) {
                            item {
                                NeoBrutalSurface(backgroundColor = CardSurface) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .background(BrightYellow, RoundedCornerShape(14.dp))
                                                .border(2.5.dp, InkBlack, RoundedCornerShape(14.dp)),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.History,
                                                contentDescription = null,
                                                tint = InkBlack,
                                                modifier = Modifier.size(28.dp),
                                            )
                                        }
                                        Text(
                                            text = "No restarts logged yet",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = InkBlack,
                                        )
                                        Text(
                                            text = "Whenever you restart a streak, your completed run and duration are saved here automatically.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedInk,
                                        )
                                    }
                                }
                            }
                        } else {
                            items(filtered, key = { it.id }) { entry ->
                                HistoryEntryCard(
                                    entry = entry,
                                    onDelete = { viewModel.deleteHistoryEntry(entry.id) },
                                )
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
private fun StatChipCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    NeoBrutalSurface(
        backgroundColor = color,
        cornerRadius = 16.dp,
        shadowOffset = 4.dp,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                color = InkBlack,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = InkBlack,
            )
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) color else CardSurface)
            .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = InkBlack,
        )
    }
}

@Composable
private fun HistoryEntryCard(
    entry: StreakHistoryEntry,
    onDelete: () -> Unit,
) {
    val breakdown = remember(entry.startedAtMillis, entry.endedAtMillis) {
        computeDurationBreakdown(entry.startedAtMillis, entry.endedAtMillis)
    }
    NeoBrutalSurface(
        backgroundColor = CardSurface,
        cornerRadius = 16.dp,
        shadowOffset = 4.dp,
        modifier = Modifier.testTag("history_entry_${entry.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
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
                            .size(40.dp)
                            .background(entry.streakColor.accent, RoundedCornerShape(10.dp))
                            .border(2.dp, InkBlack, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = entry.streakIcon.vector,
                            contentDescription = null,
                            tint = InkBlack,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = entry.streakTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkBlack,
                        )
                        Text(
                            text = "${formatShortDate(entry.startedAtMillis)} → ${formatShortDate(entry.endedAtMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedInk,
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(36.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(CreamBackground)
                        .border(1.5.dp, InkBlack, RoundedCornerShape(9.dp))
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Delete log",
                        tint = InkBlack,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .background(HotPink.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .border(1.5.dp, InkBlack, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "${breakdown.days}d ${String.format("%02d", breakdown.hours)}h ${String.format("%02d", breakdown.minutes)}m",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkBlack,
                    )
                }
            }

            if (!entry.note.isNullOrBlank()) {
                Text(
                    text = entry.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedInk,
                )
            }
        }
    }
}
