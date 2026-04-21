# Study to Unlock

Study to Unlock is a local-first Android MVP that blocks selected social media apps and requires a short memory review session before temporary access is granted.

## What this MVP includes

- Kotlin + Jetpack Compose Android app
- AccessibilityService-based app interception
- Lock screen review flow driven by learning progress, not random quizzes
- Room database for blocked apps, learning items, review sessions, unlock sessions, and analytics
- App picker, onboarding, dashboard, study-set management, and settings
- Temporary unlock sessions with configurable default durations

## How app blocking works on Android

The app uses an `AccessibilityService` to monitor foreground-window changes. When a blocked package becomes active, the service checks whether:

- the app is currently within an active block rule
- the app already has a live unlock session

If the app should still be blocked, the service sends the user to Home and launches the app's own full-screen `LockActivity`. That lock screen builds a short review session from due and weak learning items. Passing the review creates a timed unlock session for the blocked package.

### Platform limits

- This is a best-effort blocker, not system-level enforcement.
- Some devices may briefly show the target app before interception completes.
- Users can still bypass the blocker by disabling Accessibility permission, removing Usage Access, force stopping the app, or uninstalling the APK.
- This MVP intentionally avoids device admin and enterprise device-owner controls.

## Project structure

- `app/src/main/java/com/studytounlock/data`: Room entities, DAOs, repositories, DataStore preferences
- `app/src/main/java/com/studytounlock/domain`: blocking and memory reinforcement logic
- `app/src/main/java/com/studytounlock/platform`: Android-specific services and permission checks
- `app/src/main/java/com/studytounlock/ui`: Compose screens and lock flow

## Setup

1. Open this folder in Android Studio.
2. Let Android Studio install the Android SDK and Gradle dependencies for API 35.
3. Sync the project.
4. Build and install the app on a physical Android device or emulator.
5. Open the app and complete onboarding.
6. Grant:
   - Accessibility Service
   - Usage Access
7. Select one or more distracting apps to block.

## Recommended test flow

1. Add a blocked app such as Facebook or YouTube.
2. Open the blocked app.
3. Verify the lock screen appears with a short review session.
4. Pass the review and confirm the app is unlocked for the chosen duration.
5. Wait for expiry and confirm the next open attempt is blocked again.

## Notes

- The environment used to generate this repo did not have `java` or `gradle` available, so the project was created directly from source without an in-session compile.
- The next practical step is opening the project in Android Studio, syncing dependencies, and fixing any environment-specific SDK or plugin version mismatches if Android Studio suggests them.
