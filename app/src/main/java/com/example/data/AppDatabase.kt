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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "streaks")
data class StreakEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String = "",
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
    val ringPresetColor: String = "GREEN",
    val customRingColorArgb: Long = 0xFF30D158L,
    val ringThicknessDp: Float = 14f,
    val ringGlowIntensity: Float = 0.65f,
    val ringAnimationSpeed: Float = 1.0f,
    val ringBackgroundOpacity: Float = 0.18f,
)

@Dao
interface StreakDao {
    @Query("SELECT * FROM streaks ORDER BY featured DESC, startedAtMillis ASC")
    fun observeStreaks(): Flow<List<StreakEntity>>

    @Query("SELECT COUNT(*) FROM streaks")
    suspend fun getStreakCount(): Int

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

    @Query("SELECT * FROM user_profile WHERE id = 'default_user' LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE streaks ADD COLUMN description TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN ringPresetColor TEXT NOT NULL DEFAULT 'GREEN'")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN customRingColorArgb INTEGER NOT NULL DEFAULT 4281389400")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN ringThicknessDp REAL NOT NULL DEFAULT 14.0")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN ringGlowIntensity REAL NOT NULL DEFAULT 0.65")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN ringAnimationSpeed REAL NOT NULL DEFAULT 1.0")
        db.execSQL("ALTER TABLE user_profile ADD COLUMN ringBackgroundOpacity REAL NOT NULL DEFAULT 0.18")
    }
}

@Database(
    entities = [StreakEntity::class, HistoryEntity::class, UserProfileEntity::class],
    version = 2,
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
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
