package com.studytounlock.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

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
    version = 1,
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
}
