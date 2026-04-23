package com.studytounlock.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.BlockType
import com.studytounlock.core.model.FamiliarityLevel
import com.studytounlock.core.model.QuestionType
import com.studytounlock.core.model.UnlockSessionStatus

@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey
    @ColumnInfo(name = "package_name")
    val packageName: String,
    @ColumnInfo(name = "app_name")
    val appName: String,
    @ColumnInfo(name = "block_type")
    val blockType: BlockType,
    @ColumnInfo(name = "schedule_id")
    val scheduleId: Long? = null,
    @ColumnInfo(name = "unlock_duration_minutes")
    val unlockDurationMinutes: Int = 10,
    @ColumnInfo(name = "block_mode")
    val blockMode: AppBlockMode = AppBlockMode.TIMED_UNLOCK,
    @ColumnInfo(name = "difficulty")
    val difficulty: Int = 1,
    @ColumnInfo(name = "question_set_id")
    val questionSetId: Long? = null,
    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = true,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)

@Entity(tableName = "block_schedules")
data class BlockScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    @ColumnInfo(name = "days_of_week_mask")
    val daysOfWeekMask: Int,
    @ColumnInfo(name = "start_minute_of_day")
    val startMinuteOfDay: Int,
    @ColumnInfo(name = "end_minute_of_day")
    val endMinuteOfDay: Int,
    @ColumnInfo(name = "is_enabled")
    val isEnabled: Boolean = true,
)

@Entity(tableName = "question_sets")
data class QuestionSetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val type: String,
    @ColumnInfo(name = "is_user_created")
    val isUserCreated: Boolean,
    val description: String? = null,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "set_id")
    val setId: Long,
    @ColumnInfo(name = "question_type")
    val questionType: QuestionType,
    val prompt: String,
    @ColumnInfo(name = "correct_answer")
    val correctAnswer: String,
    @ColumnInfo(name = "options_json")
    val optionsJson: String? = null,
    val hint: String? = null,
    @ColumnInfo(name = "familiarity_level")
    val familiarityLevel: FamiliarityLevel = FamiliarityLevel.NEW,
    @ColumnInfo(name = "last_reviewed_at")
    val lastReviewedAt: Long? = null,
    @ColumnInfo(name = "next_review_due")
    val nextReviewDue: Long? = null,
    @ColumnInfo(name = "correct_streak")
    val correctStreak: Int = 0,
    @ColumnInfo(name = "incorrect_count")
    val incorrectCount: Int = 0,
    val difficulty: Int = 1,
    @ColumnInfo(name = "created_at")
    val createdAt: Long,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)

@Entity(tableName = "review_sessions")
data class ReviewSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "target_package_name")
    val targetPackageName: String,
    @ColumnInfo(name = "started_at")
    val startedAt: Long,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long? = null,
    @ColumnInfo(name = "total_items")
    val totalItems: Int,
    @ColumnInfo(name = "correct_items")
    val correctItems: Int = 0,
    @ColumnInfo(name = "score_percent")
    val scorePercent: Int = 0,
    val passed: Boolean = false,
)

@Entity(tableName = "unlock_sessions")
data class UnlockSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "package_name")
    val packageName: String,
    @ColumnInfo(name = "started_at")
    val startedAt: Long,
    @ColumnInfo(name = "expires_at")
    val expiresAt: Long,
    val status: UnlockSessionStatus,
    @ColumnInfo(name = "challenge_mode")
    val challengeMode: String,
    @ColumnInfo(name = "score_percent")
    val scorePercent: Int,
)

@Entity(tableName = "app_launch_attempts")
data class AppLaunchAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "package_name")
    val packageName: String,
    @ColumnInfo(name = "app_name")
    val appName: String,
    @ColumnInfo(name = "attempted_at")
    val attemptedAt: Long,
    @ColumnInfo(name = "was_blocked")
    val wasBlocked: Boolean,
    @ColumnInfo(name = "challenge_presented")
    val challengePresented: Boolean,
    @ColumnInfo(name = "challenge_passed")
    val challengePassed: Boolean,
    @ColumnInfo(name = "unlock_duration_minutes")
    val unlockDurationMinutes: Int? = null,
)
