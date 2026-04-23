# Permanent App Block Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a per-app permanent block mode that still shows the blocking overlay but never grants timed app access.

**Architecture:** Extend the blocked-app rule model with an explicit block mode, preserve existing timed-unlock behavior as the default, and make the blocking and lock flows branch on that mode. The app-picker UI will expose the mode per enabled app, and the lock result screen will show mode-aware copy so permanently blocked apps remain inaccessible after review.

**Tech Stack:** Kotlin, Jetpack Compose, Room, Hilt, JUnit4

---

### Task 1: Add block-mode model coverage

**Files:**
- Modify: `app/src/main/java/com/studytounlock/core/model/Models.kt`
- Modify: `app/src/main/java/com/studytounlock/data/local/Entities.kt`
- Test: `app/src/test/java/com/studytounlock/domain/blocking/BlockModeModelTest.kt`

- [ ] **Step 1: Write the failing test**

```kotlin
package com.studytounlock.domain.blocking

import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.BlockType
import com.studytounlock.data.local.BlockedAppEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class BlockModeModelTest {
    @Test
    fun blockedAppEntity_defaultsToTimedUnlockMode() {
        val entity = BlockedAppEntity(
            packageName = "com.facebook.katana",
            appName = "Facebook",
            blockType = BlockType.ALWAYS,
            createdAt = 0L,
            updatedAt = 0L,
        )

        assertEquals(AppBlockMode.TIMED_UNLOCK, entity.blockMode)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `gradle.bat testDebugUnitTest --tests com.studytounlock.domain.blocking.BlockModeModelTest`
Expected: FAIL because `AppBlockMode` and `blockMode` do not exist yet.

- [ ] **Step 3: Write minimal implementation**

```kotlin
enum class AppBlockMode {
    TIMED_UNLOCK,
    PERMANENT,
}
```

```kotlin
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
```

- [ ] **Step 4: Run test to verify it passes**

Run: `gradle.bat testDebugUnitTest --tests com.studytounlock.domain.blocking.BlockModeModelTest`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/studytounlock/core/model/Models.kt app/src/main/java/com/studytounlock/data/local/Entities.kt app/src/test/java/com/studytounlock/domain/blocking/BlockModeModelTest.kt
git commit -m "feat: add permanent app block mode model"
```

### Task 2: Make repository and coordinator respect permanent mode

**Files:**
- Modify: `app/src/main/java/com/studytounlock/data/repository/BlockedAppsRepository.kt`
- Modify: `app/src/main/java/com/studytounlock/domain/blocking/BlockingCoordinator.kt`
- Modify: `app/src/main/java/com/studytounlock/ui/MainViewModel.kt`
- Test: `app/src/test/java/com/studytounlock/domain/blocking/BlockingCoordinatorPermanentModeTest.kt`

- [ ] **Step 1: Write the failing test**

