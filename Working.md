# Study to Unlock MVP Working Checklist

This file tracks what has already been implemented in the current MVP scaffold and what is still pending.

## Completed

- [x] Created Android project structure with Gradle Kotlin DSL
- [x] Added native Android stack setup for Kotlin, Jetpack Compose, Room, Hilt, DataStore, and WorkManager dependencies
- [x] Added Android manifest with Accessibility Service registration
- [x] Added Accessibility Service config XML
- [x] Created application entry point with Hilt
- [x] Created main app activity and Compose app shell
- [x] Added bottom navigation structure for Dashboard, Apps, Study, and Settings
- [x] Implemented onboarding screen
- [x] Implemented permission status checks for Accessibility Service, Usage Access, and exact alarm capability
- [x] Added quick links to open Accessibility and Usage Access settings
- [x] Implemented installed app discovery
- [x] Implemented blocked app data model and repository
- [x] Implemented Room database with tables for:
  - blocked apps
  - schedules
  - question sets
  - questions
  - review sessions
  - unlock sessions
  - app launch attempts
- [x] Added Room DAOs and type converters
- [x] Implemented local preferences repository using DataStore
- [x] Implemented blocking decision coordinator
- [x] Implemented AccessibilityService-based foreground app interception
- [x] Implemented launch flow to send user to Home and open lock screen
- [x] Implemented full-screen `LockActivity`
- [x] Implemented memory reinforcement engine
- [x] Implemented review scoring engine
- [x] Implemented familiarity progression fields:
  - familiarity level
  - last reviewed time
  - next review due
  - correct streak
  - incorrect count
- [x] Implemented temporary unlock session storage and grant flow
- [x] Implemented dashboard summary aggregation
- [x] Implemented dashboard screen with key metrics
- [x] Implemented blocked apps selection screen
- [x] Implemented study content screen with basic custom set creation
- [x] Implemented settings screen with:
  - default unlock duration
  - strict mode toggle
  - permission reminders
- [x] Seeded sample learning content for MVP review flow
- [x] Added README with setup instructions and Android limitation notes
- [x] Added a basic unit test scaffold for review scoring
- [x] Updated `.gitignore` for Android project outputs

## Not Done Yet

- [ ] Verify the project builds successfully in Android Studio
- [ ] Run unit tests and fix any compile/runtime issues
- [ ] Add Gradle wrapper files (`gradlew`, `gradlew.bat`, `gradle/wrapper/*`)
- [ ] Implement precise unlock expiry recovery with `AlarmManager` or background worker
- [ ] Implement scheduled blocking UI and full schedule editing flow
- [ ] Connect scheduled rules fully into the app management screens
- [ ] Add editing UI for questions inside custom study sets
- [ ] Add delete/edit actions for study sets and study items
- [ ] Add learning progress details per item and per set in the UI
- [ ] Improve review session UX for flashcard-specific interactions
- [ ] Improve answer validation rules for typing questions
- [ ] Prevent duplicate analytics entries more carefully across all blocker edge cases
- [ ] Add stricter anti-bypass warnings when permissions are disabled during active usage
- [ ] Add notification or visible status indicator for active unlock sessions
- [ ] Add better app labels/icons in analytics and lock flow
- [ ] Add localization support
- [ ] Add more test coverage for:
  - blocking decisions
  - schedule evaluation
  - unlock expiry
  - repository logic
  - Compose UI flows
- [ ] Validate behavior on real Android devices and different OEMs
- [ ] Optimize debounce logic for repeated accessibility events
- [ ] Prepare release signing and APK build process

## Known Constraints

- [ ] Build verification was not completed in this environment because `java` and `gradle` were not available on PATH.
- [ ] The current blocker is MVP-level and best-effort only, due to Android platform restrictions.
- [ ] GitNexus impact analysis workflow could not be used meaningfully because the repo started empty and the in-session GitNexus MCP resources were not available.
