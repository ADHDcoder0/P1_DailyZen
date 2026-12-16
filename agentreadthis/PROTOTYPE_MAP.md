# DailyZen — PROTOTYPE_MAP.md

Source: Figma Make export (React 19 + Vite + Tailwind 4, ~6.2k lines, `code.zip`). It is the visual and behavioural reference. **Do not port the React code; reimplement in Compose.**

## 1. Prototype file → Compose feature

| Prototype file | Contents | Compose target |
|---|---|---|
| `index.css` | all tokens, glass, nav, dial, heatmap, segments | `ui/theme/*`, `ui/components/*` |
| `ui.tsx` | `FloatingBottomBar`, `Tabs`, `Sheet`, `MoodSelector`, `DateSelector`, `ReflectionCard`, `CircularFocusTimer`, `Progress`, `Logo` | `ui/components/` |
| `App.tsx` | page state machine: Home, Focus, Session complete, Journal, Write, Morning/Evening reflection, Analytics, Welcome, Guide, Settings | Navigation Compose graph + ViewModels |
| `Core.tsx` | Welcome/onboarding, Planner (habits + to-do), FocusTools (tags), streaks | `feature/onboarding`, `habits`, `todo`, `focus` |
| `Journal.tsx` | `JournalCard`, journal list/entries | `feature/journal` |
| `Analytics.tsx` | tabs Overview / Patterns / Correlations / Wellbeing, range Day/Week/Month/Year, heatmap modes Focus/Mood/Habits | `feature/analytics` |
| `Access.tsx` | app blocklist (R1) and advanced focus (R4) | `feature/appblocking` |
| `Learning.tsx` | decks, importer (CSV/XLSX), review | Release 2 |
| `Social.tsx` | auth, groups, chat | Release 3 |
| `kit.tsx` | `Frame` (title, back, release badge), `LinkRow`, `Chips`, `Calendar`, `Choice` | shared components |
| `data.ts` | `Entry` model, sample data generator, prompts, stats | domain models + Room (replace sample generator with real queries) |
| `Guide.tsx`, `guide.ts` | in-prototype reference board | not shipped |

## 2. Data model implied by the prototype

The prototype stores everything as one event stream: `Entry { at, kind, title, note?, mood?, minutes?, image?, sample? }` with kinds Focus, Mood, Habit, Breathing, Journal, Task, Morning preparation, Evening reflection.

**Recommendation:** keep this as a *timeline view*, but store separate tables (Habit, HabitCompletion, FocusSession, MoodRecord, JournalEntry, ReflectionEntry, Todo) and build the timeline with a UNION query / use case. `sample: true` entries are demo data and must never reach the production database; gate them behind a debug flag.

Defaults to copy: focus tags (Studying, Development, Reading, Writing, Personal work); durations Focus 25/40/55 (+custom), Short break 3/5/10, Long break 15/20/30; default lengths 25/5/15; mood scale 1–5; morning and evening prompt lists (see `data.ts`).

## 3. Differences from earlier docs (now resolved in DESIGN.md)

- Font is DM Sans, not Inter.
- Nav order is Home · Analytics · Focus · Journal · Settings, with Focus raised in the center.
- Prototype adds a Welcome/Guide flow and release badges on `Frame`; release badges are a design-review aid, not an in-app feature.

## 4. Port rules for the agent

1. Match visuals from the prototype (screenshots + CSS values in DESIGN.md §13), not its code structure.
2. Replace browser APIs: `backdrop-filter` → `Modifier.blur`/RenderEffect with an opaque fallback below API 31; `<dialog>` → `ModalBottomSheet`; CSS keyframes → Compose animations.
3. Replace `useState` page switching with Navigation Compose + ViewModels.
4. Release 1 only. Do not build `Learning`, `Social` or the advanced half of `Access` yet.
5. Never ship the generated sample history; show real empty states.
