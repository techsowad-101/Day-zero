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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.RingAppearance
import com.example.model.StreakColor
import com.example.model.StreakIcon
import com.example.model.UiState
import com.example.ui.StreakViewModel
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.RankSidebar
import com.example.ui.theme.AccentRed
import com.example.ui.theme.CharcoalElevated
import com.example.ui.theme.GlassBorderTop
import com.example.ui.theme.GlassSurfaceSolid
import com.example.ui.theme.GlassTextMuted
import com.example.ui.theme.GlassTextPrimary
import com.example.ui.theme.GlassTextSecondary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun NewStreakScreen(
    viewModel: StreakViewModel,
    onNavigateHome: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateSettings: () -> Unit,
    onBack: () -> Unit,
) {
    val isMutating by viewModel.isMutating.collectAsStateWithLifecycle()
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val streaksState by viewModel.streaksState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val ringColor = (profile?.ringAppearance ?: RingAppearance()).resolvedColor
    val defaultGoal = profile?.defaultMilestoneDays ?: 30L

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(StreakColor.GREEN) }
    var selectedIcon by remember { mutableStateOf(StreakIcon.STAR) }
    var selectedMilestone by remember(defaultGoal) { mutableLongStateOf(defaultGoal) }
    var validationError by remember { mutableStateOf<String?>(null) }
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

    val initialNow = remember { System.currentTimeMillis() }
    var selectedStartedAt by remember { mutableLongStateOf(initialNow) }
    var selectedPresetIndex by remember { mutableIntStateOf(0) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val startPresets = remember(initialNow) {
        listOf(
            "Right Now" to initialNow,
            "Yesterday" to (initialNow - 24 * 3600 * 1000L),
            "3 Days Ago" to (initialNow - 3 * 24 * 3600 * 1000L),
            "1 Week Ago" to (initialNow - 7 * 24 * 3600 * 1000L),
            "1 Month Ago" to (initialNow - 30L * 24 * 3600 * 1000L),
        )
    }
    val milestoneOptions = remember { listOf(7L, 21L, 30L, 60L, 100L) }

    val dateFormatter = remember { SimpleDateFormat("EEE, MMM dd, yyyy", Locale.getDefault()) }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    LiquidGlassBackground(accentColor = ringColor) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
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
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            LiquidGlassIconButton(
                                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                                onClick = onBack,
                                testTag = "new_streak_back_button",
                            )
                            Text(
                                text = "NEW STREAK",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.2.sp,
                                ),
                                color = PureWhite,
                            )
                        }

                        LiquidGlassIconButton(
                            icon = Icons.Outlined.Menu,
                            contentDescription = "Open Rank Sidebar",
                            onClick = { isSidebarOpen = true },
                            testTag = "new_streak_menu_button",
                        )
                    }

                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 600.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Title & Description Card
                        item {
                            LiquidGlassCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = "STREAK DETAILS",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp,
                                        ),
                                        color = GlassTextMuted,
                                    )
                                    OutlinedTextField(
                                        value = title,
                                        onValueChange = {
                                            if (it.length <= 50) {
                                                title = it
                                                validationError = null
                                            }
                                        },
                                        label = { Text("Streak Title") },
                                        placeholder = { Text("e.g., Daily Discipline, No Sugar", color = GlassTextMuted) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ringColor,
                                            unfocusedBorderColor = GlassBorderTop,
                                            focusedContainerColor = CharcoalElevated.copy(alpha = 0.7f),
                                            unfocusedContainerColor = CharcoalElevated.copy(alpha = 0.5f),
                                            focusedTextColor = GlassTextPrimary,
                                            unfocusedTextColor = GlassTextPrimary,
                                            focusedLabelColor = ringColor,
                                            unfocusedLabelColor = GlassTextMuted,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("streak_name_input"),
                                    )

                                    OutlinedTextField(
                                        value = description,
                                        onValueChange = { if (it.length <= 120) description = it },
                                        label = { Text("Description (Optional)") },
                                        placeholder = { Text("Why does this commitment matter?", color = GlassTextMuted) },
                                        singleLine = false,
                                        maxLines = 2,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ringColor,
                                            unfocusedBorderColor = GlassBorderTop,
                                            focusedContainerColor = CharcoalElevated.copy(alpha = 0.7f),
                                            unfocusedContainerColor = CharcoalElevated.copy(alpha = 0.5f),
                                            focusedTextColor = GlassTextPrimary,
                                            unfocusedTextColor = GlassTextPrimary,
                                            focusedLabelColor = ringColor,
                                            unfocusedLabelColor = GlassTextMuted,
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("streak_description_input"),
                                    )

                                    if (validationError != null) {
                                        Text(
                                            text = validationError!!,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = AccentRed,
                                        )
                                    }
                                }
                            }
                        }

                        // Icon Picker Card
                        item {
                            LiquidGlassCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = "SELECT ICON",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp,
                                        ),
                                        color = GlassTextMuted,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        StreakIcon.entries.forEach { iconOption ->
                                            val selected = iconOption == selectedIcon
                                            val shape = RoundedCornerShape(14.dp)
                                            Column(
                                                modifier = Modifier
                                                    .testTag("icon_option_${iconOption.name}")
                                                    .minimumInteractiveComponentSize()
                                                    .clip(shape)
                                                    .background(
                                                        if (selected) ringColor.copy(alpha = 0.2f)
                                                        else CharcoalElevated.copy(alpha = 0.65f),
                                                    )
                                                    .border(
                                                        width = if (selected) 1.5.dp else 1.dp,
                                                        color = if (selected) ringColor else GlassBorderTop,
                                                        shape = shape,
                                                    )
                                                    .clickable { selectedIcon = iconOption }
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                            ) {
                                                Icon(
                                                    imageVector = iconOption.vector,
                                                    contentDescription = iconOption.label,
                                                    tint = if (selected) ringColor else GlassTextSecondary,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                                Text(
                                                    text = iconOption.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (selected) PureWhite else GlassTextMuted,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Color Theme Picker Card
                        item {
                            LiquidGlassCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = "ACCENT COLOR",
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp,
                                        ),
                                        color = GlassTextMuted,
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        StreakColor.entries.forEach { color ->
                                            val selected = color == selectedColor
                                            Box(
                                                modifier = Modifier
                                                    .testTag("color_option_${color.name}")
                                                    .minimumInteractiveComponentSize()
                                                    .size(48.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(color.accent)
                                                    .border(
                                                        width = if (selected) 2.5.dp else 1.dp,
                                                        color = if (selected) PureWhite else GlassBorderTop,
                                                        shape = RoundedCornerShape(14.dp),
                                                    )
                                                    .clickable { selectedColor = color },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Check,
                                                        contentDescription = "${color.label} selected",
                                                        tint = ObsidianBg,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Milestone Goal Card
                        item {
                            LiquidGlassCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = "MILESTONE GOAL",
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
                                            val selected = days == selectedMilestone
                                            val shape = RoundedCornerShape(12.dp)
                                            Box(
                                                modifier = Modifier
                                                    .testTag("milestone_option_$days")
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
                                                    .clickable { selectedMilestone = days }
                                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = "$days Days",
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = if (selected) PureWhite else GlassTextSecondary,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Starting Date & Time (Quick presets + Custom Date & Time Picker)
                        item {
                            LiquidGlassCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    Text(
                                        text = "STARTING DATE & TIME",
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
                                        startPresets.forEachIndexed { index, (label, millis) ->
                                            val selected = selectedPresetIndex == index
                                            val shape = RoundedCornerShape(12.dp)
                                            Box(
                                                modifier = Modifier
                                                    .testTag("start_option_${label.lowercase().replace(" ", "_")}")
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
                                                    .clickable {
                                                        selectedPresetIndex = index
                                                        selectedStartedAt = if (index == 0) System.currentTimeMillis() else millis
                                                    }
                                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        fontWeight = FontWeight.Bold,
                                                    ),
                                                    color = if (selected) PureWhite else GlassTextSecondary,
                                                )
                                            }
                                        }
                                    }

                                    // Exact Custom Date & Time Buttons
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        LiquidGlassButton(
                                            text = dateFormatter.format(Date(selectedStartedAt)),
                                            icon = Icons.Outlined.CalendarToday,
                                            onClick = { showDatePicker = true },
                                            accentColor = GlassTextPrimary,
                                            testTag = "custom_date_button",
                                            modifier = Modifier.weight(1.35f),
                                        )
                                        LiquidGlassButton(
                                            text = timeFormatter.format(Date(selectedStartedAt)),
                                            icon = Icons.Outlined.AccessTime,
                                            onClick = { showTimePicker = true },
                                            accentColor = GlassTextPrimary,
                                            testTag = "custom_time_button",
                                            modifier = Modifier.weight(0.85f),
                                        )
                                    }
                                }
                            }
                        }

                        // Submit START JOURNEY Button
                        item {
                            Spacer(modifier = Modifier.height(4.dp))
                            LiquidGlassButton(
                                text = if (isMutating) "STARTING..." else "START JOURNEY",
                                icon = Icons.Outlined.PlayArrow,
                                onClick = {
                                    val trimmed = title.trim()
                                    if (trimmed.isEmpty()) {
                                        validationError = "Please enter a streak title."
                                    } else {
                                        val safeStart = if (selectedPresetIndex == 0) {
                                            System.currentTimeMillis()
                                        } else {
                                            selectedStartedAt.coerceAtMost(System.currentTimeMillis())
                                        }
                                        viewModel.createStreak(
                                            title = trimmed,
                                            description = description.trim(),
                                            color = selectedColor,
                                            icon = selectedIcon,
                                            milestoneDays = selectedMilestone,
                                            startedAtMillis = safeStart,
                                            onSuccess = onBack,
                                        )
                                    }
                                },
                                enabled = !isMutating,
                                accentColor = ringColor,
                                filled = true,
                                testTag = "create_streak_submit_button",
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }

                RankSidebar(
                    isOpen = isSidebarOpen,
                    currentBestDays = bestDays,
                    accentColor = ringColor,
                    onClose = { isSidebarOpen = false },
                    onNavigateHome = onNavigateHome,
                    onNavigateNewStreak = {},
                    onNavigateHistory = onNavigateHistory,
                    onNavigateSettings = onNavigateSettings,
                )
            }
        }
    }

    if (showDatePicker) {
        val currentNow = System.currentTimeMillis()
        val cal = remember(selectedStartedAt) {
            Calendar.getInstance().apply { timeInMillis = selectedStartedAt }
        }
        val initialUtcMidnight = remember(selectedStartedAt) {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                clear()
                set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
            }.timeInMillis
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialUtcMidnight,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= currentNow + 86_400_000L
                }
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { utcMillis ->
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = utcMillis
                            }
                            val merged = Calendar.getInstance().apply {
                                timeInMillis = selectedStartedAt
                                set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                            }
                            selectedStartedAt = merged.timeInMillis.coerceAtMost(System.currentTimeMillis())
                            selectedPresetIndex = -1
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("Set Date", color = ringColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = GlassTextMuted)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = GlassSurfaceSolid),
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = GlassSurfaceSolid,
                    selectedDayContainerColor = ringColor,
                    selectedDayContentColor = ObsidianBg,
                    todayDateBorderColor = ringColor,
                    todayContentColor = ringColor,
                ),
            )
        }
    }

    if (showTimePicker) {
        val cal = remember(selectedStartedAt) {
            Calendar.getInstance().apply { timeInMillis = selectedStartedAt }
        }
        val timePickerState = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = true,
        )
        Dialog(onDismissRequest = { showTimePicker = false }) {
            LiquidGlassCard(
                cornerRadius = 24.dp,
                elevated = true,
                accentRim = ringColor,
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = "SELECT START TIME",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = GlassTextPrimary,
                    )
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            selectorColor = ringColor,
                            clockDialColor = CharcoalElevated,
                            timeSelectorSelectedContainerColor = ringColor.copy(alpha = 0.25f),
                            timeSelectorSelectedContentColor = PureWhite,
                            timeSelectorUnselectedContainerColor = CharcoalElevated,
                            timeSelectorUnselectedContentColor = GlassTextSecondary,
                        ),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        TextButton(onClick = { showTimePicker = false }) {
                            Text("Cancel", color = GlassTextMuted)
                        }
                        TextButton(
                            onClick = {
                                val merged = Calendar.getInstance().apply {
                                    timeInMillis = selectedStartedAt
                                    set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                                    set(Calendar.MINUTE, timePickerState.minute)
                                    set(Calendar.SECOND, 0)
                                }
                                selectedStartedAt = merged.timeInMillis.coerceAtMost(System.currentTimeMillis())
                                selectedPresetIndex = -1
                                showTimePicker = false
                            },
                        ) {
                            Text("Apply", color = ringColor, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
