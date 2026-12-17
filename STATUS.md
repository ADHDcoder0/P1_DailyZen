# DailyZen — Wiring Status (`agent/wire`)

**Branch:** `agent/wire` (branched from `origin/main`)  
**Build & Test Verification:** `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ANDROID_HOME=/opt/android-sdk ./gradlew assembleDebug test --no-daemon` — **PASSED**

---

## 1. Release 1 Screens Wired

1. **App Shell & Navigation** ([DailyZenApplication.kt](app/src/main/java/com/example/dailyzen/DailyZenApplication.kt), [MainActivity.kt](app/src/main/java/com/example/dailyzen/MainActivity.kt), [AppShellViewModel.kt](app/src/main/java/com/example/dailyzen/AppShellViewModel.kt), [NavGraph.kt](app/src/main/java/com/example/dailyzen/navigation/NavGraph.kt)):
   - Confirmed `@HiltAndroidApp` on `DailyZenApplication` and `android:name=".DailyZenApplication"` in `AndroidManifest.xml`.
   - Added `@AndroidEntryPoint` on `MainActivity`.
   - Replaced all `viewModel()` calls and `remember { mutableStateOf }` data state in `NavGraph` with `hiltViewModel()` and dedicated `@HiltViewModel` classes.
   - Wired `AppShellViewModel` (`UserPreferencesRepository`) for `reduceMotion`, `plainBackground` (`LocalPlainMidnightBackground` in [Theme.kt](app/src/main/java/com/example/dailyzen/ui/theme/Theme.kt) / [Surfaces.kt](app/src/main/java/com/example/dailyzen/ui/components/Surfaces.kt)), and first-launch `Welcome` vs. later-launch `Home` routing.
2. **Home** ([HomeViewModel.kt](app/src/main/java/com/example/dailyzen/feature/home/ui/HomeViewModel.kt), [HomeScreen.kt](app/src/main/java/com/example/dailyzen/feature/home/ui/HomeScreen.kt)):
   - Wired greeting, weekly date selector, morning/evening reflection status, habits preview + daily toggle, tasks preview + completion toggle, mood check-in persistence (`MoodRecordRepository`), focus summary/goal progress, and streak (`ObserveStreaksUseCase`).
3. **Habits** ([HabitsViewModel.kt](app/src/main/java/com/example/dailyzen/feature/habits/ui/HabitsViewModel.kt), [HabitsScreen.kt](app/src/main/java/com/example/dailyzen/feature/habits/ui/HabitsScreen.kt)):
   - Wired create, edit, delete, daily completion toggle, 14-day recent history strip, and current/longest streak (`HabitRepository`, `HabitCompletionRepository`, `StreakCalculator`).
4. **Tasks (To-do)** ([TasksViewModel.kt](app/src/main/java/com/example/dailyzen/feature/todo/ui/TasksViewModel.kt), [TasksScreen.kt](app/src/main/java/com/example/dailyzen/feature/todo/ui/TasksScreen.kt)):
   - Wired create, edit, complete/uncomplete, due date selection, Low/Normal/High priority, and delete (`TodoRepository`).
5. **Focus + Session Complete** ([FocusViewModel.kt](app/src/main/java/com/example/dailyzen/feature/focus/ui/FocusViewModel.kt), [SessionCompleteViewModel.kt](app/src/main/java/com/example/dailyzen/feature/focus/ui/SessionCompleteViewModel.kt)):
   - Wired focus/break presets, `FocusTagRepository`, `AppPolicyRepository` blocked count, `UserPreferencesRepository` defaults, `SavedStateHandle` timer pause/resume/running rotation survival, and `FocusSession` persistence (`COMPLETED` / `INTERRUPTED`). Foreground service intentionally NOT implemented.
   - `SessionCompleteViewModel` updates `FocusSession.completionMood` and persists optional mood as a `MoodRecord`.
6. **Journal List + Write Editor** ([JournalViewModel.kt](app/src/main/java/com/example/dailyzen/feature/journal/ui/JournalViewModel.kt), [WriteJournalViewModel.kt](app/src/main/java/com/example/dailyzen/feature/journal/ui/WriteJournalViewModel.kt), [JournalListScreen.kt](app/src/main/java/com/example/dailyzen/feature/journal/ui/JournalListScreen.kt), [WriteJournalScreen.kt](app/src/main/java/com/example/dailyzen/feature/journal/ui/WriteJournalScreen.kt)):
   - Wired search, Entries/Ratings tabs, create/edit/delete entries (`JournalEntryRepository`), and image URI attachments (`ActivityResultContracts.OpenDocument` + `JournalImage` persistence + Coil `SubcomposeAsyncImage` with graceful missing-file fallback).
