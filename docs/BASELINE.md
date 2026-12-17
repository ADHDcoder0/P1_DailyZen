# DailyZen — Phase 0 Baseline Audit (DZ-001, DZ-002)

> Audited on branch `agent/data` at baseline `main` (`1482fb3`), prior to Phase 1–2 changes.
> Note: Device-dependent features (foreground service, usage access, overlay permission, app blocking) cannot be verified in this headless Docker environment and must be treated as **NOT device-verified** until tested on physical hardware/emulator.

---

## 1. Repository & Documentation Discrepancies

1. **Documentation & Prototype Paths**:
   - The prompt references `docs/IMPLEMENTATION_PLAN.md`, `docs/DESIGN.md`, `docs/PROTOTYPE_MAP.md`, and `reference/prototype/`.
   - In the repository, these files actually live under `agentreadthis/`:
     - `agentreadthis/IMPLEMENTATION_PLAN.md`
     - `agentreadthis/DESIGN.md`
     - `agentreadthis/PROTOTYPE_MAP.md`
     - `agentreadthis/code/` (React 19 + Vite + Tailwind 4 prototype)
2. **Root Package Name**:
   - `agentreadthis/IMPLEMENTATION_PLAN.md` §4 proposes `com.dailyzen`.
   - `app/build.gradle.kts` (`namespace = "com.example.dailyzen"`, `applicationId = "com.example.dailyzen"`) and all existing Kotlin files use `com.example.dailyzen`.
   - **Decision**: Keep `com.example.dailyzen` to avoid merge conflicts with Agent A (UI).
3. **`minSdk` vs Phase 1 Target**:
   - `app/build.gradle.kts` specifies `minSdk = 24` (`compileSdk = 36`, `targetSdk = 36`).
   - `agentreadthis/IMPLEMENTATION_PLAN.md` Phase 1 mentions "render on API 26+ with blur fallback", and `agentreadthis/DESIGN.md` §6 specifies `Modifier.blur`/RenderEffect on API 31+ with opaque fallback below API 31.
   - Data/domain code should remain API 24+ compatible without relying on `java.time` unless core library desugaring is enabled.
4. **Package vs Directory Mismatch**:
   - `app/src/main/java/com/example/dailyzen/ui/screens/DailyPages.kt` declares `package com.example.dailyzen.Page` instead of `com.example.dailyzen.ui.screens`.

---

## 2. Navigation Audit (`navigation/Screen.kt`, `navigation/NavGraph.kt`, `ui/components/BottomBar.kt`)

### Defined Routes (`Screen` sealed class in `navigation/Screen.kt`)

| Sealed Object | Route | Title | Registered in `NavGraph.kt` | Notes |
|---|---|---|---|---|
| `Screen.Home` | `"home"` | `"Home"` | Yes (`DashBoard`) | Start destination |
| `Screen.Analytics` | `"analytics"` | `"Analytics"` | Yes (`Analytics`) | Hosts `DailyPages` tabs |
| `Screen.Daily` | `"Daily"` | `"Daily"` | **NO (Missing at baseline; fixed in Phase 0)** | Called by `DateScroll.kt:77`; caused `IllegalArgumentException` crash |
| `Screen.Settings` | `"Setting"` | `"Settings"` | Yes (`Settings`) | Note singular `"Setting"` route |
| `Screen.Pomodoro` | `"pomodoro"` | `"Pomodoro"` | Yes (`Pomodoro`) | Hosts `Timer` |
| `Screen.Details` | `"Details/{habitId}"` | `"Details"` | Yes (`DetailsPage`) | Looks up `habitList` by `Int` ID; silently renders empty if null |
| `Screen.Journal` | `"Journal"` | `"Journal"` | Yes (`JournalPage`) | Grid of `JournalList` |
| `Screen.JournalDaily` | `"journal/{journalId}"` | `"journal"` | Yes (`Journal` editor) | Looks up `JournalList` by `Int` ID; silently renders empty if null |
| `Screen.DetailsH` | `"DetailsH/{dailyId}"` | `"DetailsH"` | Yes (`DetailsPage`) | Looks up `DailyList` by `Int` ID; silently renders empty if null |

