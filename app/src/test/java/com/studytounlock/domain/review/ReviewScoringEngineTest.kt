package com.studytounlock.domain.review

import com.studytounlock.core.model.FamiliarityLevel
import com.studytounlock.core.model.QuestionType
import com.studytounlock.core.model.ReviewAnswer
import com.studytounlock.data.local.QuestionDao
import com.studytounlock.data.local.QuestionEntity
import com.studytounlock.data.local.ReviewSessionDao
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewScoringEngineTest {
    @Test
    fun completeSession_marksCorrectAnswersAndPassesThreshold() = runBlocking {
        val question = QuestionEntity(
            id = 1,
            setId = 1,
            questionType = QuestionType.TYPING,
            prompt = "Capital of Japan",
            correctAnswer = "Tokyo",
            familiarityLevel = FamiliarityLevel.NEW,
            createdAt = 0,
            updatedAt = 0,
        )
        val dao = FakeQuestionDao(listOf(question))
        val engine = ReviewScoringEngine(
            questionDao = dao,
            reviewSessionDao = FakeReviewSessionDao(),
        )

        val result = engine.completeSession(
            sessionId = 1,
            answers = listOf(ReviewAnswer(1, "Tokyo")),
            passThresholdPercent = 80,
        )

        assertTrue(result.passed)
        assertEquals(100, result.scorePercent)
        assertEquals(FamiliarityLevel.LEARNING, dao.updated.single().familiarityLevel)
    }
}

private class FakeQuestionDao(
    private val stored: List<QuestionEntity>,
) : QuestionDao {
    var updated: List<QuestionEntity> = emptyList()

    override fun observeBySet(setId: Long) = throw NotImplementedError()
    override suspend fun getAll(): List<QuestionEntity> = stored
    override suspend fun getBySet(setId: Long): List<QuestionEntity> = stored.filter { it.setId == setId }
    override suspend fun getByIds(ids: List<Long>): List<QuestionEntity> = stored.filter { ids.contains(it.id) }
    override suspend fun insertAll(questions: List<QuestionEntity>) = Unit
    override suspend fun updateAll(questions: List<QuestionEntity>) {
        updated = questions
    }
}

private class FakeReviewSessionDao : ReviewSessionDao {
    override suspend fun insert(session: com.studytounlock.data.local.ReviewSessionEntity): Long = 1L
    override suspend fun latest(): com.studytounlock.data.local.ReviewSessionEntity? = null
    override suspend fun complete(
        sessionId: Long,
        completedAt: Long,
        correctItems: Int,
        scorePercent: Int,
        passed: Boolean,
    ) = Unit
}
