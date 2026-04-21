package com.studytounlock.data.repository

import com.studytounlock.core.model.BlockedAppSummary
import com.studytounlock.core.model.DashboardSummary
import com.studytounlock.data.local.AppLaunchAttemptDao
import com.studytounlock.data.local.AppLaunchAttemptEntity
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsRepository @Inject constructor(
    private val appLaunchAttemptDao: AppLaunchAttemptDao,
) {
    suspend fun recordAttempt(
        packageName: String,
        appName: String,
        wasBlocked: Boolean,
        challengePresented: Boolean,
        challengePassed: Boolean,
        unlockDurationMinutes: Int? = null,
    ) {
        appLaunchAttemptDao.insert(
            AppLaunchAttemptEntity(
                packageName = packageName,
                appName = appName,
                attemptedAt = Instant.now().toEpochMilli(),
                wasBlocked = wasBlocked,
                challengePresented = challengePresented,
                challengePassed = challengePassed,
                unlockDurationMinutes = unlockDurationMinutes,
            ),
        )
    }

    suspend fun buildSummary(): DashboardSummary = DashboardSummary(
        totalBlockedAttempts = appLaunchAttemptDao.totalBlockedAttempts(),
        passedReviews = appLaunchAttemptDao.totalPassedReviews(),
        failedReviews = appLaunchAttemptDao.totalFailedReviews(),
        totalMinutesUnlocked = appLaunchAttemptDao.totalUnlockedMinutes(),
        mostBlockedApps = appLaunchAttemptDao.topBlockedApps().map {
            BlockedAppSummary(
                packageName = it.packageName,
                appName = it.appName,
                attemptCount = it.attemptCount,
            )
        },
    )
}
