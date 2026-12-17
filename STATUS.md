# DailyZen — Wiring Status (`agent/wire`)

**Branch:** `agent/wire` (branched from `origin/main`)
**Build & Test Command:** `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ANDROID_HOME=/opt/android-sdk ./gradlew assembleDebug test --no-daemon`

## Task Progress
- [x] **Task 1 — App Shell & Hilt NavGraph:** Confirmed `@HiltAndroidApp` on `DailyZenApplication` and `android:name=".DailyZenApplication"` in `AndroidManifest.xml`; added `@AndroidEntryPoint` on `MainActivity`; added `AppShellViewModel` and `LocalPlainMidnightBackground`; replaced all `viewModel()` and `remember { mutableStateOf }` data state in `NavGraph` with `hiltViewModel()` and dedicated `@HiltViewModel` classes. (`assembleDebug` + `test` passed)
- [x] **Task 2 — Home:** Added `dailyFocusGoalMinutes` to `UserSettings` and `DailyZenPreferencesDataStore`; wired `HomeViewModel` to `UserPreferencesRepository`, `HabitRepository`, `HabitCompletionRepository`, `TodoRepository`, `ReflectionEntryRepository`, `FocusSessionRepository`, `MoodRecordRepository`, and `ObserveStreaksUseCase`; added `HomeViewModelTest` (3 tests passing). (`assembleDebug` + `test` passed)
- [x] **Task 3 — Habits:** Wired `HabitsViewModel` to `HabitRepository`, `HabitCompletionRepository`, and `StreakCalculator`; added daily completion toggle and 14-day history strip in `HabitsScreen`; added `HabitsViewModelTest` (2 tests passing). (`assembleDebug` + `test` passed)
- [x] **Task 4 — Tasks (To-do):** Wired `TasksViewModel` to `TodoRepository` (create, edit, complete, due date chips, Low/Normal/High priority, delete); updated `TasksScreen` and `NavGraph`; added `TasksViewModelTest` (1 test passing). (`assembleDebug` + `test` passed)
- [x] **Task 5 — Focus + Session Complete:** Wired `FocusViewModel` (`FocusTagRepository`, `FocusSessionRepository`, `AppPolicyRepository`, `UserPreferencesRepository`, `SavedStateHandle` for pause/resume/running rotation survival; no foreground service) and `SessionCompleteViewModel` (`FocusSessionRepository`, `MoodRecordRepository` saving optional mood as `MoodRecord`); added `FocusViewModelTest` (4 tests) and `SessionCompleteViewModelTest` (2 tests). (`assembleDebug` + `test` passed)
- [x] **Task 6 — Journal List + Write Editor:** Wired `JournalViewModel` (`JournalEntryRepository`, search, Entries/Ratings tabs, open-by-id) and `WriteJournalViewModel` (`JournalEntryRepository`, `SavedStateHandle`, create/edit/delete, image URI attachments); added editorial photo picker (`OpenDocument`) + Coil thumbnails with graceful missing-file placeholder in `WriteJournalScreen`; added `JournalViewModelTest` (1 test) and `WriteJournalViewModelTest` (2 tests). (`assembleDebug` + `test` passed)
- [x] **Task 7 — Morning / Evening Reflection:** Wired `ReflectionViewModel` to `ReflectionEntryRepository`, `MoodRecordRepository`, and `UserPreferencesRepository` (configurable prompts from DataStore, same-day prefill, persists `ReflectionEntry` + timestamped `MoodRecord` with `MORNING`/`EVENING` period); added `ReflectionViewModelTest` (2 tests passing). (`assembleDebug` + `test` passed)
- [x] **Task 8 — Daily Timeline:** Wired `DailyTimelineViewModel` to `GetDailyTimelineUseCase` over separate tables (Day/Week/Month ranges, prev/next period navigation via `LocalDateKey`); added `DailyTimelineViewModelTest` (1 test passing). (`assembleDebug` + `test` passed)
- [x] **Task 9 — Mood Trends:** Wired `MoodTrendsViewModel` to `MoodRecordRepository` (current calendar year default, year selector, yearly average, 12 monthly averages, previous-year comparison); added `MoodTrendsViewModelTest` (1 test passing). (`assembleDebug` + `test` passed)
- [x] **Task 10 — Analytics:** Wired `AnalyticsViewModel` to `FocusSessionRepository`, `MoodRecordRepository`, `HabitRepository`, `HabitCompletionRepository`, `JournalEntryRepository`, and `ReflectionEntryRepository` (Overview metrics + Day/Week/Month/Year range selector, Focus/Mood/Habits year heatmaps + selected-day sheet, >=14 active-day threshold for Patterns, >=14 paired-observation threshold with association wording for Correlations, descriptive Wellbeing indicators); added `AnalyticsViewModelTest` (3 tests passing). (`assembleDebug` + `test` passed)
- [ ] **Task 11 — Settings + App Blocklist**
- [ ] **Task 12 — Onboarding**
- [ ] **Task 13 — Legacy UI Cleanup**

## Notes & Discrepancies
- Docs location: Specs live under `agentreadthis/` (`agentreadthis/DESIGN.md`, `agentreadthis/IMPLEMENTATION_PLAN.md`, `agentreadthis/PROTOTYPE_MAP.md`); `docs/BASELINE.md` exists from Phase 0.
- Gradle & Manifest edits: None required.
