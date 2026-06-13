# ScreenGuard

A lightweight Android app that helps reduce daily screen time using the
**20-20-20 rule** (every 20 minutes, look at something 20 feet away for 20
seconds) and a streak-based gamification system.

## Tech stack
- Kotlin + Jetpack Compose (Material 3)
- `UsageStatsManager` for total daily screen time (no per-app tracking, kept
  lightweight)
- Room for local history storage
- DataStore (Preferences) for streak/baseline state
- WorkManager for the 20-20-20 reminder notifications and the daily usage
  sync, fully on-device (no backend/server)

minSdk 26, targetSdk/compileSdk 34.

## How it works

### 1. Baseline week (days 1-7)
Each day's total screen time is recorded. `baselineMaxMillis` tracks the
**worst (highest)** single-day usage seen during this week. No gamification
yet.

### 2. Gamification (day 8 onward)
- **No active streak:** today must use **less** than the current target
  (the last achieved `streakTargetMillis`, or `baselineMaxMillis` if no
  streak has ever started). If it does, the streak starts at 1 and today's
  usage becomes the new target.
- **Active streak:** if today's usage is **at or below** the target, the
  streak continues (+1) and the target stays the same.
- **Streak broken:** if today's usage exceeds the target, the streak resets
  to 0 - but the target is **kept**. The next streak attempt must beat that
  same (lower) target, so the bar only gets harder over time (ratchet-down).

This logic lives in `StreakEngine` (`gamification/StreakEngine.kt`), a pure
function with full unit test coverage in `StreakEngineTest`.

### 3. Daily sync
On app open, `ScreenTimeRepository.syncCompletedDays()` walks forward from
the last processed date through yesterday, querying `UsageStatsManager` for
each day's total foreground time and feeding it through `StreakEngine`. A
`WorkManager` periodic job (`SyncWorker`, every 24h) provides a backup in
case the app isn't opened for a while - any missed days are caught up on the
next sync.

### 4. 20-20-20 reminders
A `WorkManager` periodic job (`ReminderWorker`, every 20 minutes) shows a
notification reminding the user to look 20 feet away for 20 seconds. Can be
toggled from the dashboard.

## Permissions
- **Usage Access** (`PACKAGE_USAGE_STATS`): must be granted manually by the
  user via system settings (the app links directly to
  `Settings.ACTION_USAGE_ACCESS_SETTINGS`).
- **Notifications** (`POST_NOTIFICATIONS`, Android 13+): requested at
  startup for the 20-20-20 reminders.

## Project structure
```
app/src/main/java/com/screenguard/app/
  data/          Room entities/DAO, DataStore prefs, repository
  gamification/  StreakEngine (pure streak state machine)
  tracking/      UsageStatsManager helper, daily sync worker/scheduler
  reminder/      20-20-20 notification worker/scheduler, boot receiver
  ui/            Compose dashboard, view model, theme
```

## Opening the project
Open `android-screentime-app/` in Android Studio (Koala or newer). Gradle
sync will download the Gradle wrapper and dependencies automatically. If
prompted to add a Gradle wrapper, accept it.