### Additional Navigation Issues
- **BottomBar order (`ui/components/BottomBar.kt:19-26`)**: Current order is `Home`, `Analytics`, `Journal`, `Pomodoro`, `Settings`. Target in `DESIGN.md` §7 is `Home · Analytics · Focus · Journal · Settings` with Focus raised in the center.
- **FAB (`ui/components/FAB.kt:39-46`)**: Clicking the floating action button always navigates to `Screen.Home.route` rather than opening a quick-action menu or create flow.
- **Missing routes for Release 1**: No routes yet for Onboarding/Welcome, Habits CRUD, To-do, Morning/Evening Reflection, Focus Session completion, or App Blocklist.

---

## 3. Screens & Composables Inventory

### Screens (`app/src/main/java/com/example/dailyzen/ui/screens/` + `MainActivity.kt`)
- `MainActivity` (`MainActivity.kt`): Hosts `DailyZenTheme`, `Scaffold` with `BottomBar`, `FAB`, and `SetupNavGraph`.
- `DashBoard` (`ui/screens/Dashboard.kt`): `TopBar`, `Greeting("Kushagra")`, `DateScroll`, `MoodGrit`, and `LazyColumn` of `habitList` rendered with `HabitBar`.
- `Analytics` (`ui/screens/Analytics.kt`): Three static filter chips (`Today`, `Weekly`, `Monthly`) all rendering `DailyPages(...)` with hardcoded date/day strings; imports `Graph`, `websiteVisits`, `websiteVisits2`, `JournalTile`, etc. without using them.
- `DailyPages` (`ui/screens/DailyPages.kt`, package `com.example.dailyzen.Page`): Date header, `Task` card (`ProgressBar`), `Mood` card (static emoji), `Your Journal` card (buttons for add/list/streak `"99"`), and `DailyList` items via `DailyTrackerBar`.
- `DetailsPage` (`ui/screens/DetailsPage.kt`): Displays `TopBar(title)`, hardcoded `LinearProgressIndicator(0.7f)`, and raw `percent`/`Max` texts.
- `JournalPage` (`ui/screens/JournalPage.kt`): 2-column `LazyVerticalGrid` of `JournalList` rendered with `JournalTile`, plus hardcoded `"$Date October"` / `"Sunday"` header.
- `Pomodoro` (`ui/screens/Pomodoro.kt`): Renders `TopBar("Pomodoro")` and `Timer()`.
- `Settings` (`ui/screens/Settings.kt`): Renders `TopBar("Settings")`, `Profile("User")` (which actually displays `userName` instead of the `name` param), and two unpersisted `Switch` rows (`Dark/Light Mode`, `Notification ON/OFF`) that only log to `Log.d`.

### Active Components (`app/src/main/java/com/example/dailyzen/ui/components/` & `ui/testing/`)
- `BottomBar` (`BottomBar.kt`): Standard Material 3 `NavigationBar`.
- `DailyTrackerBar` (`DailyTrackerBar.kt`): Card using `Vextor` background and `ImageProgressBar`.
- `DateScroll` (`DateScroll.kt`): Horizontal `LazyRow` of 365 buttons; navigates to `Screen.Daily.route`.
- `FAB` (`FAB.kt`): `ExtendedFloatingActionButton` navigating to `Screen.Home.route`.
- `Greeting` (`Greeting.kt`): `"Welcome Back , $name"` / `" Make the day Count!!"`.
- `HabitBar` (`HabitBar.kt`): Card using `Vextor` background and `ProgressBar`.
- `ImageProgressBar` (`ImageProgressBar.kt`): Animated `Canvas` arc around an avatar/icon `Image`.
- `Journal` (`Journal.kt`): Title and body `TextField` editor; edits local `remember` state only (no save/persistence).
- `JournalTile` (`JournalTIle.kt`): Square tile with `Vextor` wave background, date, and title.
- `MoodGrit` (`MoodGrit.kt`): Grit card (`ProgressBar("Daily Task", 0.8f, 160)`), static Mood emoji card, and static Journal streak `"99"` card.
- `Profile` (`Profile.kt`): Avatar `Image` (`R.drawable.avatartwo`) with gradient overlay and `userName` text.
- `ProgressBar` (`ProgressBar.kt`): Animated circular `Canvas` arc with center numeric count.
- `Timer` (`Timer.kt`): Local-state countdown timer with presets `25`, `40`, `55`, and random `*+*`.
- `TopBar` (`TopBar.kt`): Material 3 `TopAppBar` with vertical gradient background.
- `Vextor` (`ui/testing/Vextortest.kt`): Active wave background `Canvas` used by `HabitBar`, `DailyTrackerBar`, and `JournalTile`.

