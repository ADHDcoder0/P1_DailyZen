# DailyZen — IMPLEMENTATION_PLAN.md

Read `DESIGN.md` and `PROTOTYPE_MAP.md` first (the Figma Make React prototype is the visual reference). This plan is for the existing Kotlin + Jetpack Compose project.

## 0. Baseline (treat as current state)

| Area | Status |
|---|---|
| Project setup, Compose UI | Done |
| Navigation | Partially wired (missing Daily route) |
| Dashboard | UI only |
| Habits | Static data |
| Analytics | Placeholder |
| Journal | No persistence |
| Pomodoro | Basic functional |
| Settings | UI only |
| Persistence, ViewModels/MVVM, backend | Not implemented |

Always distinguish existing vs proposed functionality. Never mark incomplete work as done.

## 1. Agent working rules

1. Inspect existing code before changing it. Preserve working behaviour.
2. One task at a time; build and test after each milestone.
3. MVVM + repositories; business logic outside composables; `StateFlow` + coroutines.
4. Room is source of truth for records; DataStore for preferences.
5. No hardcoded colors or production data in composables.
6. Every screen has loading, empty and error states.
7. Document Android permission/platform limitations.
8. Do not silently remove existing features.

**Definition of done:** matches requirement, existing features intact, state correct, persistence works, edge cases handled, tests pass, project builds, limitations documented.

## 2. Scope

- **Release 1 (build now):** onboarding, dashboard + habits, to-do, Pomodoro + session tags, app blocklist (best-effort), journal + daily rating/mood + reflections, streaks, basic analytics.
- Release 2 (learning), 3 (social, needs backend), 4 (managed-device focus, research first): **do not implement** until requested. Keep architecture extensible.

## 3. Tech stack

Kotlin, Compose + Material 3, Navigation Compose, StateFlow/Coroutines, Hilt (or Koin, pick one and stay consistent), Room, DataStore, WorkManager, Coil, Kotlinx Serialization. Backend deferred (local-first).

## 4. Package structure

```
com.dailyzen
  core/       common, designsystem, navigation, database, permissions
  data/       local (Room, DataStore), repository, mapper
  domain/     model, repository, usecase
  feature/    onboarding, home, habits, todo, focus, appblocking,
              journal, analytics, settings
  service/    focussession, notification
  MainActivity.kt
```

## 5. Phases and tasks

### Phase 0 — Audit and stabilization (DZ-001, DZ-002)
- Inspect the whole project; list routes, composables, unused/experimental files.
- Fix missing Daily route and crash risks; remove placeholder entries.
- Verify build; add a baseline smoke test.
- Output `docs/BASELINE.md`.
- **Exit:** builds, no crashes on existing flows, baseline documented.

### Phase 1 — Design system (DZ-003, DZ-004)
- Implement `theme/` per DESIGN.md (use DM Sans and the §13 prototype values) (colors, type, shapes, spacing, motion) and map to `MaterialTheme`.
- Build core components: `DailyZenBackground`, `GlassSurface`, `FloatingBottomBar`, `SegmentedTabBar`, `FocusTimerRing`, `GradientProgressBar`, `MoodSelector`, cards.
- Add a `@Preview` gallery screen for components.
- **Exit:** components render on API 26+ with blur fallback; no hardcoded colors in new code.

### Phase 2 — Architecture and persistence (DZ-007, DZ-008)
- DI setup, ViewModels with `UiState`, repositories.
- Room entities/DAOs: `Habit`, `HabitCompletion`, `FocusSession`, `FocusTag`, `JournalEntry`, `JournalImage`, `Todo`, `MoodRecord` (timestamped, morning/evening), `ReflectionEntry`, `AppPolicy`.
- DataStore: onboarding answers, settings, reflection prompt config.
- Migration strategy and export of schemas.
- **Exit:** data survives app restart; DAO tests pass.

### Phase 3 — Screen redesign on real data (DZ-005, DZ-009–DZ-013)
Order: navigation shell (floating bar) → Home → Habits CRUD → To-do → Pomodoro (session is an independent stored record, with tag) → Session completion + mood → Journal list/editor/image attach → Morning/Evening reflection → Daily timeline → Settings.
- Streak engine (habit, focus, journal) computed from records (DZ-016).
- **Exit:** every productivity feature reads/writes real data.

### Phase 4 — Onboarding (DZ-006)
Splash, distractions question, screen-time slider with keyframe emotion animation, permission rationale screens (request contextually, never all at launch). Store answers locally; editable later in Settings.

### Phase 5 — Analytics (DZ-017)
- Tabs: Overview / Patterns / Correlations / Wellbeing.
- Metric cards from real queries; heatmap on `Canvas` (Focus/Mood/Habits modes, selectable day sheet).
- Mood trend chart; patterns/correlations only above a minimum-data threshold; association wording only.
- **Exit:** every number matches stored records (add tests).

### Phase 6 — Focus engine and app blocking (DZ-014, DZ-015)
- Installed-app discovery (`PackageManager`, handle package visibility), blocklist per tag.
- Usage access (`UsageStatsManager`) + overlay (`SYSTEM_ALERT_WINDOW`) with rationale screens.
- Foreground service for session continuity; blocked-app interstitial.
- Handle permission revocation, battery optimization, OEM background limits.
- **Copy rule:** call it best-effort blocking. Uninstall protection, home-button blocking and YouTube channel enforcement are NOT possible on ordinary consumer apps; do not build or promise them.

### Phase 7 — Hardening (DZ-025)
Unit tests (streaks, analytics, repositories), Compose UI tests, migration tests, service tests, accessibility (contrast, touch targets, TalkBack, reduced motion), performance profiling (blur, Canvas, recomposition), release build.

## 6. Task table

| ID | Task | Priority |
|---|---|---|
| DZ-001 | Project audit | P0 |
| DZ-002 | Navigation + crash fixes | P0 |
| DZ-003 | Design tokens | P0 |
| DZ-004 | Reusable components | P0 |
| DZ-005 | Screen redesign | P0 |
| DZ-006 | Onboarding | P1 |
| DZ-007 | MVVM + DI | P0 |
| DZ-008 | Room + DataStore | P0 |
| DZ-009 | Habit CRUD | P0 |
| DZ-010 | Journal persistence | P0 |
| DZ-011 | To-do tracker | P1 |
| DZ-012 | Pomodoro refactor | P0 |
| DZ-013 | Session tagging | P0 |
| DZ-014 | App discovery + permissions | P1 |
| DZ-015 | Blocking prototype | P1 |
| DZ-016 | Streak engine | P1 |
| DZ-017 | Analytics engine | P1 |
| DZ-025 | Production testing | P0 |

## 7. How to prompt your agent

Give it one task at a time, e.g.:

> Read DESIGN.md and IMPLEMENTATION_PLAN.md. Execute Phase 0 only (DZ-001, DZ-002). Inspect the project, report findings in docs/BASELINE.md, fix the Daily route and crash risks, verify the build, then stop and summarize. Do not start Phase 1.

After each phase: review the diff, run the app, then issue the next phase.

## 8. Open decisions

Hilt vs Koin; backend (Supabase vs Firebase, only needed for Release 3); in-app study browser vs external (Release 2). Defaults: Hilt, local-first, consumer-device blocking only.
