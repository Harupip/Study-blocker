# Permanent App Block Handoff

## Current Branch

- Worktree: `C:\Users\nghia.cd_extremevn\Desktop\Code_Project\Study-blocker\.worktrees\codex-permanent-app-block`
- Branch: `codex/permanent-app-block`

## Goal

Add a per-app `PERMANENT` block mode that still shows the blocking overlay but never grants timed access.

## What Is Already Implemented

- `AppBlockMode` exists in [Models.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/core/model/Models.kt).
- `BlockedAppEntity` stores `blockMode` in [Entities.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/data/local/Entities.kt).
- Room converter for `AppBlockMode` exists in [RoomConverters.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/data/local/RoomConverters.kt).
- Database migration `1 -> 2` for `block_mode` exists in [StudyToUnlockDatabase.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/data/local/StudyToUnlockDatabase.kt) and is registered in [AppModule.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/di/AppModule.kt).
- `BlockedAppsRepository` accepts and preserves `blockMode` in [BlockedAppsRepository.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/data/repository/BlockedAppsRepository.kt).
- `BlockingCoordinator` ignores active unlock sessions for `PERMANENT` rules in [BlockingCoordinator.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/domain/blocking/BlockingCoordinator.kt).
- DI wiring for `ActiveUnlockProvider` and `UnlockExpirySchedulerContract` exists in [PlatformBindingsModule.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/di/PlatformBindingsModule.kt).
- `LockActivity`/`LockViewModel` now receive `blockMode`, and permanent mode does not call `grantUnlock()` in:
  - [BlockLauncher.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/platform/blocking/BlockLauncher.kt)
  - [AppBlockAccessibilityService.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/platform/blocking/AppBlockAccessibilityService.kt)
  - [LockActivity.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/ui/lock/LockActivity.kt)
  - [LockViewModel.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/ui/lock/LockViewModel.kt)
- App picker now exposes `Timed` vs `Permanent` in [MainApp.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/ui/MainApp.kt).
- `MainViewModel` forwards `blockMode` and cancels expiry alarms when:
  - a permanent block is chosen
  - a blocked app is removed
  in [MainViewModel.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/ui/MainViewModel.kt).
- `UnlockExpirySchedulerContract.cancel()` exists in [UnlockExpiryMonitor.kt](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/app/src/main/java/com/studytounlock/platform/blocking/UnlockExpiryMonitor.kt).

## What Was Intentionally Skipped

- All newly added tests were deleted on request.
- No further automated test coverage should be added unless the request changes.

## Last Verified Command

The latest successful compile check was:

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :app:compileDebugKotlin
```

Result: `BUILD SUCCESSFUL`

## Important Local Setup

The worktree needs its own `local.properties` for Android SDK resolution:

- [local.properties](C:/Users/nghia.cd_extremevn/Desktop/Code_Project/Study-blocker/.worktrees/codex-permanent-app-block/local.properties)

Without that file, Gradle in the worktree fails before Kotlin compilation.

## Remaining Work

- Manual device/emulator verification is still needed:
  - turn on `Permanent` for one app
  - open the app
  - confirm lock screen appears
  - pass review
  - confirm app still stays blocked
  - switch app back to `Timed`
  - confirm timed unlock still works
  - remove blocked app entirely
  - confirm stale expiry alarm does not relaunch overlay later
- Commit the feature branch once manual verification is acceptable.

## Suggested Next Commands

```powershell
git -C 'C:\Users\nghia.cd_extremevn\Desktop\Code_Project\Study-blocker\.worktrees\codex-permanent-app-block' status --short
```

```powershell
$env:JAVA_HOME='C:\Program Files\Android\Android Studio\jbr'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\gradlew.bat :app:compileDebugKotlin
```

```powershell
git -C 'C:\Users\nghia.cd_extremevn\Desktop\Code_Project\Study-blocker\.worktrees\codex-permanent-app-block' diff --stat
```
