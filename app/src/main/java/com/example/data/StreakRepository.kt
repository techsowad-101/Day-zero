package com.example.data

import android.content.Context
import com.example.model.Streak
import com.example.model.StreakColor
import com.example.model.StreakHistoryEntry
import com.example.model.StreakIcon
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.math.max

class StreakRepository(private val database: AppDatabase) {

    constructor(context: Context) : this(AppDatabase.getInstance(context))

    private val streakDao = database.streakDao()
    private val historyDao = database.historyDao()
    private val profileDao = database.userProfileDao()

    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        profileDao.observeProfile().map { entity ->
            if (entity == null) null
            else UserProfile(
                userId = userId,
                seededDefaults = entity.seededDefaults,
                showSeconds = entity.showSeconds,
                defaultMilestoneDays = entity.defaultMilestoneDays,
            )
        }

    fun observeStreaks(userId: String): Flow<List<Streak>> =
        streakDao.observeStreaks().map { entities ->
            entities.map { e ->
                Streak(
                    id = e.id,
                    userId = userId,
                    title = e.title,
                    colorKey = e.colorKey,
                    iconKey = e.iconKey,
                    startedAtMillis = e.startedAtMillis,
                    milestoneDays = e.milestoneDays,
                    bestDurationMillis = e.bestDurationMillis,
                    restartCount = e.restartCount,
                    featured = e.featured,
                )
            }
        }

    fun observeHistory(userId: String): Flow<List<StreakHistoryEntry>> =
        historyDao.observeHistory().map { entities ->
            entities.map { e ->
                StreakHistoryEntry(
                    id = e.id,
                    userId = userId,
                    streakId = e.streakId,
                    streakTitle = e.streakTitle,
                    colorKey = e.colorKey,
                    iconKey = e.iconKey,
                    durationMillis = e.durationMillis,
                    daysAchieved = e.daysAchieved,
                    startedAtMillis = e.startedAtMillis,
                    endedAtMillis = e.endedAtMillis,
                    note = e.note,
                )
            }
        }

