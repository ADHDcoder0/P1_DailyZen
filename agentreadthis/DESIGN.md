# DailyZen — DESIGN.md

Design spec for the Android (Kotlin + Jetpack Compose) redesign.
Tagline: **Find your rhythm.** Calm · Dark · Atmospheric · Editorial · Refined.

> Reference images (attach alongside this file):
> 1. Atmospheric focus app (midnight navy, lighthouse hero, coral accents, circular timer)
> 2. Clean component set (consistent cards, cyan progress ring, segmented controls)
> 3. Journal / reflection / mood (pure black, bold editorial type, timeline, yearly mood chart)
> 4. ReflectLoop analytics (Overview / Patterns / Correlations / Wellbeing, heatmap, 2-col metric cards)
> 5. Glassmorphism (emerald/teal glass, floating pill nav, central action button)

## 1. Principles

1. Calm over stimulation. One primary action per screen.
2. The timer / content is the focal point; controls support it.
3. Three personalities, one system: **Focus** (atmospheric), **Reflection** (editorial, minimal), **Insight** (structured, data-rich).
4. Glass is a *surface treatment* for nav, sheets, overlays, selected focus controls. Never on journal writing areas, dense lists, or heatmap cells.
5. No fake data. Analytics and insights come from stored records; show empty states when data is insufficient. Correlation ≠ causation.
6. Never use hardcoded colors in composables. Everything goes through `MaterialTheme` / DailyZen tokens.

## 2. Influence weighting

| Reference | Role | Weight |
|---|---|---|
| 1 Atmospheric | Emotional identity: Onboarding, Home, Focus, Completion | 30% |
| 2 Components | Spacing, radii, rings, segmented controls everywhere | 20% |
| 3 Journal | Journal, Reflection, Mood, Timeline | 20% |
| 4 ReflectLoop | Analytics architecture + heatmap | 20% |
| 5 Glass | Nav bar, sheets, overlays | 10% |

## 3. Color tokens

| Token | Hex | Use |
|---|---|---|
| background | `#091322` | App background |
| backgroundElevated | `#101D30` | Elevated areas |
| surface | `#17263A` | Cards |
| surfaceSecondary | `#1D2E43` | Nested surfaces, inputs |
| border | `#26364A` | 1dp hairlines |
| primary (coral) | `#FF786F` | Primary actions, timer ring |
| primaryHighlight | `#FF9685` | Gradient end, glow |
| textPrimary | `#F5F6FA` | |
| textSecondary | `#A5B0C0` | |
| textMuted | `#718096` | |
| success | `#77C9A5` | |
| warning | `#E9B76B` | |
| error | `#EF7777` | |
| accentAqua | `#55D6D0` | Progress/analytics secondary accent (sparingly) |
| accentEmerald | `#174F46` | Ambient glow, heatmap low end |
| journalBackground | `#000000`–`#0A0A0A` | Journal/reflection editorial surface |

Semantic aliases to define: `focus`, `journal`, `habit`, `learning`, `social`, `analytics`.
Heatmap ramp: `surfaceSecondary` → emerald → aqua (Focus), and a 5-step ramp for Mood.

## 4. Typography

**DM Sans** (weights 400–800; this is what the Figma prototype uses; bundle via Downloadable Fonts or res/font), tabular numerals for timers and metrics. Headings use letter-spacing about -0.03em to -0.045em.

| Role | Size / weight |
|---|---|
| Display (timer) | 56–64sp Bold, tabular |
| Screen title | 26–30sp SemiBold |
| Journal heading | 32–40sp Bold (editorial, tight line height) |
| Section heading | 16–18sp SemiBold |
| Card title | 14–16sp Medium |
| Body | 14–16sp Regular |
| Caption / metadata | 11–12sp Regular, textMuted |
| Metric value | 28–36sp Bold |
| Button label | 14–16sp SemiBold |

## 5. Spacing and shape

