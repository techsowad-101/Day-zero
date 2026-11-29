package com.example.model

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PhonelinkErase
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.BrightYellow
import com.example.ui.theme.CoralOrange
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.HotPink
import com.example.ui.theme.LimeGreen
import com.example.ui.theme.SoftPurple
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class StreakColor(
    val label: String,
    val accent: Color,
) {
    BLUE("Blue", ElectricBlue),
    PINK("Pink", HotPink),
    GREEN("Green", LimeGreen),
    YELLOW("Yellow", BrightYellow),
    PURPLE("Purple", SoftPurple),
    ORANGE("Orange", CoralOrange);

    companion object {
        fun fromKey(raw: String?): StreakColor =
            entries.firstOrNull { it.name == raw } ?: BLUE
    }
}

enum class StreakIcon(
    val label: String,
    val vector: ImageVector,
) {
    BOOK("Study", Icons.Outlined.MenuBook),
    NO_PHONE("Focus", Icons.Outlined.PhonelinkErase),
    FITNESS("Fitness", Icons.Outlined.FitnessCenter),
    STAR("Goals", Icons.Outlined.StarBorder),
    BOLT("Energy", Icons.Outlined.Bolt),
    HEART("Health", Icons.Outlined.FavoriteBorder),
    CODE("Build", Icons.Outlined.Code),
    PALETTE("Create", Icons.Outlined.Brush);

    companion object {
        fun fromKey(raw: String?): StreakIcon =
            entries.firstOrNull { it.name == raw } ?: STAR
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    val userId: String = "",
    val seededDefaults: Boolean = false,
    val showSeconds: Boolean = true,
    val defaultMilestoneDays: Long = 30L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Streak(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val colorKey: String = StreakColor.BLUE.name,
    val iconKey: String = StreakIcon.STAR.name,
    val startedAtMillis: Long = 0L,
    val milestoneDays: Long = 30L,
    val bestDurationMillis: Long = 0L,
    val restartCount: Long = 0L,
    val featured: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val streakColor: StreakColor get() = StreakColor.fromKey(colorKey)
    val streakIcon: StreakIcon get() = StreakIcon.fromKey(iconKey)
}

@Keep
@IgnoreExtraProperties
data class StreakHistoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val streakId: String = "",
    val streakTitle: String = "",
    val colorKey: String = StreakColor.BLUE.name,
    val iconKey: String = StreakIcon.STAR.name,
    val durationMillis: Long = 0L,
    val daysAchieved: Long = 0L,
    val startedAtMillis: Long = 0L,
    val endedAtMillis: Long = 0L,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val streakColor: StreakColor get() = StreakColor.fromKey(colorKey)
    val streakIcon: StreakIcon get() = StreakIcon.fromKey(iconKey)
}

data class DurationBreakdown(
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val totalMillis: Long,
)

fun computeDurationBreakdown(startedAtMillis: Long, nowMillis: Long): DurationBreakdown {
    val elapsed = (nowMillis - startedAtMillis).coerceAtLeast(0L)
    val totalSeconds = elapsed / 1000L
    val days = totalSeconds / 86_400L
    val hours = (totalSeconds % 86_400L) / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L
    return DurationBreakdown(
        days = days,
        hours = hours,
        minutes = minutes,
        seconds = seconds,
        totalMillis = elapsed,
    )
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