7. **Morning / Evening Reflection** ([ReflectionViewModel.kt](app/src/main/java/com/example/dailyzen/feature/journal/ui/ReflectionViewModel.kt)):
   - Wired configurable prompts from DataStore (`UserPreferencesRepository`), same-day prefill, and persistence of `ReflectionEntry` + timestamped `MoodRecord` (`MORNING` / `EVENING`).
8. **Daily Timeline** ([DailyTimelineViewModel.kt](app/src/main/java/com/example/dailyzen/feature/journal/ui/DailyTimelineViewModel.kt)):
   - Wired to existing `GetDailyTimelineUseCase` dynamically combining separate Room tables (no single event table created), with Day/Week/Month range switching and period navigation.
9. **Mood Trends** ([MoodTrendsViewModel.kt](app/src/main/java/com/example/dailyzen/feature/analytics/ui/MoodTrendsViewModel.kt)):
   - Computed from stored `MoodRecord`s (`MoodRecordRepository`) with year selector, yearly average, 12 monthly averages, and previous-year comparison.
10. **Analytics** ([AnalyticsViewModel.kt](app/src/main/java/com/example/dailyzen/feature/analytics/ui/AnalyticsViewModel.kt), [AnalyticsContract.kt](app/src/main/java/com/example/dailyzen/feature/analytics/ui/AnalyticsContract.kt), [AnalyticsScreen.kt](app/src/main/java/com/example/dailyzen/feature/analytics/ui/AnalyticsScreen.kt)):
    - Computed Overview metric cards, Day/Week/Month/Year range filtering, Focus/Mood/Habits year heatmaps, and selected-day summary sheet from stored records.
    - Patterns (14 active days minimum) and Correlations (14 paired observations with variance minimum) show insufficient-data states below threshold and use association-only wording.
11. **Settings + App Blocklist** ([SettingsViewModel.kt](app/src/main/java/com/example/dailyzen/feature/settings/ui/SettingsViewModel.kt), [AppBlocklistViewModel.kt](app/src/main/java/com/example/dailyzen/feature/appblocking/ui/AppBlocklistViewModel.kt)):
    - Settings read/write via DataStore (`UserPreferencesRepository`).
    - App Blocklist persists selected apps and schedule mode (`AppPolicyRepository`) only; no blocking, usage access, overlay, or foreground-service logic implemented.
12. **Onboarding** ([WelcomeViewModel.kt](app/src/main/java/com/example/dailyzen/feature/onboarding/ui/WelcomeViewModel.kt)):
    - Persists `OnboardingAnswers` to DataStore, syncs `UserSettings`, creates non-duplicate starter habits, and controls first-launch (`Welcome`) vs. subsequent-launch (`Home`) routing.

---

## 2. Tests Added & Verification Results

Verified with `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ANDROID_HOME=/opt/android-sdk ./gradlew assembleDebug test --no-daemon`:
- `assembleDebug`: **PASSED**
- `testDebugUnitTest`: **41 / 41 PASSED** (0 skipped, 0 failures, 0 errors across 21 test suites)
- `testReleaseUnitTest`: **41 / 41 PASSED** (0 skipped, 0 failures, 0 errors across 21 test suites)

### New Unit Tests Added (with Fake Repositories in `app/src/test/.../fake/FakeRepositories.kt`)
- `AppShellViewModelTest`: 1 test
- `HomeViewModelTest`: 3 tests
- `HabitsViewModelTest`: 2 tests
- `TasksViewModelTest`: 1 test
- `FocusViewModelTest`: 4 tests
- `SessionCompleteViewModelTest`: 2 tests
- `JournalViewModelTest`: 1 test
- `WriteJournalViewModelTest`: 2 tests
- `ReflectionViewModelTest`: 2 tests
- `DailyTimelineViewModelTest`: 1 test
- `MoodTrendsViewModelTest`: 1 test
- `AnalyticsViewModelTest`: 3 tests
- `SettingsViewModelTest`: 1 test
- `AppBlocklistViewModelTest`: 1 test
- `WelcomeViewModelTest`: 1 test

### Existing Tests Retained / Updated & Passing
- `BaselineSmokeTest`: 3 tests (updated to test live `DailyZenRoute` routes and `formatTimerSeconds` after removing legacy prototype files)
- `ExampleUnitTest`: 1 test
- `DailyZenDatabaseDaoTest`: 3 tests
- `DailyZenPreferencesDataStoreTest`: 2 tests (added `dailyFocusGoalMinutes` persistence assertion and `cancelAndJoin` cleanup)
- `RepositoryAndTimelineIntegrationTest`: 3 tests
- `StreakUseCaseTest`: 3 tests

---

## 3. Files Deleted (Task 13 Cleanup)