- Spacing scale (dp): 4, 8, 12, 16, 20, 24, 32, 40, 48. Screen horizontal padding 20–24.
- Card padding 12–16. Section gap 24.
- Radii: small controls 12, cards 16–20, large feature cards 24–28, pills/circles full.
- Borders: 1dp `#D3E3FF` at ~11% (prototype `--line`). Default card radius 20, padding 22 (panel), card fill gradient `#17263A` → `#111F33`. Sheets: 28dp top radius, 5dp backdrop blur over `#010814` at ~68%. Elevation via tonal difference, not heavy shadows.
- Icons: one outlined family (Material Symbols Outlined / Lucide), 24dp, consistent stroke.

## 6. Surfaces

- `DailyZenBackground`: midnight base + vertical gradient; optional `AmbientGlow` (radial gradient, low alpha).
- `GradientSurface`: subtle top-to-bottom surface gradient for highlight cards.
- `GlassSurface` (prototype values): fill `#19293E` at 80%, border 1dp `#DEEDFF` at ~19%, blur 28, inner top highlight white ~3.5%, shadow 0 12 40 black 25%. Translucent dark fill (~55–70% alpha), 1dp translucent white border (~12%), soft top highlight, optional blur (API 31+ `Modifier.blur`/RenderEffect; fall back to higher-alpha solid below API 31). Never apply blur to items inside scrolling lists.
- `EditorialSurface`: flat black/near-black, no glass, used in Journal.

## 7. Navigation

Floating pill bottom bar (glass), five destinations in this order, **as built in the Figma prototype**: **Home · Analytics · Focus · Journal · Settings**. Focus is the center item, raised about 28dp above the bar as a 54dp circle (coral). While a session is running its label reads "In focus".
- Bar: pill radius 60, max width 540, padding 8×16, fill `#1B2A40` at ~87%, bottom inset max(20, safe area). Active: `primaryHighlight` icon + radial coral glow (`#FF786F` ~12%); inactive `#AFBED1`; labels 12sp Medium.
- Optional central FAB (quick actions: add habit, new journal entry, add task, start focus). Must not obscure content: apply bottom content padding equal to bar height + safe inset.
- Secondary navigation via nested screens, segmented tabs and sheets. Do not add more bottom destinations.

## 8. Screens

### Home (Ref 1 + 3)
Greeting header (small moon icon, avatar), large name, short subtitle, compact weekly date selector, Morning preparation + Evening reflection cards, journal prompt, today's habits, to-do preview, streak, quick "Start focus" CTA. Atmospheric hero at the top with a gradient overlay. States: new user, empty, active, partial, complete, missed day.

### Focus / Pomodoro (Ref 1 + 2 + 5)
Segmented control (Focus / Short break / Long break), presets 25/40/55 + custom, tag chip, large circular timer (thin coral ring, dark recessed track, tabular numerals), large coral pause/resume, separate stop. Optional ambient sound, DND toggle. Timer dominates. Pause, resume, interrupted states.

### Session completion (Ref 1 + 3)
Glowing check (draw animation), duration, short message, optional 5-point mood, Finish / Start another.

### Journal (Ref 3)
Large bold heading, date hierarchy, spacious entry list with bold title + short excerpt + time + mood, search, empty state. Editor: big title, body, date/time, optional mood, image attachment, save/discard. No cards around the writing area.

### Reflection (Ref 3)
Morning preparation and Evening reflection flows with configurable prompts, 5-point mood (Terrible, Low, Okay, Good, Great), progress indicator.

### Daily timeline (Ref 3)
Chronological list: mood check-ins, reflections, focus sessions, journal entries, habit completions, with timestamps. Day / Week / Month switch.

### Mood trends (Ref 3 + 4)
Year selector, average mood, smooth trend line, monthly labels, previous-period comparison.

