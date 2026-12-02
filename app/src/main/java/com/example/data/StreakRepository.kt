package com.example.data

import android.content.Context
import com.example.model.RingAppearance
import com.example.model.RingPresetColor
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
                ringAppearance = RingAppearance(
                    preset = RingPresetColor.fromKey(entity.ringPresetColor),
                    customColorArgb = entity.customRingColorArgb,
                    thicknessDp = entity.ringThicknessDp,
                    glowIntensity = entity.ringGlowIntensity,
                    animationSpeed = entity.ringAnimationSpeed,
                    backgroundOpacity = entity.ringBackgroundOpacity,
                ),
            )
        }

    fun observeStreaks(userId: String): Flow<List<Streak>> =
        streakDao.observeStreaks().map { entities ->
            entities.map { e ->
                Streak(
                    id = e.id,
                    userId = userId,
                    title = e.title,
                    description = e.description,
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
            val existingProfile = profileDao.getProfileOnce()
            if (existingProfile == null) {
                val defaultProfile = UserProfileEntity(id = "default_user", seededDefaults = true)
                profileDao.upsertProfile(defaultProfile)
                if (streakDao.getStreakCount() == 0) {
                    val now = System.currentTimeMillis()
                    starterStreakEntities(now).forEach { streakDao.insertStreak(it) }
                }
            }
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
        description: String,
        color: StreakColor,
        icon: StreakIcon,
        milestoneDays: Long,
        startedAtMillis: Long,
        currentStreaks: List<Streak>,
        makeFeatured: Boolean = true,
    ): Result<Unit> {
        return try {
            val cleanTitle = title.trim()
            val cleanDescription = description.trim().take(200)
            require(cleanTitle.length in 1..50) { "Streak name must be 1 to 50 characters." }
            require(milestoneDays in 1L..3650L) { "Milestone days must be between 1 and 3650." }

            if (makeFeatured) {
                currentStreaks.filter { it.featured }.forEach { prev ->
                    val updatedPrev = StreakEntity(
                        id = prev.id,
                        title = prev.title,
                        description = prev.description,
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
                description = cleanDescription,
                colorKey = color.name,
                iconKey = icon.name,
                startedAtMillis = startedAtMillis,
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
                        description = streak.description,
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
                description = streak.description,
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
            val current = profileDao.getProfileOnce() ?: UserProfileEntity(id = "default_user", seededDefaults = true)
            profileDao.upsertProfile(
                current.copy(
                    seededDefaults = true,
                    showSeconds = showSeconds,
                    defaultMilestoneDays = defaultMilestoneDays,
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateRingAppearance(ringAppearance: RingAppearance): Result<Unit> {
        return try {
            val current = profileDao.getProfileOnce() ?: UserProfileEntity(id = "default_user", seededDefaults = true)
            profileDao.upsertProfile(
                current.copy(
                    seededDefaults = true,
                    ringPresetColor = ringAppearance.preset.name,
                    customRingColorArgb = ringAppearance.customColorArgb,
                    ringThicknessDp = ringAppearance.thicknessDp.coerceIn(6f, 24f),
                    ringGlowIntensity = ringAppearance.glowIntensity.coerceIn(0f, 1f),
                    ringAnimationSpeed = ringAppearance.animationSpeed.coerceIn(0.25f, 2.0f),
                    ringBackgroundOpacity = ringAppearance.backgroundOpacity.coerceIn(0.05f, 0.60f),
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun starterStreakEntities(nowMillis: Long): List<StreakEntity> {
        val day7Offset = ((7L * 86_400L) + (8L * 3_600L) + (32L * 60L) + 45L) * 1000L
        val day11Offset = ((11L * 86_400L) + (4L * 3_600L) + (12L * 60L)) * 1000L

        return listOf(
            StreakEntity(
                id = UUID.randomUUID().toString(),
                title = "Clean Focus",
                description = "Daily clarity and unbreakable self-control.",
                colorKey = StreakColor.GREEN.name,
                iconKey = StreakIcon.BOLT.name,
                startedAtMillis = nowMillis - day7Offset,
                milestoneDays = 30L,
                bestDurationMillis = day7Offset,
                restartCount = 0L,
                featured = true,
            ),
            StreakEntity(
                id = UUID.randomUUID().toString(),
                title = "No Social Media",
                description = "Stay present and avoid mindless scrolling.",
                colorKey = StreakColor.CYAN.name,
                iconKey = StreakIcon.NO_PHONE.name,
                startedAtMillis = nowMillis - day11Offset,
                milestoneDays = 21L,
                bestDurationMillis = day11Offset,
                restartCount = 0L,
                featured = false,
            ),
        )
    }
}