    suspend fun ensureInitializedAndSeeded(userId: String): Result<Unit> {
        return try {
            val profile = profileDao.observeProfile()
            // If needed, seed initial profile & starter streaks
            // We can check if any streaks exist
            // Let's check via a simple query or upsert profile
            val defaultProfile = UserProfileEntity(id = "default_user", seededDefaults = true)
            profileDao.upsertProfile(defaultProfile)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreStarterStreaks(userId: String): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val starters = starterStreakEntities(now)
            starters.forEach { streakDao.insertStreak(it) }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createStreak(
        userId: String,
        title: String,
        color: StreakColor,
        icon: StreakIcon,
        milestoneDays: Long,
        currentStreaks: List<Streak>,
        makeFeatured: Boolean = true,
    ): Result<Unit> {
        return try {
            val cleanTitle = title.trim()
            require(cleanTitle.length in 1..50) { "Streak name must be 1 to 50 characters." }
            require(milestoneDays in 1L..3650L) { "Milestone days must be between 1 and 3650." }

            val now = System.currentTimeMillis()
            if (makeFeatured) {
                currentStreaks.filter { it.featured }.forEach { prev ->
                    val updatedPrev = StreakEntity(
                        id = prev.id,
                        title = prev.title,
                        colorKey = prev.colorKey,
                        iconKey = prev.iconKey,
                        startedAtMillis = prev.startedAtMillis,
                        milestoneDays = prev.milestoneDays,
                        bestDurationMillis = prev.bestDurationMillis,
                        restartCount = prev.restartCount,
                        featured = false,
                    )
                    streakDao.updateStreak(updatedPrev)
                }
            }

            val newId = UUID.randomUUID().toString()
            val newEntity = StreakEntity(
                id = newId,
                title = cleanTitle,
                colorKey = color.name,
                iconKey = icon.name,
                startedAtMillis = now,
                milestoneDays = milestoneDays,
                bestDurationMillis = 0L,
                restartCount = 0L,
                featured = makeFeatured,
            )
            streakDao.insertStreak(newEntity)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setFeaturedStreak(
        userId: String,
        targetStreakId: String,
        currentStreaks: List<Streak>,
    ): Result<Unit> {
        return try {
            currentStreaks.forEach { streak ->
                val shouldFeature = streak.id == targetStreakId
                if (streak.featured != shouldFeature) {
                    val updated = StreakEntity(
                        id = streak.id,
                        title = streak.title,
                        colorKey = streak.colorKey,
                        iconKey = streak.iconKey,
                        startedAtMillis = streak.startedAtMillis,
                        milestoneDays = streak.milestoneDays,
                        bestDurationMillis = streak.bestDurationMillis,
                        restartCount = streak.restartCount,
                        featured = shouldFeature,
                    )
                    streakDao.updateStreak(updated)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restartStreak(
        userId: String,
        streak: Streak,
        nowMillis: Long,
        note: String?,
    ): Result<Unit> {
        return try {
            val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }?.take(200)
            val safeEnd = max(nowMillis, streak.startedAtMillis)
            val elapsed = (safeEnd - streak.startedAtMillis).coerceAtLeast(0L)
            val daysAchieved = elapsed / 86_400_000L
            val newBest = max(streak.bestDurationMillis, elapsed)

            val historyId = UUID.randomUUID().toString()
            val historyEntry = HistoryEntity(
                id = historyId,
                streakId = streak.id,
                streakTitle = streak.title.take(50).ifBlank { "Streak" },
                colorKey = streak.streakColor.name,
                iconKey = streak.streakIcon.name,
                durationMillis = elapsed,
                daysAchieved = daysAchieved,
                startedAtMillis = streak.startedAtMillis,
                endedAtMillis = safeEnd,
                note = cleanNote,
            )
            historyDao.insertHistory(historyEntry)

            val updatedStreak = StreakEntity(
                id = streak.id,
                title = streak.title,
                colorKey = streak.colorKey,
                iconKey = streak.iconKey,
                startedAtMillis = safeEnd,
                milestoneDays = streak.milestoneDays,
                bestDurationMillis = newBest,
                restartCount = streak.restartCount + 1L,
                featured = streak.featured,
            )
            streakDao.updateStreak(updatedStreak)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteStreak(userId: String, streakId: String): Result<Unit> {
        return try {
            streakDao.deleteStreak(streakId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHistoryEntry(userId: String, historyId: String): Result<Unit> {
        return try {
            historyDao.deleteHistory(historyId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        userId: String,
        showSeconds: Boolean,
        defaultMilestoneDays: Long,
    ): Result<Unit> {
        return try {
            val profile = UserProfileEntity(
                id = "default_user",
                seededDefaults = true,
                showSeconds = showSeconds,
                defaultMilestoneDays = defaultMilestoneDays,
            )
            profileDao.upsertProfile(profile)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun starterStreakEntities(nowMillis: Long): List<StreakEntity> {
        val day24Offset = ((24L * 86_400L) + (8L * 3_600L) + (32L * 60L) + 15L) * 1000L
        val day11Offset = ((11L * 86_400L) + (4L * 3_600L) + (12L * 60L)) * 1000L
        val day16Offset = ((16L * 86_400L) + (14L * 3_600L) + (5L * 60L)) * 1000L
        val day5Offset = ((5L * 86_400L) + (2L * 3_600L) + (40L * 60L)) * 1000L

        return listOf(
            StreakEntity(
                id = UUID.randomUUID().toString(),
                title = "Study Focus",
                colorKey = StreakColor.BLUE.name,
                iconKey = StreakIcon.BOOK.name,
                startedAtMillis = nowMillis - day24Offset,
                milestoneDays = 30L,
                bestDurationMillis = day24Offset,
                restartCount = 0L,
                featured = true,
            ),
            StreakEntity(
                id = UUID.randomUUID().toString(),
                title = "No Social Media",
                colorKey = StreakColor.PINK.name,
                iconKey = StreakIcon.NO_PHONE.name,
                startedAtMillis = nowMillis - day11Offset,
                milestoneDays = 21L,
                bestDurationMillis = day11Offset,
                restartCount = 0L,
                featured = false,
            ),
            StreakEntity(
                id = UUID.randomUUID().toString(),
                title = "Fitness",
                colorKey = StreakColor.GREEN.name,
                iconKey = StreakIcon.FITNESS.name,
                startedAtMillis = nowMillis - day16Offset,
                milestoneDays = 30L,
                bestDurationMillis = day16Offset,
                restartCount = 0L,
                featured = false,
            ),
            StreakEntity(
                id = UUID.randomUUID().toString(),
                title = "Personal Goals",
                colorKey = StreakColor.YELLOW.name,
                iconKey = StreakIcon.STAR.name,
                startedAtMillis = nowMillis - day5Offset,
                milestoneDays = 14L,
                bestDurationMillis = day5Offset,
                restartCount = 0L,
                featured = false,
            ),
        )
    }
}
