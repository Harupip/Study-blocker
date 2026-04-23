package com.studytounlock.core.model

import java.time.Instant

enum class BlockType {
    ALWAYS,
    SCHEDULED,
}

enum class AppBlockMode {
    TIMED_UNLOCK,
    PERMANENT,
}

enum class QuestionType {
    MULTIPLE_CHOICE,
    TYPING,
    FLASHCARD,
}

enum class FamiliarityLevel {
    NEW,
    LEARNING,
    REVIEW,
    MASTERED,
}

enum class UnlockSessionStatus {
    ACTIVE,
    EXPIRED,
    REVOKED,
}

enum class BlockingDecisionReason {
    NOT_BLOCKED,
    ALREADY_UNLOCKED,
    RULE_DISABLED,
    OUTSIDE_SCHEDULE,
    BLOCKED_REVIEW_REQUIRED,
}

data class BlockingDecision(
    val shouldBlock: Boolean,
    val reason: BlockingDecisionReason,
    val packageName: String,
    val unlockDurationMinutes: Int? = null,
    val questionSetId: Long? = null,
    val blockMode: AppBlockMode = AppBlockMode.TIMED_UNLOCK,
)

data class InstalledApp(
    val packageName: String,
    val label: String,
    val isSystemApp: Boolean,
)

data class PermissionStatusBundle(
    val accessibilityEnabled: Boolean,
    val usageAccessEnabled: Boolean,
    val exactAlarmEnabled: Boolean,
)

data class ReviewCandidate(
    val questionId: Long,
    val setId: Long,
    val questionType: QuestionType,
    val prompt: String,
    val correctAnswer: String,
    val options: List<String>,
    val hint: String?,
    val familiarityLevel: FamiliarityLevel,
    val lastReviewedAt: Instant?,
    val nextReviewDue: Instant?,
    val correctStreak: Int,
    val incorrectCount: Int,
)

data class ReviewSessionPlan(
    val targetPackageName: String,
    val setTitle: String,
    val passThresholdPercent: Int,
    val questions: List<ReviewCandidate>,
)

data class ReviewAnswer(
    val questionId: Long,
    val answer: String,
)

data class ReviewSessionResult(
    val passed: Boolean,
    val correctCount: Int,
    val totalCount: Int,
    val scorePercent: Int,
)

data class DashboardSummary(
    val totalBlockedAttempts: Int,
    val passedReviews: Int,
    val failedReviews: Int,
    val totalMinutesUnlocked: Int,
    val mostBlockedApps: List<BlockedAppSummary>,
)

data class BlockedAppSummary(
    val packageName: String,
    val appName: String,
    val attemptCount: Int,
)
