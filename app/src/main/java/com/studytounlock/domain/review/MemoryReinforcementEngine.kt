package com.studytounlock.domain.review

import com.studytounlock.core.model.FamiliarityLevel
import com.studytounlock.core.model.ReviewCandidate
import com.studytounlock.core.model.ReviewSessionPlan
import com.studytounlock.data.local.QuestionEntity
import com.studytounlock.data.local.ReviewSessionDao
import com.studytounlock.data.local.ReviewSessionEntity
import com.studytounlock.data.repository.StudyContentRepository
import com.studytounlock.data.repository.UnlockRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryReinforcementEngine @Inject constructor(
    private val studyContentRepository: StudyContentRepository,
    private val reviewSessionDao: ReviewSessionDao,
) {
    suspend fun buildReviewSession(
        targetPackage: String,
        setId: Long?,
        itemCount: Int = 3,
        passThresholdPercent: Int = 80,
    ): Pair<Long, ReviewSessionPlan> {
        val candidates = studyContentRepository.getReviewCandidates(setId)
        val selected = candidates
            .sortedWith(
                compareByDescending<ReviewCandidate> { it.nextReviewDue?.isBefore(Instant.now()) ?: true }
                    .thenByDescending { it.incorrectCount }
                    .thenBy { familiarityWeight(it.familiarityLevel) }
                    .thenBy { it.lastReviewedAt ?: Instant.EPOCH },
            )
            .take(itemCount.coerceAtMost(candidates.size))

        val sessionId = reviewSessionDao.insert(
            ReviewSessionEntity(
                targetPackageName = targetPackage,
                startedAt = Instant.now().toEpochMilli(),
                totalItems = selected.size,
            ),
        )

        val title = studyContentRepository.getSet(setId ?: selected.firstOrNull()?.setId ?: 1L)?.title ?: "Review"
        return sessionId to ReviewSessionPlan(
            targetPackageName = targetPackage,
            setTitle = title,
            passThresholdPercent = passThresholdPercent,
            questions = selected,
        )
    }

    private fun familiarityWeight(level: FamiliarityLevel): Int = when (level) {
        FamiliarityLevel.NEW -> 0
        FamiliarityLevel.LEARNING -> 1
        FamiliarityLevel.REVIEW -> 2
        FamiliarityLevel.MASTERED -> 3
    }
}
