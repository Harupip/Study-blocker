package com.studytounlock.data.repository

import com.studytounlock.core.model.FamiliarityLevel
import com.studytounlock.core.model.QuestionType
import com.studytounlock.core.model.ReviewCandidate
import com.studytounlock.data.local.QuestionDao
import com.studytounlock.data.local.QuestionEntity
import com.studytounlock.data.local.QuestionSetDao
import com.studytounlock.data.local.QuestionSetEntity
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Singleton
class StudyContentRepository @Inject constructor(
    private val questionSetDao: QuestionSetDao,
    private val questionDao: QuestionDao,
) {
    fun observeSets(): Flow<List<QuestionSetEntity>> = questionSetDao.observeAll()

    fun observeQuestions(setId: Long) = questionDao.observeBySet(setId)

    suspend fun getSet(setId: Long): QuestionSetEntity? = questionSetDao.getById(setId)

    suspend fun ensureSeedData() {
        val existing = questionSetDao.getById(1L)
        if (existing != null) return

        val now = Instant.now().toEpochMilli()
        val setId = questionSetDao.upsert(
            QuestionSetEntity(
                id = 1,
                title = "Foundations Vocabulary",
                type = "SAMPLE",
                isUserCreated = false,
                description = "Seed content for the MVP review loop.",
                createdAt = now,
                updatedAt = now,
            ),
        )
        val actualSetId = if (setId == -1L) 1L else setId
        questionDao.insertAll(
            listOf(
                seedQuestion(actualSetId, "What is the capital of Japan?", "Tokyo", listOf("Tokyo", "Kyoto", "Seoul", "Osaka")),
                seedQuestion(actualSetId, "Translate 'library' into Vietnamese.", "thu vien", type = QuestionType.TYPING, hint = "Type without accents."),
                seedQuestion(actualSetId, "Which word means 'brief and clear'?", "concise", listOf("vague", "concise", "fragile", "casual")),
                seedQuestion(actualSetId, "Flashcard: mitochondria are the...", "powerhouse of the cell", type = QuestionType.FLASHCARD, hint = "Classic biology memory hook."),
            ),
        )
    }

    suspend fun getReviewCandidates(setId: Long?): List<ReviewCandidate> {
        val questions = if (setId != null) questionDao.getBySet(setId) else questionDao.getAll()
        return questions.map { it.toReviewCandidate() }
    }

    suspend fun updateProgress(updated: List<QuestionEntity>) {
        questionDao.updateAll(updated)
    }

    suspend fun createQuestionSet(title: String, description: String?): Long {
        val now = Instant.now().toEpochMilli()
        return questionSetDao.upsert(
            QuestionSetEntity(
                title = title,
                type = "CUSTOM",
                isUserCreated = true,
                description = description,
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    suspend fun addQuestion(
        setId: Long,
        prompt: String,
        correctAnswer: String,
        questionType: QuestionType,
        options: List<String> = emptyList(),
        hint: String? = null,
    ) {
        val now = Instant.now().toEpochMilli()
        questionDao.insertAll(
            listOf(
                QuestionEntity(
                    setId = setId,
                    questionType = questionType,
                    prompt = prompt,
                    correctAnswer = correctAnswer,
                    optionsJson = options.takeIf { it.isNotEmpty() }?.let { Json.encodeToString(it) },
                    hint = hint,
                    familiarityLevel = FamiliarityLevel.NEW,
                    correctStreak = 0,
                    incorrectCount = 0,
                    createdAt = now,
                    updatedAt = now,
                ),
            ),
        )
    }

    private fun seedQuestion(
        setId: Long,
        prompt: String,
        answer: String,
        options: List<String> = emptyList(),
        type: QuestionType = QuestionType.MULTIPLE_CHOICE,
        hint: String? = null,
    ) = QuestionEntity(
        setId = setId,
        questionType = type,
        prompt = prompt,
        correctAnswer = answer,
        optionsJson = options.takeIf { it.isNotEmpty() }?.let { Json.encodeToString(it) },
        hint = hint,
        familiarityLevel = FamiliarityLevel.NEW,
        correctStreak = 0,
        incorrectCount = 0,
        createdAt = Instant.now().toEpochMilli(),
        updatedAt = Instant.now().toEpochMilli(),
    )

    private fun QuestionEntity.toReviewCandidate(): ReviewCandidate = ReviewCandidate(
        questionId = id,
        setId = setId,
        questionType = questionType,
        prompt = prompt,
        correctAnswer = correctAnswer,
        options = optionsJson?.let { Json.decodeFromString<List<String>>(it) }.orEmpty(),
        hint = hint,
        familiarityLevel = familiarityLevel,
        lastReviewedAt = lastReviewedAt?.let(Instant::ofEpochMilli),
        nextReviewDue = nextReviewDue?.let(Instant::ofEpochMilli),
        correctStreak = correctStreak,
        incorrectCount = incorrectCount,
    )
}