---

## 4. Hardcoded Colors & Theme Audit

### Direct `androidx.compose.ui.graphics.Color.*` Literals in UI Files
- `MainActivity.kt:36`: `Color.Transparent`
- `ui/components/BottomBar.kt:39-40`: `Color.Transparent`, `Color.White`
- `ui/screens/DailyPages.kt:106, 138`: `Color.DarkGray`
- `ui/components/DateScroll.kt:50, 62`: `Color.Transparent`
- `ui/components/Graph.kt:42, 45, 58`: `Color.White`, `Color.Transparent`, `Color.Red`
- `ui/components/Greeting.kt:29, 45`: `Color.Transparent`
- `ui/components/HabitBar.kt:65`: `Color.White`
- `ui/components/ImageProgressBar.kt:71`: `Color.Transparent`
- `ui/components/Journal.kt:97-101`: `Color.Transparent`, `Color.DarkGray`, `Color.Green`, `Color.Yellow`, `Color.Black`
- `ui/components/MoodGrit.kt:50, 86, 121`: `Color.DarkGray`
- `ui/components/Profile.kt:36, 56`: `Color.Black`, `Color.Transparent`
- `ui/components/Timer.kt:118, 149, 171, 193, 216`: `Color.Black`
- `ui/components/TopBar.kt:37, 54`: `Color.Gray`, `Color.Transparent`
- `ui/components/vector2.kt:34`: `Color.DarkGray`
- `ui/testing/HabitbarVectorTest.kt:49, 59`: `Color.Gray`, `Color.White`

### Theme & Data Coupling Notes
- `ui/theme/Color.kt` uses a dark gray Material palette (`Background = #121212`, `Surface = #1E1E1E`, `Dark = #1C3B98`) rather than the `DESIGN.md` §3 midnight palette (`#091322`, `#17263A`, `#FF786F`, etc.).
- Screens and components reference `Background`, `Surface`, `OnPrimary`, `White`, etc. directly instead of `MaterialTheme.colorScheme`.
- `data/model/Habit.kt`, `data/model/Daily.kt`, and `data/model/Journal.kt` embed Compose `Color` instances directly inside data models; `data/model/Values.kt` defines `AgileFont` (`FontFamily`).
- `ui/theme/Theme.kt` enables `dynamicColor = true` by default on Android 12+ and maps `AppTypography` (using `R.font.mooxy`) instead of DM Sans.

---

## 5. Static & Sample Data Inventory

| Location | Symbol / Value | Details |
|---|---|---|
| `data/model/Habit.kt` | `habitList` | 8 hardcoded habits (`Cycling`, `Running`, `DSA`, `Kotlin`, `Task`, `Flask`, plus inappropriate placeholders `Murder`, `Human` — removed in Phase 0) |
| `data/model/Daily.kt` | `DailyList` | 4 hardcoded trackers (`Step`, `Water`, `Sleep`, `Screen`) |
| `data/model/Journal.kt` | `JournalList` | 8 hardcoded October journal entries (`id` 1..8) |
| `data/model/Values.kt` | `userName` | Hardcoded `"Kushagra"` |
| `ui/components/Graph.kt` | `websiteVisits`, `websiteVisits2` | Two 12-element `List<Float>` arrays |
| `ui/screens/Analytics.kt` | `"08-11-2025"`, `8`, `"Sunday"` | Hardcoded date/day passed to `DailyPages` |
| `ui/screens/DailyPages.kt` | `"$Date October"`, `0.8f`, `"99"` | Hardcoded month, task progress, emoji mood, and journal streak |
| `ui/components/MoodGrit.kt` | `0.8f`, `160`, `"99"` | Hardcoded Grit progress, emoji mood, and journal streak |
| `ui/screens/JournalPage.kt` | `Date = 30`, `Day = "Sunday"`, `"October"` | Hardcoded default header values |
| `ui/screens/DetailsPage.kt` | `0.7f` | Hardcoded `LinearProgressIndicator(0.7f)` |
| `ui/screens/Dashboard.kt` | `Greeting("Kushagra")` | Hardcoded greeting name |
| `ui/components/DateScroll.kt` | `365` items, `(index % 31) + 1`, `day[index % 7]` | Synthetic 365-item list not tied to calendar dates |

---

## 6. Unused & Experimental Files

