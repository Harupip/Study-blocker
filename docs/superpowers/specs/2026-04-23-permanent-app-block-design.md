# Permanent App Block Design

## Goal

Add a per-app "permanent block" mode that keeps the current blocking overlay flow, but never grants a timed unlock for that app.

## User Experience

- A blocked app can be configured in one of two modes:
  - `Timed unlock`: current behavior, where passing the review grants access for a configured number of minutes.
  - `Permanent block`: the app is always intercepted and the blocking overlay is shown, but no unlock session is created.
- When the user opens a permanently blocked app:
  - the accessibility service sends the device to Home
  - the app overlay is shown
  - the user can still tap into the review flow
  - completing the review does not open the target app
- The overlay result state should explicitly say that the app remains blocked.

## Data Model

- Extend blocked-app rules with a block mode field.
- Keep existing `unlockDurationMinutes` for timed mode.
- Permanent mode ignores unlock duration at decision time and at submit time.
- Existing rules should default to timed mode to preserve current behavior.

## Domain Behavior

### Blocking decision

- `BlockingCoordinator` continues to block permanently blocked apps whenever their rule is active.
- Existing active unlock sessions only bypass blocking for timed mode.
- For permanent mode, active unlock lookup is irrelevant and should not allow passage.

### Review completion

- `LockViewModel.submit()` still scores and records analytics for both modes.
- Timed mode keeps current behavior and grants unlock sessions.
- Permanent mode never calls `grantUnlock`.

### Unlock expiry

- The expiry alarm flow remains only for timed mode.
- Permanent mode never schedules expiry because no unlock is ever created.

## UI Changes

### App picker

- Each app row needs a mode selector when enabled.
- Keep the interaction lightweight:
  - turning the switch on enables blocking
  - the user can choose between timed and permanent mode for enabled apps
- Reuse the existing default unlock duration setting only for timed mode.

### Lock screen

- Result copy needs mode-aware messaging:
  - timed mode: unlocked for X minutes
  - permanent mode: review completed, but the app remains blocked

## Testing

- Add unit coverage for route-independent permanent-block behavior:
  - repository/domain rule persistence defaults to timed mode
  - blocking coordinator does not allow permanent mode through even if unlock sessions exist
  - lock submission in permanent mode does not grant unlock
  - timed mode still grants unlock

## Risks

- Room schema change may require migration handling or destructive migration acceptance.
- UI complexity in the app picker should stay minimal to avoid making blocking setup harder.
- Existing blocked apps must continue working as timed-mode rules after the change.
