# DailyZen UI Redesign — STATUS.md

Branch: `agent/ui`
Scope: Release 1 UI foundation & components (Tasks 1–7)

## Done
- **Task 1 — Theme (`ui/theme/`)**: Implemented `Color.kt` (`DailyZenColorPalette` + `LocalDailyZenColors`), `Type.kt` (`DailyZenTypography` with tabular numerals; `DmSansFontFamily` using `FontFamily.SansSerif` fallback), `Shape.kt` (`DailyZenShapes` & `DailyZenRadii`), `Spacing.kt` (`DailyZenSpacing`), `Motion.kt` (`DailyZenMotion` + `rememberSystemReducedMotion`), and `Theme.kt` (`DailyZenTheme`, `DailyZenThemeTokens`). Legacy color/typography tokens preserved for existing unedited files. Verified with `./gradlew assembleDebug`.

## In Progress
- **Task 2 — Surfaces**: `DailyZenBackground`, `AmbientGlow`, `GlassSurface` (blur on API 31+, opaque fallback below).

## Next
- Task 3: `FloatingBottomBar`
- Task 4: `FocusTimerRing` and `SegmentedTabBar`
- Task 5: `MoodSelector`, `DateSelector`, `JournalEntryCard`, `ReflectionCard`
- Task 6: `InsightMetricCard` and `ActivityHeatmap`
- Task 7: Component preview gallery screen

## Notes / Discrepancies Observed
- Docs are located under `agentreadthis/` (`DESIGN.md`, `PROTOTYPE_MAP.md`, `IMPLEMENTATION_PLAN.md`, `code/`); `docs/BASELINE.md` is not present in the repo.
- DM Sans `.ttf` files are not yet in `app/src/main/res/font/` and Gradle files cannot be edited by Agent A, so `DmSansFontFamily` currently aliases `FontFamily.SansSerif`.
