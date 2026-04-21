package com.studytounlock.domain.review

import com.studytounlock.core.model.FamiliarityLevel
import com.studytounlock.core.model.ReviewAnswer
import com.studytounlock.core.model.ReviewSessionResult
import com.studytounlock.data.local.QuestionDao
import com.studytounlock.data.local.QuestionEntity
import com.studytounlock.data.local.ReviewSessionDao
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReviewScoringEngine @Inject constructor(
    private val questionDao: QuestionDao,
    private val reviewSessionDao: ReviewSessionDao,
) {
    suspend fun completeSession(
        sessionId: Long,
        answers: List<ReviewAnswer>,
        passThresholdPercent: Int,
    ): ReviewSessionResult {
        val questions = questionDao.getByIds(answers.map { it.questionId })
        val questionById = questions.associateBy { it.id }
        var correctCount = 0

        val updatedQuestions = questions.map { question ->
            val provided = answers.firstOrNull { it.questionId == question.id }?.answer.orEmpty().trim()
            val correct = question.correctAnswer.trim().equals(provided, ignoreCase = true)
            if (correct) correctCount++
            evolveQuestion(question, correct)
        }
        questionDao.updateAll(updatedQuestions)

        val totalCount = answers.size.coerceAtLeast(1)
        val scorePercent = ((correctCount.toDouble() / totalCount.toDouble()) * 100).toInt()
        val passed = scorePercent >= passThresholdPercent
        reviewSessionDao.complete(
            sessionId = sessionId,
            completedAt = Instant.now().toEpochMilli(),
            correctItems = correctCount,
            scorePercent = scorePercent,
            passed = passed,
        )
        return ReviewSessionResult(
            passed = passed,
            correctCount = correctCount,
            totalCount = answers.size,
            scorePercent = scorePercent,
        )
    }

    private fun evolveQuestion(question: QuestionEntity, correct: Boolean): QuestionEntity {
        val now = Instant.now()
        return if (correct) {
            val nextLevel = when (question.familiarityLevel) {
                FamiliarityLevel.NEW -> FamiliarityLevel.LEARNING
                FamiliarityLevel.LEARNING -> if (question.correctStreak + 1 >= 2) FamiliarityLevel.REVIEW else FamiliarityLevel.LEARNING
                FamiliarityLevel.REVIEW -> if (question.correctStreak + 1 >= 4) FamiliarityLevel.MASTERED else FamiliarityLevel.REVIEW
                FamiliarityLevel.MASTERED -> FamiliarityLevel.MASTERED
            }
            question.copy(
                familiarityLevel = nextLevel,
                lastReviewedAt = now.toEpochMilli(),
                nextReviewDue = now.plusSeconds(nextReviewDelaySeconds(nextLevel)).toEpochMilli(),
                correctStreak = question.correctStreak + 1,
                updatedAt = now.toEpochMilli(),
            )
        } else {
            question.copy(
                familiarityLevel = FamiliarityLevel.LEARNING,
                lastReviewedAt = now.toEpochMilli(),
                nextReviewDue = now.plusSeconds(15 * 60).toEpochMilli(),
                correctStreak = 0,
                incorrectCount = question.incorrectCount + 1,
                updatedAt = now.toEpochMilli(),
            )
        }
    }

    private fun nextReviewDelaySeconds(level: FamiliarityLevel): Long = when (level) {
        FamiliarityLevel.NEW -> 10 * 60L
        FamiliarityLevel.LEARNING -> 30 * 60L
        FamiliarityLevel.REVIEW -> 4 * 60 * 60L
        FamiliarityLevel.MASTERED -> 24 * 60 * 60L
    }
}
