package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "streaks")
data class StreakEntity(
    @PrimaryKey val id: String,
    val title: String,
    val colorKey: String,
    val iconKey: String,
    val startedAtMillis: Long,
    val milestoneDays: Long,
    val bestDurationMillis: Long,
    val restartCount: Long,
    val featured: Boolean,
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey val id: String,
    val streakId: String,
    val streakTitle: String,
    val colorKey: String,
    val iconKey: String,
    val durationMillis: Long,
    val daysAchieved: Long,
    val startedAtMillis: Long,
    val endedAtMillis: Long,
    val note: String?,
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "default_user",
    val seededDefaults: Boolean = false,
    val showSeconds: Boolean = true,
    val defaultMilestoneDays: Long = 30L,
)

@Dao
interface StreakDao {
    @Query("SELECT * FROM streaks ORDER BY featured DESC, startedAtMillis ASC")
    fun observeStreaks(): Flow<List<StreakEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreak(streak: StreakEntity)

    @Update
    suspend fun updateStreak(streak: StreakEntity)

    @Query("DELETE FROM streaks WHERE id = :id")
    suspend fun deleteStreak(id: String)

    @Query("DELETE FROM streaks")
    suspend fun deleteAllStreaks()
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY endedAtMillis DESC")
    fun observeHistory(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: HistoryEntity)

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun deleteHistory(id: String)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 'default_user'")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)
}

@Database(
    entities = [StreakEntity::class, HistoryEntity::class, UserProfileEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun streakDao(): StreakDao
    abstract fun historyDao(): HistoryDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "streakup.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
