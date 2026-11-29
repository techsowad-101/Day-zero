package com.example.data

import android.content.Context
import com.example.R
import com.example.model.Streak
import com.example.model.StreakColor
import com.example.model.StreakHistoryEntry
import com.example.model.StreakIcon
import com.example.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.max

class StreakRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeStreaks(userId: String): Flow<List<Streak>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/streaks"
        emitAll(
            db.collection("users").document(userId).collection("streaks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Streak::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<Streak> { it.featured }
                            .thenBy { it.startedAtMillis }
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeHistory(userId: String): Flow<List<StreakHistoryEntry>> = flow {
        if (userId.isBlank()) return@flow
        val path = "users/$userId/history"
        emitAll(
            db.collection("users").document(userId).collection("history")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StreakHistoryEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.endedAtMillis }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureInitializedAndSeeded(userId: String): Result<Unit> {
        val profilePath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userDoc = db.collection("users").document(uid)
            val snap = userDoc.get().await()
            if (snap.exists()) {
                return Result.success(Unit)
            }

            val existingStreaks = userDoc.collection("streaks").get().await()
            val batch = db.batch()
            val profilePayload = mapOf(
                "userId" to uid,
                "seededDefaults" to true,
                "showSeconds" to true,
                "defaultMilestoneDays" to 30L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(userDoc, profilePayload)

            if (existingStreaks.isEmpty) {
                val now = System.currentTimeMillis()
                starterStreakPayloads(uid, now).forEach { payload ->
                    val streakRef = userDoc.collection("streaks").document()
                    batch.set(streakRef, payload)
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profilePath)
            Result.failure(e)
        }
    }

    suspend fun restoreStarterStreaks(userId: String): Result<Unit> {
        val path = "users/$userId/streaks"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val now = System.currentTimeMillis()
            val userDoc = db.collection("users").document(uid)
            val existing = userDoc.collection("streaks").get().await()
            val hasFeatured = existing.documents.any { it.getBoolean("featured") == true }
            val batch = db.batch()
            starterStreakPayloads(uid, now).forEachIndexed { index, payload ->
                val adjusted = if (hasFeatured && index == 0) {
                    payload.toMutableMap().apply { put("featured", false) }
                } else {
                    payload
                }
                val ref = userDoc.collection("streaks").document()
                batch.set(ref, adjusted)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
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
        var docPath = "users/$userId/streaks"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val cleanTitle = title.trim()
            require(cleanTitle.length in 1..50) { "Streak name must be 1 to 50 characters." }
            require(milestoneDays in 1L..3650L) { "Milestone days must be between 1 and 3650." }

            val now = System.currentTimeMillis()
            val streaksCol = db.collection("users").document(uid).collection("streaks")
            val newRef = streaksCol.document()
            docPath = newRef.path

            val batch = db.batch()
            if (makeFeatured) {
                currentStreaks.filter { it.featured }.forEach { prev ->
                    batch.update(
                        streaksCol.document(prev.id),
                        mapOf(
                            "featured" to false,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "colorKey" to color.name,
                "iconKey" to icon.name,
                "startedAtMillis" to now,
                "milestoneDays" to milestoneDays,
                "bestDurationMillis" to 0L,
                "restartCount" to 0L,
                "featured" to makeFeatured,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.set(newRef, payload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setFeaturedStreak(
        userId: String,
        targetStreakId: String,
        currentStreaks: List<Streak>,
    ): Result<Unit> {
        val path = "users/$userId/streaks/$targetStreakId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(targetStreakId.isNotBlank()) { "Target streak ID must not be blank." }
            val streaksCol = db.collection("users").document(uid).collection("streaks")
            val batch = db.batch()
            currentStreaks.forEach { streak ->
                val shouldFeature = streak.id == targetStreakId
                if (streak.featured != shouldFeature) {
                    batch.update(
                        streaksCol.document(streak.id),
                        mapOf(
                            "featured" to shouldFeature,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun restartStreak(
        userId: String,
        streak: Streak,
        nowMillis: Long,
        note: String?,
    ): Result<Unit> {
        val path = "users/$userId/streaks/${streak.id}"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(streak.id.isNotBlank()) { "Streak ID must not be blank." }

            val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }?.take(200)
            val safeEnd = max(nowMillis, streak.startedAtMillis)
            val elapsed = (safeEnd - streak.startedAtMillis).coerceAtLeast(0L)
            val daysAchieved = elapsed / 86_400_000L
            val newBest = max(streak.bestDurationMillis, elapsed)

            val userDoc = db.collection("users").document(uid)
            val streakRef = userDoc.collection("streaks").document(streak.id)
            val historyRef = userDoc.collection("history").document()

            val historyPayload = mapOf(
                "userId" to uid,
                "streakId" to streak.id,
                "streakTitle" to streak.title.take(50).ifBlank { "Streak" },
                "colorKey" to streak.streakColor.name,
                "iconKey" to streak.streakIcon.name,
                "durationMillis" to elapsed,
                "daysAchieved" to daysAchieved,
                "startedAtMillis" to streak.startedAtMillis,
                "endedAtMillis" to safeEnd,
                "note" to cleanNote,
                "createdAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null } as Map<String, Any>

            val batch = db.batch()
            batch.set(historyRef, historyPayload)
            batch.update(
                streakRef,
                mapOf(
                    "startedAtMillis" to safeEnd,
                    "bestDurationMillis" to newBest,
                    "restartCount" to (streak.restartCount + 1L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStreak(userId: String, streakId: String): Result<Unit> {
        val path = "users/$userId/streaks/$streakId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(streakId.isNotBlank()) { "Streak ID must not be blank." }
            db.collection("users").document(uid)
                .collection("streaks").document(streakId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHistoryEntry(userId: String, historyId: String): Result<Unit> {
        val path = "users/$userId/history/$historyId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(historyId.isNotBlank()) { "History ID must not be blank." }
            db.collection("users").document(uid)
                .collection("history").document(historyId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        userId: String,
        showSeconds: Boolean,
        defaultMilestoneDays: Long,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            require(defaultMilestoneDays in 1L..3650L) { "Default milestone must be 1..3650 days." }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "showSeconds" to showSeconds,
                        "defaultMilestoneDays" to defaultMilestoneDays,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private fun starterStreakPayloads(uid: String, nowMillis: Long): List<Map<String, Any>> {
        val day24Offset = ((24L * 86_400L) + (8L * 3_600L) + (32L * 60L) + 15L) * 1000L
        val day11Offset = ((11L * 86_400L) + (4L * 3_600L) + (12L * 60L)) * 1000L
        val day16Offset = ((16L * 86_400L) + (14L * 3_600L) + (5L * 60L)) * 1000L
        val day5Offset = ((5L * 86_400L) + (2L * 3_600L) + (40L * 60L)) * 1000L

        return listOf(
            mapOf(
                "userId" to uid,
                "title" to "Study Focus",
                "colorKey" to StreakColor.BLUE.name,
                "iconKey" to StreakIcon.BOOK.name,
                "startedAtMillis" to (nowMillis - day24Offset),
                "milestoneDays" to 30L,
                "bestDurationMillis" to day24Offset,
                "restartCount" to 0L,
                "featured" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
            mapOf(
                "userId" to uid,
                "title" to "No Social Media",
                "colorKey" to StreakColor.PINK.name,
                "iconKey" to StreakIcon.NO_PHONE.name,
                "startedAtMillis" to (nowMillis - day11Offset),
                "milestoneDays" to 21L,
                "bestDurationMillis" to day11Offset,
                "restartCount" to 0L,
                "featured" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
            mapOf(
                "userId" to uid,
                "title" to "Fitness",
                "colorKey" to StreakColor.GREEN.name,
                "iconKey" to StreakIcon.FITNESS.name,
                "startedAtMillis" to (nowMillis - day16Offset),
                "milestoneDays" to 30L,
                "bestDurationMillis" to day16Offset,
                "restartCount" to 0L,
                "featured" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
            mapOf(
                "userId" to uid,
                "title" to "Personal Goals",
                "colorKey" to StreakColor.YELLOW.name,
                "iconKey" to StreakIcon.STAR.name,
                "startedAtMillis" to (nowMillis - day5Offset),
                "milestoneDays" to 14L,
                "bestDurationMillis" to day5Offset,
                "restartCount" to 0L,
                "featured" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ),
        )
    }
}