### Group 13A — Unreachable Legacy Screens (`0b2dd0f`)
- `app/src/main/java/com/example/dailyzen/ui/screens/Analytics.kt`
- `app/src/main/java/com/example/dailyzen/ui/screens/DailyPages.kt` (confirmed no other file declares `package com.example.dailyzen.Page`; removed unused `com.example.dailyzen.Page.background` import from `Timer.kt` before deleting `Timer.kt` in 13B)
- `app/src/main/java/com/example/dailyzen/ui/screens/Dashboard.kt`
- `app/src/main/java/com/example/dailyzen/ui/screens/DetailsPage.kt`
- `app/src/main/java/com/example/dailyzen/ui/screens/JournalPage.kt`
- `app/src/main/java/com/example/dailyzen/ui/screens/Pomodoro.kt`
- `app/src/main/java/com/example/dailyzen/ui/screens/Settings.kt`
- Kept `ui/screens/ComponentGalleryScreen.kt` (new redesign preview gallery).

### Group 13B — Unreachable Legacy Components, Testing & Scripts (`2d8fd79`)
- `app/src/main/java/com/example/dailyzen/ui/components/BottomBar.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/Creasent.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/DailyNumAnime.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/DailyTask.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/DailyTrackerBar.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/DateScroll.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/FAB.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/Graph.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/Greeting.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/HabitBar.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/ImageProgressBar.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/Journal.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/JournalTIle.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/MoodGrit.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/Profile.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/ProgressBar.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/Timer.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/TopBar.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/Vector.kt`
- `app/src/main/java/com/example/dailyzen/ui/components/vector2.kt`
- `app/src/main/java/com/example/dailyzen/ui/testing/HabitbarVectorTest.kt`
- `app/src/main/java/com/example/dailyzen/ui/testing/Vextortest.kt`
- `app/src/main/java/com/example/dailyzen/PathUtil.kt`
- `app/src/main/java/Script.kt`

### Group 13C — Legacy Prototype Data & Unused Theme/Route Symbols (`54e4517`)
- `app/src/main/java/com/example/dailyzen/data/model/Daily.kt`
- `app/src/main/java/com/example/dailyzen/data/model/Habit.kt`
- `app/src/main/java/com/example/dailyzen/data/model/Journal.kt`
- `app/src/main/java/com/example/dailyzen/data/model/Values.kt`
- Removed unused `AppTypography` + `AgileFont` import from `ui/theme/Type.kt` and unused legacy compatibility color tokens from `ui/theme/Color.kt`.
- **Kept `navigation/Screen.kt`**: `DailyZenRoute` (used by `MainActivity.kt` and `NavGraph.kt`) is defined in `navigation/Screen.kt`. Removed only the unused legacy `sealed class Screen` from inside `Screen.kt`.

---

## 4. Deviations & Doc/Code Discrepancies

- **Doc paths:** The prompt refers to `docs/DESIGN.md` and `docs/IMPLEMENTATION_PLAN.md`; the repository stores these under `agentreadthis/DESIGN.md` and `agentreadthis/IMPLEMENTATION_PLAN.md` (with `docs/BASELINE.md` from Phase 0).
- **`UserSettings.dailyFocusGoalMinutes`:** Added `dailyFocusGoalMinutes: Int = 50` to `UserSettings` and persisted it in `DailyZenPreferencesDataStore` (`settings_daily_focus_goal`, falling back to `onboarding_focus_goal_minutes` / `50`) so both Home's goal progress bar and Settings' daily focus goal selector share a real persisted value.
- **Analytics `yearActiveDaysCount`:** Added `yearActiveDaysCount` to `AnalyticsUiState` so the Patterns tab checks the 14-active-day threshold against the selected year even if Overview is currently viewing `Day` or `Week`.
- **Gradle & Manifest edits:** None made (`app/build.gradle.kts`, `gradle/libs.versions.toml`, and `app/src/main/AndroidManifest.xml` were not modified).

---

## 5. Blockers & Device Verification Disclaimer

- **Blockers:** None (`BLOCKERS.md` contains only the pre-existing `agent/data` note from the earlier branch).
- **Device verification:** All changes are **implemented, NOT device-verified** — only headless Linux JVM/Robolectric unit tests and Debug/Release builds ran in this container; no emulator or physical Android device was attached.

---

## 6. Manual Device Checklist

- [ ] Create a habit, a task, a journal entry (with an attached image), a morning/evening reflection, and a focus session (with post-session mood); also test screen rotation while the focus timer is running/paused.
- [ ] Force-close and reopen the app, and confirm all created items, settings, and blocklist app toggles persisted.
- [ ] Check the Daily Timeline, Mood Trends, and Analytics heatmap (Focus / Mood / Habits + selected-day sheet) match what you created, and confirm Patterns/Correlations show insufficient-data notices below 14 days.
- [ ] Check first-launch onboarding (fresh install opens Welcome and saves answers/starter habits) versus later launches (reopening goes directly to Home).
