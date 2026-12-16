# DailyZen UI Redesign — STATUS.md

Branch: `agent/ui`
Scope: Release 1 UI foundation & components (Tasks 1–7)

## Done
- **Task 1 — Theme (`ui/theme/`)**: Implemented `Color.kt`, `Type.kt`, `Shape.kt`, `Spacing.kt`, `Motion.kt`, and `Theme.kt` mapped to `MaterialTheme` (`DailyZenTheme`, `DailyZenThemeTokens`).
- **Task 2 — Surfaces (`ui/components/Surfaces.kt`)**: Implemented `DailyZenBackground` (with optional `isEditorial` near-black mode and `showAmbientGlow`), `AmbientGlow` (respecting `reducedMotion`), `GlassSurface` (RenderEffect blur on API 31+ on background layer only, opaque fallback below API 31), and `GradientSurface`. Verified with `./gradlew assembleDebug`.

## In Progress
- **Task 3 — Navigation Bar**: `FloatingBottomBar` (Home, Analytics, Focus raised center, Journal, Settings).

## Next
- Task 4: `FocusTimerRing` and `SegmentedTabBar`
- Task 5: `MoodSelector`, `DateSelector`, `JournalEntryCard`, `ReflectionCard`
- Task 6: `InsightMetricCard` and `ActivityHeatmap`
- Task 7: Component preview gallery screen

## Notes / Discrepancies Observed
- Docs are located under `agentreadthis/` (`DESIGN.md`, `PROTOTYPE_MAP.md`, `IMPLEMENTATION_PLAN.md`, `code/`); `docs/BASELINE.md` is not present in the repo.
- DM Sans `.ttf` files are not yet in `app/src/main/res/font/` and Gradle files cannot be edited by Agent A, so `DmSansFontFamily` currently aliases `FontFamily.SansSerif`.
