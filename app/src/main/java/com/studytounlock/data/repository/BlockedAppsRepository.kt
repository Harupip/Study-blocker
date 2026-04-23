package com.studytounlock.data.repository

import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.BlockType
import com.studytounlock.data.local.BlockScheduleDao
import com.studytounlock.data.local.BlockedAppDao
import com.studytounlock.data.local.BlockedAppEntity
import com.studytounlock.platform.blocking.UnlockExpirySchedulerContract
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class BlockedAppsRepository @Inject constructor(
    private val blockedAppDao: BlockedAppDao,
    private val blockScheduleDao: BlockScheduleDao,
    private val unlockExpiryScheduler: UnlockExpirySchedulerContract,
) {
    fun observeBlockedApps(): Flow<List<BlockedAppEntity>> = blockedAppDao.observeAll()

    suspend fun getRule(packageName: String): BlockedAppEntity? = blockedAppDao.getByPackage(packageName)

    suspend fun removeBlockedApp(packageName: String) {
        unlockExpiryScheduler.cancel(packageName)
        blockedAppDao.delete(packageName)
    }

    suspend fun upsertBlockedApp(
        packageName: String,
        appName: String,
        unlockDurationMinutes: Int,
        questionSetId: Long? = null,
        blockMode: AppBlockMode? = null,
    ) {
        val now = Instant.now().toEpochMilli()
        val existing = blockedAppDao.getByPackage(packageName)
        blockedAppDao.upsert(
            BlockedAppEntity(
                packageName = packageName,
                appName = appName,
                blockType = existing?.blockType ?: BlockType.ALWAYS,
                scheduleId = existing?.scheduleId,
                unlockDurationMinutes = unlockDurationMinutes,
                blockMode = blockMode ?: existing?.blockMode ?: AppBlockMode.TIMED_UNLOCK,
                difficulty = existing?.difficulty ?: 1,
                questionSetId = questionSetId ?: existing?.questionSetId,
                isEnabled = true,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now,
            ),
        )
    }

    suspend fun isRuleActiveNow(rule: BlockedAppEntity, nowEpochMillis: Long): Boolean {
        if (!rule.isEnabled) return false
        if (rule.blockType == BlockType.ALWAYS) return true
        val scheduleId = rule.scheduleId ?: return false
        val schedule = blockScheduleDao.getById(scheduleId) ?: return false
        if (!schedule.isEnabled) return false

        val instant = Instant.ofEpochMilli(nowEpochMillis)
        val zoned = instant.atZone(java.time.ZoneId.systemDefault())
        val dayMask = 1 shl (zoned.dayOfWeek.value - 1)
        if (schedule.daysOfWeekMask and dayMask == 0) return false
        val minuteOfDay = zoned.hour * 60 + zoned.minute
        return minuteOfDay in schedule.startMinuteOfDay until schedule.endMinuteOfDay
    }
}
