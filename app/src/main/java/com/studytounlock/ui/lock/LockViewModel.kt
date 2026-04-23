package com.studytounlock.ui.lock

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.ReviewAnswer
import com.studytounlock.core.model.ReviewCandidate
import com.studytounlock.core.model.ReviewSessionResult
import com.studytounlock.data.repository.AnalyticsRepository
import com.studytounlock.data.repository.UnlockRepository
import com.studytounlock.domain.review.MemoryReinforcementEngine
import com.studytounlock.domain.review.ReviewScoringEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LockUiState(
    val loading: Boolean = true,
    val packageName: String = "",
    val unlockMinutes: Int = 10,
    val blockMode: AppBlockMode = AppBlockMode.TIMED_UNLOCK,
    val setTitle: String = "",
    val passThreshold: Int = 80,
    val questions: List<ReviewCandidate> = emptyList(),
    val answers: Map<Long, String> = emptyMap(),
    val result: ReviewSessionResult? = null,
)

@HiltViewModel
class LockViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val memoryReinforcementEngine: MemoryReinforcementEngine,
    private val reviewScoringEngine: ReviewScoringEngine,
    private val unlockRepository: UnlockRepository,
    private val analyticsRepository: AnalyticsRepository,
) : ViewModel() {
    private val packageName: String = savedStateHandle[LockActivity.EXTRA_PACKAGE_NAME] ?: ""
    private val unlockMinutes: Int = savedStateHandle[LockActivity.EXTRA_UNLOCK_MINUTES] ?: 10
    private val blockMode: AppBlockMode = savedStateHandle.get<String>(LockActivity.EXTRA_BLOCK_MODE)
        ?.let(AppBlockMode::valueOf)
        ?: AppBlockMode.TIMED_UNLOCK
    private val questionSetId: Long? = (savedStateHandle.get<Long>(LockActivity.EXTRA_QUESTION_SET_ID) ?: -1L)
        .takeIf { it > 0 }

    private var reviewSessionId: Long = -1L

    private val _uiState = MutableStateFlow(
        LockUiState(
            packageName = packageName,
            unlockMinutes = unlockMinutes,
            blockMode = blockMode,
        ),
    )
    val uiState: StateFlow<LockUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val (sessionId, plan) = memoryReinforcementEngine.buildReviewSession(
                targetPackage = packageName,
                setId = questionSetId,
            )
            reviewSessionId = sessionId
            _uiState.value = _uiState.value.copy(
                loading = false,
                setTitle = plan.setTitle,
                passThreshold = plan.passThresholdPercent,
                questions = plan.questions,
            )
        }
    }

    fun answer(questionId: Long, answer: String) {
        _uiState.value = _uiState.value.copy(
            answers = _uiState.value.answers + (questionId to answer),
        )
    }

    fun submit() {
        viewModelScope.launch {
            val state = _uiState.value
            val result = reviewScoringEngine.completeSession(
                sessionId = reviewSessionId,
                answers = state.questions.map { candidate ->
                    ReviewAnswer(candidate.questionId, state.answers[candidate.questionId].orEmpty())
                },
                passThresholdPercent = state.passThreshold,
            )
            if (result.passed && state.blockMode != AppBlockMode.PERMANENT) {
                unlockRepository.grantUnlock(
                    packageName = packageName,
                    durationMinutes = unlockMinutes,
                    scorePercent = result.scorePercent,
                    questionSetId = questionSetId,
                )
            }
            analyticsRepository.recordAttempt(
                packageName = packageName,
                appName = packageName.substringAfterLast('.'),
                wasBlocked = true,
                challengePresented = true,
                challengePassed = result.passed,
                unlockDurationMinutes = unlockMinutes.takeIf {
                    result.passed && state.blockMode != AppBlockMode.PERMANENT
                },
            )
            _uiState.value = state.copy(result = result)
        }
    }
}
