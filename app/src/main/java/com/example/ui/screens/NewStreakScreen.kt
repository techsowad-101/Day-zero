package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.Streak
import com.example.model.StreakColor
import com.example.model.StreakIcon
import com.example.model.UiState
import com.example.ui.StreakViewModel
import com.example.ui.components.NeoBrutalButton
import com.example.ui.components.NeoBrutalFolderCard
import com.example.ui.components.NeoBrutalIconButton
import com.example.ui.components.NeoBrutalSurface
import com.example.ui.theme.BrightYellow
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.HotPink
import com.example.ui.theme.InkBlack
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.MutedInk

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NewStreakScreen(
    viewModel: StreakViewModel,
    onBack: () -> Unit,
) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val defaultMilestone = (profileState as? UiState.Success)?.data?.defaultMilestoneDays ?: 30L

    var title by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(StreakColor.BLUE) }
    var selectedIcon by remember { mutableStateOf(StreakIcon.STAR) }
    var selectedMilestone by remember(defaultMilestone) { mutableLongStateOf(defaultMilestone) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val milestoneOptions = listOf(7L, 14L, 21L, 30L, 60L, 100L)
    val nowMillis = remember { System.currentTimeMillis() }
    var selectedStartedAt by remember { mutableLongStateOf(nowMillis) }

    val startOptions = listOf(
        "Right Now" to nowMillis,
        "Yesterday" to (nowMillis - 24 * 3600 * 1000L),
        "3 Days Ago" to (nowMillis - 3 * 24 * 3600 * 1000L),
        "1 Week Ago" to (nowMillis - 7 * 24 * 3600 * 1000L),
        "1 Month Ago" to (nowMillis - 30L * 24 * 3600 * 1000L),
    )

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
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    NeoBrutalIconButton(
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        onClick = onBack,
                        modifier = Modifier.testTag("new_streak_back_button"),
                    )
                    Text(
                        text = stringResource(R.string.new_streak_title),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = InkBlack,
                    )
                }

                // Live Preview Card
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CARD PREVIEW",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MutedInk,
                    )
                    Box(modifier = Modifier.widthIn(max = 220.dp)) {
                        NeoBrutalFolderCard(
                            streak = Streak(
                                id = "preview",
                                title = title.ifBlank { "My New Streak" },
                                colorKey = selectedColor.name,
                                iconKey = selectedIcon.name,
                                startedAtMillis = selectedStartedAt,
                                milestoneDays = selectedMilestone,
                                featured = true,
                            ),
                            nowMillis = nowMillis,
                            onClick = {},
                        )
                    }
                }

                // Streak Name Input
                NeoBrutalSurface(backgroundColor = CardSurface) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "STREAK NAME",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkBlack,
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                if (it.length <= 50) {
                                    title = it
                                    validationError = null
                                }
                            },
                            placeholder = { Text("e.g., Deep Work, Morning Run") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = InkBlack,
                                unfocusedBorderColor = InkBlack,
                                focusedContainerColor = CreamBackground,
                                unfocusedContainerColor = CreamBackground,
                                focusedTextColor = InkBlack,
                                unfocusedTextColor = InkBlack,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("streak_name_input"),
                        )
                        if (validationError != null) {
                            Text(
                                text = validationError!!,
                                style = MaterialTheme.typography.labelMedium,
                                color = HotPink,
                            )
                        }
                    }
                }

                // Color Theme Picker
                NeoBrutalSurface(backgroundColor = CardSurface) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "CARD COLOR",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkBlack,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            StreakColor.entries.forEach { color ->
                                val selected = color == selectedColor
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(color.accent)
                                        .border(
                                            width = if (selected) 3.5.dp else 2.dp,
                                            color = InkBlack,
                                            shape = RoundedCornerShape(12.dp),
                                        )
                                        .clickable { selectedColor = color }
                                        .testTag("color_option_${color.name}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "${color.label} selected",
                                            tint = InkBlack,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Custom Icon Picker
                NeoBrutalSurface(backgroundColor = CardSurface) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "CUSTOM ICON",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkBlack,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StreakIcon.entries.forEach { icon ->
                                val selected = icon == selectedIcon
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) selectedColor.accent else CreamBackground)
                                        .border(
                                            width = if (selected) 3.dp else 2.dp,
                                            color = InkBlack,
                                            shape = RoundedCornerShape(12.dp),
                                        )
                                        .clickable { selectedIcon = icon }
                                        .testTag("icon_option_${icon.name}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = icon.vector,
                                        contentDescription = icon.label,
                                        tint = InkBlack,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Starting Point Selector (Old Start Date)
                NeoBrutalSurface(backgroundColor = CardSurface) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "STARTING POINT (OLD START DATE)",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkBlack,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            startOptions.forEach { (label, millis) ->
                                val selected = millis == selectedStartedAt
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) BrightYellow else CreamBackground)
                                        .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
                                        .clickable { selectedStartedAt = millis }
                                        .padding(horizontal = 12.dp, vertical = 10.dp)
                                        .testTag("start_option_${label.lowercase().replace(" ", "_")}"),
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = InkBlack,
                                    )
                                }
                            }
                        }
                    }
                }

                // Milestone Goal Selector
                NeoBrutalSurface(backgroundColor = CardSurface) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "MILESTONE GOAL",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkBlack,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            milestoneOptions.forEach { days ->
                                val selected = days == selectedMilestone
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) LimeGreen else CreamBackground)
                                        .border(2.dp, InkBlack, RoundedCornerShape(10.dp))
                                        .clickable { selectedMilestone = days }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("milestone_option_$days"),
                                ) {
                                    Text(
                                        text = "$days DAYS",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = InkBlack,
                                    )
                                }
                            }
                        }
                    }
                }

                NeoBrutalButton(
                    text = if (isMutating) "SAVING..." else "START NEW STREAK",
                    leadingIcon = Icons.Outlined.Add,
                    containerColor = BrightYellow,
                    enabled = !isMutating,
                    onClick = {
                        val trimmed = title.trim()
                        if (trimmed.isEmpty()) {
                            validationError = "Please enter a streak name."
                        } else {
                            viewModel.createStreak(
                                title = trimmed,
                                color = selectedColor,
                                icon = selectedIcon,
                                milestoneDays = selectedMilestone,
                                startedAtMillis = selectedStartedAt,
                                onSuccess = onBack,
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_streak_submit_button"),
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
