# Home Dashboard Stitch Integration Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the MVP dashboard shell with a Stitch-inspired home experience while preserving existing flows and adding a safe analytics placeholder.

**Architecture:** Keep the app structure centered in `MainApp.kt`, introduce focused Compose helpers for the new home UI, and extend navigation with a placeholder analytics route. Use test-first Android Compose UI tests to lock in the new dashboard content and interactions before production edits.

**Tech Stack:** Kotlin, Jetpack Compose Material 3, Navigation Compose, Android Compose UI Test

---

### Task 1: Lock in the new home dashboard contract with tests

**Files:**
- Modify: `C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/app/src/androidTest/java/com/studytounlock/ui/StudySetsScreenTest.kt`
- Create: `C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/app/src/androidTest/java/com/studytounlock/ui/HomeDashboardScreenTest.kt`
- Test: `C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/app/src/androidTest/java/com/studytounlock/ui/HomeDashboardScreenTest.kt`

- [ ] **Step 1: Write the failing test**

```kotlin
@Test
fun homeDashboardShowsStitchSectionsAndBlockedApps() {
    composeRule.setContent {
        HomeDashboardScreen(
            state = sampleState,
            onLockAppsClick = {},
            onStudySetsClick = {},
            onEditBlockedClick = {},
        )
    }

    composeRule.onNodeWithText("One intentional unlock at a time").assertIsDisplayed()
    composeRule.onNodeWithText("Quick Actions").assertIsDisplayed()
    composeRule.onNodeWithText("Currently Blocked").assertIsDisplayed()
    composeRule.onNodeWithText("Instagram").assertIsDisplayed()
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `.\gradlew.bat connectedDebugAndroidTest`
Expected: FAIL because `HomeDashboardScreen` and its new content do not exist yet.

- [ ] **Step 3: Write minimal implementation**

```kotlin
@Composable
internal fun HomeDashboardScreen(
    state: MainUiState,
    onLockAppsClick: () -> Unit,
    onStudySetsClick: () -> Unit,
    onEditBlockedClick: () -> Unit,
) {
    // Render Stitch-inspired sections here.
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `.\gradlew.bat connectedDebugAndroidTest`
Expected: PASS for the new dashboard test.

- [ ] **Step 5: Commit**

```bash
git add app/src/androidTest/java/com/studytounlock/ui/HomeDashboardScreenTest.kt app/src/main/java/com/studytounlock/ui/MainApp.kt
git commit -m "feat: restyle dashboard to match stitch home"
```

### Task 2: Update navigation shell and placeholder analytics route

**Files:**
- Modify: `C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/app/src/main/java/com/studytounlock/core/navigation/NavRoutes.kt`
- Modify: `C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/app/src/main/java/com/studytounlock/ui/MainApp.kt`
- Test: `C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/app/src/androidTest/java/com/studytounlock/ui/HomeDashboardScreenTest.kt`

- [ ] **Step 1: Write the failing test**

```kotlin
@Test
fun analyticsPlaceholderIsReachableFromBottomNavigation() {
    composeRule.setContent {
        AnalyticsPlaceholderScreen()
    }

    composeRule.onNodeWithText("Analytics is coming soon").assertIsDisplayed()
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `.\gradlew.bat connectedDebugAndroidTest`
Expected: FAIL because the analytics placeholder route content does not exist yet.

- [ ] **Step 3: Write minimal implementation**

```kotlin
object NavRoutes {
    const val ANALYTICS = "analytics"
}
```

```kotlin
@Composable
private fun AnalyticsPlaceholderScreen() {
    Text("Analytics is coming soon")
}
```

- [ ] **Step 4: Run test to verify it passes**

Run: `.\gradlew.bat connectedDebugAndroidTest`
Expected: PASS for the analytics placeholder test.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/studytounlock/core/navigation/NavRoutes.kt app/src/main/java/com/studytounlock/ui/MainApp.kt
git commit -m "feat: add analytics placeholder route"
```

### Task 3: Verify the shell change safely

**Files:**
- Modify: `C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/app/src/main/java/com/studytounlock/ui/MainApp.kt`
- Test: `C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/app/src/androidTest/java/com/studytounlock/ui/HomeDashboardScreenTest.kt`

- [ ] **Step 1: Run focused Android UI tests**

Run: `.\gradlew.bat connectedDebugAndroidTest --tests com.studytounlock.ui.HomeDashboardScreenTest --tests com.studytounlock.ui.StudySetsScreenTest`
Expected: PASS

- [ ] **Step 2: Run local unit tests**

Run: `.\gradlew.bat testDebugUnitTest`
Expected: PASS

- [ ] **Step 3: Review changed symbols and git diff**

Run: `git diff -- app/src/main/java/com/studytounlock/core/navigation/NavRoutes.kt app/src/main/java/com/studytounlock/ui/MainApp.kt app/src/androidTest/java/com/studytounlock/ui/HomeDashboardScreenTest.kt`
Expected: Only navigation shell, dashboard UI, and UI tests changed.

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/studytounlock/core/navigation/NavRoutes.kt app/src/main/java/com/studytounlock/ui/MainApp.kt app/src/androidTest/java/com/studytounlock/ui/HomeDashboardScreenTest.kt
git commit -m "test: verify stitch dashboard integration"
```
