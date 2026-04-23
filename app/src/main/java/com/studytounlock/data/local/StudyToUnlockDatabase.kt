package com.studytounlock.data.local

import androidx.room.Database
import androidx.room.migration.Migration
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        BlockedAppEntity::class,
        BlockScheduleEntity::class,
        QuestionSetEntity::class,
        QuestionEntity::class,
        ReviewSessionEntity::class,
        UnlockSessionEntity::class,
        AppLaunchAttemptEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(RoomConverters::class)
abstract class StudyToUnlockDatabase : RoomDatabase() {
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun blockScheduleDao(): BlockScheduleDao
    abstract fun questionSetDao(): QuestionSetDao
    abstract fun questionDao(): QuestionDao
    abstract fun reviewSessionDao(): ReviewSessionDao
    abstract fun unlockSessionDao(): UnlockSessionDao
    abstract fun appLaunchAttemptDao(): AppLaunchAttemptDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    ALTER TABLE blocked_apps
                    ADD COLUMN block_mode TEXT NOT NULL DEFAULT 'TIMED_UNLOCK'
                    """.trimIndent(),
                )
            }
        }
    }
}