```kotlin
package com.studytounlock.domain.blocking

import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.BlockType
import com.studytounlock.core.model.BlockingDecisionReason
import com.studytounlock.core.model.UnlockSessionStatus
import com.studytounlock.data.local.BlockedAppEntity
import com.studytounlock.data.local.UnlockSessionEntity
import com.studytounlock.data.repository.BlockedAppsRepository
import com.studytounlock.data.repository.UnlockRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BlockingCoordinatorPermanentModeTest {
    @Test
    fun isBlockedNow_keepsPermanentModeBlockedEvenWithActiveUnlock() = runBlocking {
        val coordinator = BlockingCoordinator(
            blockedAppsRepository = FakeBlockedAppsRepository(
                BlockedAppEntity(
                    packageName = "com.facebook.katana",
                    appName = "Facebook",
                    blockType = BlockType.ALWAYS,
                    blockMode = AppBlockMode.PERMANENT,
                    createdAt = 0L,
                    updatedAt = 0L,
                ),
            ),
            unlockRepository = FakeUnlockRepository(
                UnlockSessionEntity(
                    packageName = "com.facebook.katana",
                    startedAt = 0L,
                    expiresAt = Long.MAX_VALUE,
                    status = UnlockSessionStatus.ACTIVE,
                    challengeMode = "MEMORY_REVIEW",
                    scorePercent = 100,
                ),
            ),
        )

        val decision = coordinator.isBlockedNow("com.facebook.katana")

        assertTrue(decision.shouldBlock)
        assertEquals(BlockingDecisionReason.BLOCKED_REVIEW_REQUIRED, decision.reason)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `gradle.bat testDebugUnitTest --tests com.studytounlock.domain.blocking.BlockingCoordinatorPermanentModeTest`
Expected: FAIL because permanent-mode rules still respect active unlock sessions.

- [ ] **Step 3: Write minimal implementation**

```kotlin
suspend fun upsertBlockedApp(
    packageName: String,
    appName: String,
    unlockDurationMinutes: Int,
    blockMode: AppBlockMode,
    questionSetId: Long? = null,
) {
    val now = Instant.now().toEpochMilli()
    val existing = blockedAppDao.getByPackage(packageName)
    blockedAppDao.upsert(
        BlockedAppEntity(
            packageName = packageName,
            appName = appName,
            blockType = existing?.blockType ?: BlockType.ALWAYS,
            scheduleId = existing?.scheduleId,
            unlockDurationMinutes = unlockDurationMinutes,
            blockMode = blockMode,
            difficulty = existing?.difficulty ?: 1,
            questionSetId = questionSetId ?: existing?.questionSetId,
            isEnabled = true,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
        ),
    )
}
```

```kotlin
val unlock = if (rule.blockMode == AppBlockMode.TIMED_UNLOCK) {
    unlockRepository.getActiveUnlock(packageName)
} else {
    null
}
```

```kotlin
fun toggleBlockedApp(
    packageName: String,
    appName: String,
    blocked: Boolean,
    blockMode: AppBlockMode,
    setId: Long?,
) {
    viewModelScope.launch {
        if (blocked) {
            blockedAppsRepository.upsertBlockedApp(
                packageName = packageName,
                appName = appName,
                unlockDurationMinutes = uiState.value.defaultUnlockMinutes,
                blockMode = blockMode,
                questionSetId = setId,
            )
        } else {
            blockedAppsRepository.removeBlockedApp(packageName)
        }
        refresh()
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `gradle.bat testDebugUnitTest --tests com.studytounlock.domain.blocking.BlockingCoordinatorPermanentModeTest`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/studytounlock/data/repository/BlockedAppsRepository.kt app/src/main/java/com/studytounlock/domain/blocking/BlockingCoordinator.kt app/src/main/java/com/studytounlock/ui/MainViewModel.kt app/src/test/java/com/studytounlock/domain/blocking/BlockingCoordinatorPermanentModeTest.kt
git commit -m "feat: keep permanent block apps always blocked"
```

### Task 3: Stop lock flow from granting access in permanent mode

**Files:**
- Modify: `app/src/main/java/com/studytounlock/ui/lock/LockViewModel.kt`
- Modify: `app/src/main/java/com/studytounlock/ui/lock/LockActivity.kt`
- Test: `app/src/test/java/com/studytounlock/ui/lock/LockViewModelPermanentModeTest.kt`

- [ ] **Step 1: Write the failing test**

```kotlin
package com.studytounlock.ui.lock

import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.ReviewSessionResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Test

class LockViewModelPermanentModeTest {
    @Test
    fun submit_doesNotGrantUnlockForPermanentMode() = runBlocking {
        val unlockRepository = RecordingUnlockRepository()
        val viewModel = buildLockViewModel(
            blockMode = AppBlockMode.PERMANENT,
            unlockRepository = unlockRepository,
            reviewResult = ReviewSessionResult(
                passed = true,
                correctCount = 1,
                totalCount = 1,
                scorePercent = 100,
            ),
        )

        viewModel.submit()

        assertFalse(unlockRepository.grantUnlockCalled)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `gradle.bat testDebugUnitTest --tests com.studytounlock.ui.lock.LockViewModelPermanentModeTest`
Expected: FAIL because `submit()` still grants timed unlocks after a passed review.

- [ ] **Step 3: Write minimal implementation**

```kotlin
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
```

```kotlin
if (result.passed && state.blockMode == AppBlockMode.TIMED_UNLOCK) {
    unlockRepository.grantUnlock(
        packageName = packageName,
        durationMinutes = unlockMinutes,
        scorePercent = result.scorePercent,
        questionSetId = questionSetId,
    )
}
```

```kotlin
Text(
    text = when {
        state.result == null -> ""
        state.result.passed && state.blockMode == AppBlockMode.TIMED_UNLOCK ->
            "You unlocked ${state.packageName.substringAfterLast('.')} for ${state.unlockMinutes} minutes."
        state.result.passed ->
            "${state.packageName.substringAfterLast('.')} stays blocked. Review complete."
        else ->
            "Review incomplete. Try again before opening this app."
    },
    style = MaterialTheme.typography.headlineSmall,
)
```

- [ ] **Step 4: Run test to verify it passes**

Run: `gradle.bat testDebugUnitTest --tests com.studytounlock.ui.lock.LockViewModelPermanentModeTest`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/studytounlock/ui/lock/LockViewModel.kt app/src/main/java/com/studytounlock/ui/lock/LockActivity.kt app/src/test/java/com/studytounlock/ui/lock/LockViewModelPermanentModeTest.kt
git commit -m "feat: keep permanent block lock flow non-unlocking"
```

### Task 4: Expose permanent mode in the app picker

**Files:**
- Modify: `app/src/main/java/com/studytounlock/ui/MainApp.kt`
- Modify: `app/src/main/java/com/studytounlock/ui/MainViewModel.kt`
- Modify: `app/src/main/java/com/studytounlock/ui/HomeDashboardUi.kt`
- Test: `app/src/test/java/com/studytounlock/ui/AppPickerBlockModeTest.kt`

- [ ] **Step 1: Write the failing test**

```kotlin
package com.studytounlock.ui

import com.studytounlock.core.model.AppBlockMode
import com.studytounlock.core.model.BlockType
import com.studytounlock.data.local.BlockedAppEntity
import org.junit.Assert.assertEquals
import org.junit.Test

class AppPickerBlockModeTest {
    @Test
    fun selectedBlockMode_prefersStoredPermanentModeForEnabledApps() {
        val state = MainUiState(
            blockedApps = listOf(
                BlockedAppEntity(
                    packageName = "com.facebook.katana",
                    appName = "Facebook",
                    blockType = BlockType.ALWAYS,
                    blockMode = AppBlockMode.PERMANENT,
                    createdAt = 0L,
                    updatedAt = 0L,
                ),
            ),
        )

        assertEquals(
            AppBlockMode.PERMANENT,
            state.selectedBlockMode("com.facebook.katana"),
        )
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `gradle.bat testDebugUnitTest --tests com.studytounlock.ui.AppPickerBlockModeTest`
Expected: FAIL because the app picker has no helper or UI support for block mode yet.

- [ ] **Step 3: Write minimal implementation**

```kotlin
internal fun MainUiState.selectedBlockMode(packageName: String): AppBlockMode =
    blockedApps.firstOrNull { it.packageName == packageName }?.blockMode ?: AppBlockMode.TIMED_UNLOCK
```

```kotlin
AppRow(
    appName = app.label,
    packageName = app.packageName,
    checked = blockedPackages.contains(app.packageName),
    blockMode = state.selectedBlockMode(app.packageName),
    onCheckedChange = { checked ->
        onToggle(app.packageName, app.label, checked, state.selectedBlockMode(app.packageName), defaultSetId)
    },
    onBlockModeChange = { mode ->
        onToggle(app.packageName, app.label, true, mode, defaultSetId)
    },
)
```

```kotlin
if (checked) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { onBlockModeChange(AppBlockMode.TIMED_UNLOCK) }) {
            Text(if (blockMode == AppBlockMode.TIMED_UNLOCK) "Timed selected" else "Timed")
        }
        OutlinedButton(onClick = { onBlockModeChange(AppBlockMode.PERMANENT) }) {
            Text(if (blockMode == AppBlockMode.PERMANENT) "Permanent selected" else "Permanent")
        }
    }
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `gradle.bat testDebugUnitTest --tests com.studytounlock.ui.AppPickerBlockModeTest`
Expected: PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/studytounlock/ui/MainApp.kt app/src/main/java/com/studytounlock/ui/MainViewModel.kt app/src/main/java/com/studytounlock/ui/HomeDashboardUi.kt app/src/test/java/com/studytounlock/ui/AppPickerBlockModeTest.kt
git commit -m "feat: add permanent block option to app picker"
```

### Task 5: Run targeted regression verification

**Files:**
- Test: `app/src/test/java/com/studytounlock/domain/blocking/BlockModeModelTest.kt`
- Test: `app/src/test/java/com/studytounlock/domain/blocking/BlockingCoordinatorPermanentModeTest.kt`
- Test: `app/src/test/java/com/studytounlock/ui/lock/LockViewModelPermanentModeTest.kt`
- Test: `app/src/test/java/com/studytounlock/ui/AppPickerBlockModeTest.kt`

- [ ] **Step 1: Run the new focused tests**

Run: `gradle.bat testDebugUnitTest --tests com.studytounlock.domain.blocking.BlockModeModelTest --tests com.studytounlock.domain.blocking.BlockingCoordinatorPermanentModeTest --tests com.studytounlock.ui.lock.LockViewModelPermanentModeTest --tests com.studytounlock.ui.AppPickerBlockModeTest`
Expected: PASS

- [ ] **Step 2: Run the existing impacted tests**

Run: `gradle.bat testDebugUnitTest --tests com.studytounlock.domain.review.ReviewScoringEngineTest --tests com.studytounlock.ui.HomeDashboardUiModelTest --tests com.studytounlock.ui.MainNavigationSyncTest --tests com.studytounlock.platform.blocking.UnlockExpiryMonitorTest`
Expected: PASS

- [ ] **Step 3: Commit verification-only state if needed**

```bash
git status --short
```

Expected: no unexpected tracked changes beyond the feature work.

## Self-Review

- Spec coverage: the plan covers model changes, permanent blocking behavior, review-result behavior, app-picker mode selection, and targeted regression testing.
- Placeholder scan: no `TODO`/`TBD` placeholders remain in tasks.
- Type consistency: `AppBlockMode`, `blockMode`, and the updated `toggleBlockedApp` signature are referenced consistently across tasks.
