package com.studytounlock.data.repository

import com.studytounlock.core.model.UnlockSessionStatus
import com.studytounlock.data.local.UnlockSessionDao
import com.studytounlock.data.local.UnlockSessionEntity
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnlockRepository @Inject constructor(
    private val unlockSessionDao: UnlockSessionDao,
    private val unlockExpiryScheduler: com.studytounlock.platform.blocking.UnlockExpiryScheduler,
) {
    suspend fun getActiveUnlock(packageName: String): UnlockSessionEntity? {
        expireIfNeeded()
        return unlockSessionDao.getActiveByPackage(packageName)
    }

    suspend fun grantUnlock(
        packageName: String,
        durationMinutes: Int,
        scorePercent: Int,
        questionSetId: Long? = null,
    ) {
        val now = Instant.now().toEpochMilli()
        val expiresAt = now + durationMinutes * 60_000L
        unlockSessionDao.insert(
            UnlockSessionEntity(
                packageName = packageName,
                startedAt = now,
                expiresAt = expiresAt,
                status = UnlockSessionStatus.ACTIVE,
                challengeMode = "MEMORY_REVIEW",
                scorePercent = scorePercent,
            ),
        )
        unlockExpiryScheduler.schedule(
            packageName = packageName,
            triggerAtMillis = expiresAt,
            unlockMinutes = durationMinutes,
            questionSetId = questionSetId,
        )
    }

    suspend fun expireIfNeeded() {
        unlockSessionDao.expireSessions(Instant.now().toEpochMilli())
    }
}
