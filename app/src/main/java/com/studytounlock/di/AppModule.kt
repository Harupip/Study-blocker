package com.studytounlock.di

import android.content.Context
import androidx.room.Room
import com.studytounlock.data.local.AppLaunchAttemptDao
import com.studytounlock.data.local.BlockScheduleDao
import com.studytounlock.data.local.BlockedAppDao
import com.studytounlock.data.local.QuestionDao
import com.studytounlock.data.local.QuestionSetDao
import com.studytounlock.data.local.ReviewSessionDao
import com.studytounlock.data.local.StudyToUnlockDatabase
import com.studytounlock.data.local.UnlockSessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): StudyToUnlockDatabase =
        Room.databaseBuilder(
            context,
            StudyToUnlockDatabase::class.java,
            "study_to_unlock.db",
        ).addMigrations(StudyToUnlockDatabase.MIGRATION_1_2).build()

    @Provides
    fun provideBlockedAppDao(db: StudyToUnlockDatabase): BlockedAppDao = db.blockedAppDao()

    @Provides
    fun provideBlockScheduleDao(db: StudyToUnlockDatabase): BlockScheduleDao = db.blockScheduleDao()

    @Provides
    fun provideQuestionSetDao(db: StudyToUnlockDatabase): QuestionSetDao = db.questionSetDao()

    @Provides
    fun provideQuestionDao(db: StudyToUnlockDatabase): QuestionDao = db.questionDao()

    @Provides
    fun provideReviewSessionDao(db: StudyToUnlockDatabase): ReviewSessionDao = db.reviewSessionDao()

    @Provides
    fun provideUnlockSessionDao(db: StudyToUnlockDatabase): UnlockSessionDao = db.unlockSessionDao()

    @Provides
    fun provideAppLaunchAttemptDao(db: StudyToUnlockDatabase): AppLaunchAttemptDao = db.appLaunchAttemptDao()
}
