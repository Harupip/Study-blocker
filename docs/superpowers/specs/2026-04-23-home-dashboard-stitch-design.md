# Home Dashboard Stitch Design

**Goal:** Integrate the Stitch `Home Dashboard` visual direction into the Android Compose app while keeping unfinished product areas behind safe placeholders and inline `TODO` notes.

## Scope

- Rework the current dashboard screen to match the Stitch home layout more closely.
- Update the app shell bottom navigation to `Home`, `Apps`, `Study`, `Analytics`, and `Settings`.
- Add an `Analytics` route with a placeholder screen so the tab is functional.
- Keep the existing onboarding, apps, study sets, and settings flows intact.
- Leave the old global `TopAppBar` disabled in code with a comment so it can be restored later.

## Data Mapping

- `Blocks Active`: map from `MainUiState.blockedApps.count { it.isEnabled }`
- `Successful Unlocks`: map from `MainUiState.dashboardSummary.passedReviews`
- `Currently Blocked`: map from enabled `MainUiState.blockedApps`
- `Day Streak`: temporary static value with inline `TODO` because no production data source exists yet
- `Level`: temporary static value with inline `TODO` because no production data source exists yet

## UX Decisions

- The new home screen owns its visual header instead of relying on the shared `TopAppBar`.
- `Lock Apps` navigates to `app_picker`.
- `Study Sets` navigates to `study_sets`.
- `Currently Blocked > Edit` navigates to `app_picker`.
- `Analytics` opens a placeholder screen that explains the feature is not implemented yet.

## Constraints

- Do not invent backend logic for analytics progression that does not exist.
- Keep code changes focused on navigation shell and dashboard presentation.
- Add inline `TODO` comments for future expansion points instead of half-implementing missing features.