| File / Asset | Status | Notes |
|---|---|---|
| `app/src/main/java/Script.kt` | Unused | Entirely commented out (`CurrentTimeDisplay`) |
| `ui/components/Creasent.kt` | Unused | Empty `Canvas` with empty `Path()` |
| `ui/components/DailyNumAnime.kt` | Unused | Contains only `package com.example.dailyzen.ui.components` |
| `ui/components/DailyTask.kt` | Unused | Empty `@Composable fun Dailytask()` |
| `ui/components/Graph.kt` | Unused | Imported in `Analytics.kt` but never rendered |
| `ui/components/Vector.kt` | Unused | Superseded by `Vextor` in `ui/testing/Vextortest.kt` |
| `ui/components/vector2.kt` | Unused | Unused wave preview composable |
| `ui/testing/HabitbarVectorTest.kt` | Unused | `HabtBar` experimental duplicate of `HabitBar` |
| `PathUtil.kt` | Partially used | Used only by `Vector.kt`, `vector2.kt`, and `Vextortest.kt` |
| `res/drawable/robotgirl.png`, `roobogirl2.png`, `mipmap-*/logotrial.webp` | Unused | Drawables not referenced in code |
| `res/font/agile.otf`, `agilee.ttf` | Unused | Only `mooxy.ttf` is referenced in `Values.kt` |
| `res/values/strings.xml` (`affirmation1`..`affirmation10`) | Unused | Affirmation strings not referenced in code |

---

## 7. Crash Risks & Technical Debt

| Severity | Location | Issue | Phase 0 Action |
|---|---|---|---|
| **CRITICAL** | `ui/components/DateScroll.kt:77` + `navigation/NavGraph.kt` | Tapping any date item navigates to `Screen.Daily.route` (`"Daily"`), which is missing from `NavGraph.kt` → `IllegalArgumentException: Navigation destination that matches route Daily cannot be found` | **Fixed in Phase 0**: registered `Screen.Daily.route` in `NavGraph.kt` |
| **HIGH** | `ui/components/Graph.kt:31-32, 47-48` | Divides by `(data.size - 1)` and `maxY` without guarding `data.size <= 1` or `maxY == 0f` → `NaN`/`Infinity` path coordinates if called with empty/single-item/zero data | Documented for Agent A (`ui/` owned by Agent A) |
| **MEDIUM** | `data/model/Habit.kt:25-26` | Prototype `habitList` contained inappropriate placeholder items `"Murder"` and `"Human"` | **Fixed in Phase 0**: removed from `habitList` |
| **MEDIUM** | `app/build.gradle.kts:54,65,66` | Duplicate `navigation-compose` dependency (`libs.androidx.navigation.compose` `2.9.5` and `"androidx.navigation:navigation-compose:2.8.0"`); `threetenabp:1.4.6` declared without `AndroidThreeTen.init()` (would throw `ZoneRulesException` if called) | Duplicate dependency queued for removal in Task 2 |
| **LOW** | `MainActivity.kt:29` | `lateinit var navController` reassigned on every recomposition inside `setContent` | Documented for Agent A |
| **LOW** | `ui/components/Timer.kt:197-198,226-230,240` | Random button uses `time * 100000L` (100-second increments instead of minutes); `LaunchedEffect` never resets `isRunning = false` when `remainingTime == 0L` and computes unused `elapsed`; `String.format` lacks explicit `Locale` | Documented for Agent A |
| **LOW** | `ui/components/ProgressBar.kt:92` | `else (!aniPlay)` is a dead boolean expression followed unconditionally by `aniPlay = true` | Documented for Agent A |
| **LOW** | `ui/components/Profile.kt:29,63` | Parameter `name` is ignored; `Text` renders global `userName` instead | Documented for Agent A |
| **LOW** | `navigation/NavGraph.kt:58-90` | `Details`, `JournalDaily`, `DetailsH` render an empty composable when ID lookup returns `null` | Documented for Agent A / Phase 3 |

---

## 8. Phase 0 Verification Summary

- `gradlew` converted to LF line endings and executable bit (`chmod +x gradlew`) for Linux builds.
- `Screen.Daily` registered in `navigation/NavGraph.kt`.
- Placeholder `"Murder"` / `"Human"` entries removed from `data/model/Habit.kt`.
- Minimal baseline smoke tests added in `app/src/test/java/com/example/dailyzen/BaselineSmokeTest.kt`.
- Build, unit tests, and lint status recorded in `STATUS.md`.
