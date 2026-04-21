package com.studytounlock.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedAppDao {
    @Query("SELECT * FROM blocked_apps ORDER BY app_name ASC")
    fun observeAll(): Flow<List<BlockedAppEntity>>

    @Query("SELECT * FROM blocked_apps WHERE package_name = :packageName LIMIT 1")
    suspend fun getByPackage(packageName: String): BlockedAppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(rule: BlockedAppEntity)

    @Query("DELETE FROM blocked_apps WHERE package_name = :packageName")
    suspend fun delete(packageName: String)
}

@Dao
interface BlockScheduleDao {
    @Query("SELECT * FROM block_schedules WHERE id = :scheduleId LIMIT 1")
    suspend fun getById(scheduleId: Long): BlockScheduleEntity?
}

@Dao
interface QuestionSetDao {
    @Query("SELECT * FROM question_sets ORDER BY updated_at DESC")
    fun observeAll(): Flow<List<QuestionSetEntity>>

    @Query("SELECT * FROM question_sets WHERE id = :setId LIMIT 1")
    suspend fun getById(setId: Long): QuestionSetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(questionSet: QuestionSetEntity): Long
}

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions WHERE set_id = :setId ORDER BY id ASC")
    fun observeBySet(setId: Long): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions")
    suspend fun getAll(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE set_id = :setId")
    suspend fun getBySet(setId: Long): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<Long>): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>)

    @Update
    suspend fun updateAll(questions: List<QuestionEntity>)
}

@Dao
interface ReviewSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: ReviewSessionEntity): Long

    @Query("SELECT * FROM review_sessions ORDER BY started_at DESC LIMIT 1")
    suspend fun latest(): ReviewSessionEntity?

    @Query("UPDATE review_sessions SET completed_at = :completedAt, correct_items = :correctItems, score_percent = :scorePercent, passed = :passed WHERE id = :sessionId")
    suspend fun complete(
        sessionId: Long,
        completedAt: Long,
        correctItems: Int,
        scorePercent: Int,
        passed: Boolean,
    )
}

@Dao
interface UnlockSessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: UnlockSessionEntity): Long

    @Query("SELECT * FROM unlock_sessions WHERE package_name = :packageName AND status = 'ACTIVE' ORDER BY expires_at DESC LIMIT 1")
    suspend fun getActiveByPackage(packageName: String): UnlockSessionEntity?

    @Query("UPDATE unlock_sessions SET status = 'EXPIRED' WHERE status = 'ACTIVE' AND expires_at <= :now")
    suspend fun expireSessions(now: Long): Int
}

@Dao
interface AppLaunchAttemptDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attempt: AppLaunchAttemptEntity)

    @Query("SELECT COUNT(*) FROM app_launch_attempts WHERE was_blocked = 1")
    suspend fun totalBlockedAttempts(): Int

    @Query("SELECT COUNT(*) FROM app_launch_attempts WHERE challenge_passed = 1")
    suspend fun totalPassedReviews(): Int

    @Query("SELECT COUNT(*) FROM app_launch_attempts WHERE challenge_presented = 1 AND challenge_passed = 0")
    suspend fun totalFailedReviews(): Int

    @Query("SELECT COALESCE(SUM(unlock_duration_minutes), 0) FROM app_launch_attempts WHERE challenge_passed = 1")
    suspend fun totalUnlockedMinutes(): Int

    @Query(
        """
        SELECT package_name as packageName, app_name as appName, COUNT(*) as attemptCount
        FROM app_launch_attempts
        GROUP BY package_name, app_name
        ORDER BY attemptCount DESC
        LIMIT 5
        """,
    )
    suspend fun topBlockedApps(): List<BlockedAppSummaryRow>
}

data class BlockedAppSummaryRow(
    val packageName: String,
    val appName: String,
    val attemptCount: Int,
)
