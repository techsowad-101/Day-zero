package com.example.model

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FitnessCenter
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
import java.time.Duration
import java.time.Instant
import java.time.Period
import java.time.ZoneId
import java.time.ZonedDateTime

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
    BOOK("Study", Icons.AutoMirrored.Outlined.MenuBook),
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
data class UserProfile(
    val userId: String = "local_user",
    val seededDefaults: Boolean = false,
    val showSeconds: Boolean = true,
    val defaultMilestoneDays: Long = 30L,
)

@Keep
data class Streak(
    val id: String = "",
    val userId: String = "local_user",
    val title: String = "",
    val colorKey: String = StreakColor.BLUE.name,
    val iconKey: String = StreakIcon.STAR.name,
    val startedAtMillis: Long = 0L,
    val milestoneDays: Long = 30L,
    val bestDurationMillis: Long = 0L,
    val restartCount: Long = 0L,
    val featured: Boolean = false,
) {
    val streakColor: StreakColor get() = StreakColor.fromKey(colorKey)
    val streakIcon: StreakIcon get() = StreakIcon.fromKey(iconKey)
}

@Keep
data class StreakHistoryEntry(
    val id: String = "",
    val userId: String = "local_user",
    val streakId: String = "",
    val streakTitle: String = "",
    val colorKey: String = StreakColor.BLUE.name,
    val iconKey: String = StreakIcon.STAR.name,
    val durationMillis: Long = 0L,
    val daysAchieved: Long = 0L,
    val startedAtMillis: Long = 0L,
    val endedAtMillis: Long = 0L,
    val note: String? = null,
) {
    val streakColor: StreakColor get() = StreakColor.fromKey(colorKey)
    val streakIcon: StreakIcon get() = StreakIcon.fromKey(iconKey)
}

data class PreciseDuration(
    val years: Long,
    val months: Long,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val totalMillis: Long,
)

fun calculatePreciseDuration(startedAtMillis: Long, nowMillis: Long): PreciseDuration {
    val elapsed = (nowMillis - startedAtMillis).coerceAtLeast(0L)
    if (elapsed == 0L) {
        return PreciseDuration(0, 0, 0, 0, 0, 0, 0)
    }

    val zone = ZoneId.systemDefault()
    val startInstant = Instant.ofEpochMilli(startedAtMillis)
    val nowInstant = Instant.ofEpochMilli(nowMillis)
    val startZdt = ZonedDateTime.ofInstant(startInstant, zone)
    val nowZdt = ZonedDateTime.ofInstant(nowInstant, zone)

    val period = Period.between(startZdt.toLocalDate(), nowZdt.toLocalDate())
    var years = period.years.toLong()
    var months = period.months.toLong()
    var days = period.days.toLong()

    var tempZdt = startZdt.plusYears(years).plusMonths(months).plusDays(days)
    if (tempZdt.isAfter(nowZdt)) {
        if (months > 0) {
            months -= 1
        } else if (years > 0) {
            years -= 1
            months = 11
        }
        tempZdt = startZdt.plusYears(years).plusMonths(months).plusDays(days)
        val dPeriod = Period.between(tempZdt.toLocalDate(), nowZdt.toLocalDate())
        days = dPeriod.days.toLong()
        tempZdt = tempZdt.plusDays(days)
    }

    val duration = Duration.between(tempZdt, nowZdt)
    val totalSeconds = maxOf(0L, duration.seconds)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return PreciseDuration(
        years = maxOf(0L, years),
        months = maxOf(0L, months),
        days = maxOf(0L, days),
        hours = hours,
        minutes = minutes,
        seconds = seconds,
        totalMillis = elapsed,
    )
}

fun computeDurationBreakdown(startedAtMillis: Long, nowMillis: Long): PreciseDuration =
    calculatePreciseDuration(startedAtMillis, nowMillis)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
