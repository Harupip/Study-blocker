package com.studytounlock.domain.blocking

import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.BlockingDecision
import com.studytounlock.core.model.BlockingDecisionReason
import com.studytounlock.data.repository.BlockedAppsRepository
import com.studytounlock.data.local.UnlockSessionEntity
import javax.inject.Inject
import javax.inject.Singleton

interface ActiveUnlockProvider {
    suspend fun getActiveUnlock(packageName: String): UnlockSessionEntity?
}

@Singleton
class BlockingCoordinator @Inject constructor(
    private val blockedAppsRepository: BlockedAppsRepository,
    private val unlockRepository: ActiveUnlockProvider,
) {
    suspend fun isBlockedNow(packageName: String): BlockingDecision {
        val rule = blockedAppsRepository.getRule(packageName)
            ?: return BlockingDecision(false, BlockingDecisionReason.NOT_BLOCKED, packageName)

        if (!rule.isEnabled) {
            return BlockingDecision(false, BlockingDecisionReason.RULE_DISABLED, packageName, blockMode = rule.blockMode)
        }

        if (rule.blockMode != AppBlockMode.PERMANENT) {
            val unlock = unlockRepository.getActiveUnlock(packageName)
            if (unlock != null) {
                return BlockingDecision(
                    shouldBlock = false,
                    reason = BlockingDecisionReason.ALREADY_UNLOCKED,
                    packageName = packageName,
                    unlockDurationMinutes = rule.unlockDurationMinutes,
                    questionSetId = rule.questionSetId,
                    blockMode = rule.blockMode,
                )
            }
        }

        val activeNow = blockedAppsRepository.isRuleActiveNow(rule, System.currentTimeMillis())
        if (!activeNow) {
            return BlockingDecision(false, BlockingDecisionReason.OUTSIDE_SCHEDULE, packageName, blockMode = rule.blockMode)
        }

        return BlockingDecision(
            shouldBlock = true,
            reason = BlockingDecisionReason.BLOCKED_REVIEW_REQUIRED,
            packageName = packageName,
            unlockDurationMinutes = rule.unlockDurationMinutes,
            questionSetId = rule.questionSetId,
            blockMode = rule.blockMode,
        )
    }
}