### Analytics (Ref 4)
Segmented tabs: **Overview · Patterns · Correlations · Wellbeing**.
- Overview: two-column metric cards (focus hours, avg mood, habit consistency, journal entries, study sessions, active days) + heatmap.
- Heatmap: modes Focus / Mood / Habits; year/month; selectable cells open a day summary sheet; legend; empty-day style.
- Patterns/Correlations: render only when sufficient data (define minimum, e.g. 14 days). Phrase as associations.
- Wellbeing: descriptive indicators, not clinical scores.

### Habits, To-do, App blocklist, Settings
Standard cards from the component set. Blocklist copy must say **best-effort blocking**; never promise system-level enforcement. Settings: focus, reminders, reflection prompts, appearance, motion, DND, permissions.

## 9. Motion

| Interaction | Duration |
|---|---|
| Press feedback | 100–150 ms |
| Tab/selection | 180–250 ms |
| Card expand | 250–350 ms |
| Screen transition | 300–400 ms (fade + slight vertical/horizontal shift) |
| Chart draw | 500–800 ms |
| Ambient background | 8–15 s, Home/Focus only |

Respect system "remove animations" / reduced motion. Use `animateFloatAsState`, `AnimatedContent`, `AnimatedVisibility`, `updateTransition`, `Animatable`, `Canvas`, `graphicsLayer`, `Brush`, Navigation Compose transitions.

## 10. Component inventory (Compose)

Foundation: `DailyZenTheme`, `DailyZenBackground`, `AmbientGlow`, `GradientSurface`, `GlassSurface`, `ScreenContainer`, `SectionHeader`
Navigation: `FloatingBottomBar`, `FloatingActionMenu`, `SegmentedTabBar`, `DateSelector`
Productivity: `FocusTimerRing`, `CircularProgress`, `GradientProgressBar`, `HabitCard`, `TaskCard`, `FocusSessionCard`, `SessionCompletionCard`, `StreakIndicator`
Journal: `JournalHeader`, `JournalEntryCard`, `JournalEditor`, `ReflectionCard`, `JournalPromptCard`, `MoodSelector`, `DailyTimelineItem`
Analytics: `InsightMetricCard`, `ActivityHeatmap`, `MoodTrendChart`, `FocusBarChart`, `CorrelationChart`, `PatternInsightCard`, `WellbeingProfileCard`
Each interactive component needs: default, pressed, selected, disabled, loading (where relevant).

## 11. Suggested package layout

```
ui/
  theme/        Color.kt Type.kt Shape.kt Spacing.kt Motion.kt Theme.kt
  components/   (inventory above)
  screens/      home/ focus/ journal/ analytics/ habits/ settings/ onboarding/
```

## 12. Hard rules

- No hardcoded colors/dp outside `theme/`.
- One card radius/padding system; no per-screen one-offs.
- No glass on journal editor, lists, heatmap cells.
- No placeholder analytics; empty states instead.
- No Study Groups / Flashcards / Social in Release 1 UI.
- Preserve existing working screens; restyle, don't rewrite.

## 13. Prototype-confirmed details (from the Figma Make React export)

- Motion tokens: press 125 ms, quick 180, standard 240, expanded 300, navigation 350, chart 600, ambient 12 s. Press = scale 0.97. Mood selection = lift 4dp with overshoot spring.
- Segmented control: container radius 16, padding 4, hairline border, segments radius 12, selected fill white ~8%, text white; unselected `textSecondary`.
- Focus ring: 300-unit dial, track `#FFFFFF` ~8% stroke 7, progress `primary` round cap with soft coral drop-shadow, recessed fill `#091322` ~80%, outer 12dp faint halo, time 56–76sp.
- Mood faces: filled circle with two dot eyes and a curved mouth that changes per level (5 levels: Terrible, Low, Okay, Good, Great). Selected = `primaryHighlight`.
- Heatmap: 18dp cells, 4dp radius, empty cell white ~6%, selected cell 2dp white outline, hover outline `primaryHighlight`.
- Hero: coastal/lighthouse image (`coast.webp`) behind the top ~400dp with bottom fade to `background` and a slow coral glow (ambient animation).
- Reduced motion: all animation durations collapse to ~0 when the system requests it.
