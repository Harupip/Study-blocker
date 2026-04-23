package com.studytounlock.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.DashboardSummary
import com.studytounlock.core.model.InstalledApp
import com.studytounlock.core.model.PermissionStatusBundle
import com.studytounlock.core.model.QuestionType
import com.studytounlock.data.local.BlockedAppEntity
import com.studytounlock.data.local.QuestionSetEntity
import com.studytounlock.data.preferences.UserPreferencesRepository
import com.studytounlock.data.repository.AnalyticsRepository
import com.studytounlock.data.repository.BlockedAppsRepository
import com.studytounlock.data.repository.StudyContentRepository
import com.studytounlock.platform.apps.InstalledAppsRepository
import com.studytounlock.platform.blocking.UnlockExpirySchedulerContract
import com.studytounlock.platform.permissions.PermissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val onboardingComplete: Boolean = false,
    val strictModeEnabled: Boolean = false,
    val defaultUnlockMinutes: Int = 1,
    val permissionStatus: PermissionStatusBundle = PermissionStatusBundle(false, false, false),
    val blockedApps: List<BlockedAppEntity> = emptyList(),
    val installedApps: List<InstalledApp> = emptyList(),
    val questionSets: List<QuestionSetEntity> = emptyList(),
    val dashboardSummary: DashboardSummary = DashboardSummary(0, 0, 0, 0, emptyList()),
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val permissionRepository: PermissionRepository,
    private val blockedAppsRepository: BlockedAppsRepository,
    private val installedAppsRepository: InstalledAppsRepository,
    private val studyContentRepository: StudyContentRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val unlockExpiryScheduler: UnlockExpirySchedulerContract,
) : ViewModel() {
    private val refreshTick = MutableStateFlow(0)

    private data class MainBaseState(
        val onboardingComplete: Boolean,
        val strictModeEnabled: Boolean,
        val defaultUnlockMinutes: Int,
        val blockedApps: List<BlockedAppEntity>,
        val questionSets: List<QuestionSetEntity>,
    )

    private val baseState = combine(
        userPreferencesRepository.onboardingComplete,
        userPreferencesRepository.strictModeEnabled,
        userPreferencesRepository.defaultUnlockMinutes,
        blockedAppsRepository.observeBlockedApps(),
        studyContentRepository.observeSets(),
    ) { onboardingComplete, strictModeEnabled, defaultUnlockMinutes, blockedApps, questionSets ->
        MainBaseState(
            onboardingComplete = onboardingComplete,
            strictModeEnabled = strictModeEnabled,
            defaultUnlockMinutes = defaultUnlockMinutes,
            blockedApps = blockedApps,
            questionSets = questionSets,
        )
    }

    val uiState: StateFlow<MainUiState> = combine(
        baseState,
        refreshTick,
    ) { base, _ ->
        MainUiState(
            onboardingComplete = base.onboardingComplete,
            strictModeEnabled = base.strictModeEnabled,
            defaultUnlockMinutes = base.defaultUnlockMinutes,
            permissionStatus = permissionRepository.getPermissionStatus(),
            blockedApps = base.blockedApps,
            installedApps = installedAppsRepository.getInstalledApps(),
            questionSets = base.questionSets,
            dashboardSummary = analyticsRepository.buildSummary(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    init {
        viewModelScope.launch {
            studyContentRepository.ensureSeedData()
            refresh()
        }
    }

    fun markOnboardingComplete() {
        viewModelScope.launch {
            userPreferencesRepository.setOnboardingComplete(true)
            refresh()
        }
    }

    fun toggleBlockedApp(
        packageName: String,
        appName: String,
        blocked: Boolean,
        setId: Long?,
        blockMode: AppBlockMode? = null,
    ) {
        viewModelScope.launch {
            if (blocked) {
                blockedAppsRepository.upsertBlockedApp(
                    packageName = packageName,
                    appName = appName,
                    unlockDurationMinutes = uiState.value.defaultUnlockMinutes,
                    questionSetId = setId,
                    blockMode = blockMode,
                )
                if (blockMode == AppBlockMode.PERMANENT) {
                    unlockExpiryScheduler.cancel(packageName)
                }
            } else {
                unlockExpiryScheduler.cancel(packageName)
                blockedAppsRepository.removeBlockedApp(packageName)
            }
            refresh()
        }
    }

    fun setStrictMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setStrictModeEnabled(enabled)
            refresh()
        }
    }

    fun setDefaultUnlockMinutes(minutes: Int) {
        viewModelScope.launch {
            userPreferencesRepository.setDefaultUnlockMinutes(minutes)
            refresh()
        }
    }

    fun addQuestionSet(title: String, description: String?) {
        viewModelScope.launch {
            val setId = studyContentRepository.createQuestionSet(title, description)
            studyContentRepository.addQuestion(
                setId = setId,
                prompt = "Add your first memory prompt here",
                correctAnswer = "Sample answer",
                questionType = QuestionType.TYPING,
                hint = "You can edit this seed item later.",
            )
            refresh()
        }
    }

    fun openAccessibilitySettings() = permissionRepository.accessibilitySettingsIntent()

    fun openUsageAccessSettings() = permissionRepository.usageAccessSettingsIntent()

    fun refresh() {
        refreshTick.value += 1
    }
}
