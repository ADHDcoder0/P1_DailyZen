# DailyZen UI Redesign — STATUS.md

Branch: `agent/ui`
Scope: Release 1 full UI reimplementation (Tasks 1–12)

## Done
- **Task 1 — Assets, Fonts, & `index.css` Audit**: Copied `coast.webp`, `morning.webp`, `evening.webp` to `res/drawable-nodpi/`; aligned `DateSelector`, `ReflectionCard`, `FloatingBottomBar`, `SegmentedTabBar` with `index.css`.
- **Task 2 — Navigation Shell (`navigation/Screen.kt`, `NavGraph.kt`, `MainActivity.kt`)**: Added `DailyZenRoute` for all Release 1 routes, `SetupNavGraph` with `350ms` fade + `it/24` vertical shift transitions (0ms on reduced motion), and `DailyZenAppShell` with `FloatingBottomBar`. Verified with `./gradlew assembleDebug`.

## In Progress
- **Task 3 — Home Screen (`feature/home/ui/`)**: Coastal hero (`coast.webp` + fades), greeting, `DateSelector`, `ReflectionCard` pair + Mood check-in, Daily journal prompt card, Focus session wave card, Daily habits progress + ticks, To-do preview, Streak card, Explore shortcuts.

## Next
- Task 4: Focus + Session complete
- Task 5: Journal list, Write editor, Morning/Evening reflection
- Task 6: Daily timeline + Mood trends
- Task 7: Analytics (tabs, heatmap, selected-day sheet, empty states)
- Task 8: Habits & To-do planner
- Task 9: App blocklist (Release 1, best-effort blocking copy)
- Task 10: Settings
- Task 11: Onboarding / Welcome
- Task 12: Final pass & gallery update

## Prototype vs Docs Differences
- `DateSelector`: Prototype `.week button[aria-pressed="true"]` uses solid coral (`#FF786F`) fill with `#271A23` text.
- `FloatingBottomBar` center button: Prototype `.glassbar .pop` has a `5px` `#132035` outer ring.
