import { useState } from "react";
import {
  Timer,
  Smile,
  ListChecks,
  BookOpen,
  GraduationCap,
  CalendarDays,
  ChevronRight,
  ChevronLeft,
} from "lucide-react";
import { Tabs, Progress, dateKey, dateLabel, shift } from "./ui";
import { avg, stats, reflections, type Entry } from "./data";
const months = "Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec".split(" ");
const levels = ["#ffffff10", "#643849", "#9d474f", "#c85b5d", "#ff786f", "#ffac92"];
const num = (v: number) => Number(v.toFixed(1));
const weekdays = "Sun Mon Tue Wed Thu Fri Sat".split(" ");
function days(events: Entry[], year: number) {
  const byDate = new Map<string, Entry[]>();
  for (const e of events) {
    const k = dateKey(e.at);
    if (!byDate.has(k)) byDate.set(k, []);
    byDate.get(k)!.push(e);
  }
  const first = new Date(year, 0, 1);
  return Array.from({ length: new Date(year, 1, 29).getMonth() === 1 ? 366 : 365 }, (_, i) => {
    const date = shift(first, i),
      list = byDate.get(dateKey(date)) || [];
    return { date, ...stats(list), list };
  });
}
type Day = ReturnType<typeof days>[number];
function ActivityHeatmap({ days, timeline }: { days: Day[]; timeline: (date: Date) => void }) {
  const [mode, setMode] = useState<"Focus" | "Habits" | "Mood">("Focus"),
    [month, setMonth] = useState(-1),
    [day, select] = useState<Day>();
  const visible = days.filter((d) => month === -1 || d.date.getMonth() === month),
    offset = (visible[0].date.getDay() + 6) % 7,
    annual = month === -1;
  function cell(d: Day) {
    const val = d[mode],
      level = Math.min(
        5,
        Math.ceil(mode === "Focus" ? val / 15 : mode === "Habits" ? (val * 5) / 3 : val),
      );
    return (
      <button
        key={+d.date}
        onClick={() => select(d)}
        title={`${dateLabel(d.date)} · ${mode}: ${num(val)}`}
        aria-label={`${dateLabel(d.date)} · ${mode}: ${num(val)}`}
        aria-pressed={day === d}
        style={{ background: levels[level], color: level > 3 ? "#091322" : "white" }}
        className={annual ? "cell" : "cell !w-full !h-10 text-sm"}
      >
        {!annual && d.date.getDate()}
      </button>
    );
  }
  return (
    <section className="panel stack">
      <div className="between">
        <h3>Activity heatmap</h3>
        <select
          className="!p-2 text-sm"
          value={month}
          aria-label="Month"
          onChange={(e) => {
            setMonth(+e.target.value);
            select(undefined);
          }}
        >
          <option value={-1}>All months</option>
          {months.map((m, i) => (
            <option key={m} value={i}>
              {m}
            </option>
          ))}
        </select>
      </div>
      <Tabs items={["Focus", "Mood", "Habits"]} value={mode} set={setMode} />
      {annual ? (
        <div className="heat">
          <div
            className="grid gap-1 text-xs text-[#bdc7d8]"
            style={{
              gridTemplateColumns: `32px repeat(${Math.ceil((days.length + offset) / 7)},18px)`,
            }}
          >
            {months.map((m, i) => (
              <span
                key={m}
                style={{
                  gridRow: 1,
                  gridColumn:
                    2 + Math.floor((days.findIndex((d) => d.date.getMonth() === i) + offset) / 7),
                }}
              >
                {m}
              </span>
            ))}
            {[0, 1, 2, 3, 4, 5, 6].map((i) => (
              <div key={i} className="flex gap-1 items-center col-span-full">
                <span className="w-8">{weekdays[(i + 1) % 7]}</span>
                {i < offset && <span className="w-[18px]" />}
                {days.filter((_, j) => (j + offset) % 7 === i).map(cell)}
              </div>
            ))}
          </div>
        </div>
      ) : (
        <div className="grid grid-cols-7 gap-1 text-center text-xs">
          {"MTWTFSS".split("").map((d, i) => (
            <span key={i}>{d}</span>
          ))}
          {Array.from({ length: offset }, (_, i) => (
            <span key={i} />
          ))}
          {visible.map(cell)}
        </div>
      )}
      <div className="row text-xs text-[#bcc5d4] !gap-2">
        {mode === "Mood" ? "Low" : "Less"}
        {levels.map((c) => (
          <span key={c} className="cell" style={{ background: c }} />
        ))}
        {mode === "Mood" ? "Great" : "More"}
      </div>
      {day ? (
        <div key={+day.date} className="enter stack !gap-2">
          <hr />
          <h3>{dateLabel(day.date)}</h3>
          {day.list.length ? (
            <>
              <p>
                {num(day.Focus)} min focus · Mood {day.Mood ? num(day.Mood) + "/5" : "—"} ·{" "}
                {day.Habits} habits · {day.Journal} entries
              </p>
              <button className="row accent" onClick={() => timeline(day.date)}>
                Open timeline <ChevronRight size={16} />
              </button>
            </>
          ) : (
            <p>No activity recorded.</p>
          )}
        </div>
      ) : (
        <small>Select a day to see its summary.</small>
      )}
    </section>
  );
}
function Trend({
  days,
  previous,
  focus = false,
}: {
  days: Day[];
  previous: Day[];
  focus?: boolean;
}) {
  const series = (list: Day[]) =>
    months.map((_, i) => {
      const a = list.filter((d) => d.date.getMonth() === i);
      return focus
        ? a.reduce((s, d) => s + d.Focus, 0) / 60
        : avg(a.map((d) => d.Mood).filter(Boolean));
    });
  const now = series(days),
    past = series(previous),
    max = focus ? Math.max(1, ...now) : 5;
  return (
    <section className="panel stack chart">
      <h3>{focus ? "Monthly focus · hours" : "Monthly mood · out of 5"}</h3>
      <svg
        viewBox="0 0 360 120"
        role="img"
        aria-label={now.map((v, i) => months[i] + ": " + (v ? num(v) : "—")).join(", ")}
      >
        {[10, 60, 110].map((y) => (
          <path key={y} d={`M0 ${y}h360`} stroke="#ffffff15" />
        ))}
        {focus
          ? now.map((v, i) => (
              <rect
                key={i}
                x={7 + i * 30}
                y={110 - (v / max) * 100}
                width="16"
                height={(v / max) * 100}
                rx="4"
                fill="var(--hot)"
              >
                <title>{`${months[i]} · ${num(v)}h`}</title>
              </rect>
            ))
          : [past, now].map((a, j) => (
              <g key={j} stroke={j ? "#ff9685" : "#829cbf"}>
                {a.map((v, i) =>
                  v ? (
                    <g key={i}>
                      <title>{`${months[i]} · ${num(v)}`}</title>
                      {!!a[i - 1] && (
                        <line
                          x1={i * 30 - 15}
                          x2={i * 30 + 15}
                          y1={110 - a[i - 1] * 20}
                          y2={110 - v * 20}
                          strokeWidth="2"
                        />
                      )}
                      <circle
                        cx={i * 30 + 15}
                        cy={110 - v * 20}
                        r="3"
                        fill={j ? "#ff9685" : "#829cbf"}
                      />
                    </g>
                  ) : null,
                )}
              </g>
            ))}
      </svg>
      <div className="flex justify-around text-xs text-[#c1cddd]">
        {months.map((m) => (
          <span key={m}>{m[0]}</span>
        ))}
      </div>
      {!focus && (
        <small>
          <span className="accent">● {days[0].date.getFullYear()}</span>　● Previous year
        </small>
      )}
      {!now.some(Boolean) && <p>No records this year.</p>}
    </section>
  );
}
function CorrelationChart({ title, pairs }: { title: string; pairs: number[][] }) {
  const enough =
    pairs.length >= 14 &&
    new Set(pairs.map((p) => p[0])).size >= 2 &&
    new Set(pairs.map((p) => p[1])).size >= 2;
  const max = Math.max(1, ...pairs.map((p) => p[0]));
  return (
    <section className="panel stack">
      <h3>{title}</h3>
      {enough ? (
        <>
          <svg viewBox="0 0 300 100" className="chart">
            <path d="M5 0V95H300" fill="none" stroke="#ffffff30" />
            {pairs.map(([x, y], i) => (
              <circle
                key={i}
                cx={10 + (x / max) * 280}
                cy={90 - y * 16}
                r="4"
                fill="#ff9685"
                opacity=".55"
              >
                <title>{`${num(x)} · ${num(y)}`}</title>
              </circle>
            ))}
          </svg>
          <small>
            {pairs.length} paired observations · horizontal 0–{max}, vertical 0–5
          </small>
        </>
      ) : (
        <p>Not enough data. At least 14 paired observations with variation are needed.</p>
      )}
    </section>
  );
}
export default function Analytics({
  data,
  routines,
  sample,
  timeline,
}: {
  routines: { days: string[] }[];
  data: Entry[];
  sample: boolean;
  timeline: (d: Date) => void;
}) {
  const now = new Date(),
    [period, range] = useState("Year"),
    [year, setYear] = useState(now.getFullYear()),
    [tab, set] = useState("Overview");
  const all = days(data, year),
    past = days(data, year - 1),
    yearDays = all.filter((d) => dateKey(d.date) <= dateKey(now)),
    elapsed =
      tab !== "Overview" || period === "Year"
        ? yearDays
        : yearDays.slice(period === "Month" ? -30 : period === "Week" ? -7 : -1),
    active = elapsed.filter((d) => d.list.length),
    events = active.flatMap((d) => d.list),
    s = stats(events),
    sessions = events.filter((e) => e.kind === "Focus"),
    pct = (n: number) => Math.round((n / Math.max(1, elapsed.length)) * 100),
    target = (d: Day) => routines.filter((r) => r.days.includes(weekdays[d.date.getDay()])).length,
    habit = Math.round(
      (100 * elapsed.reduce((n, d) => n + Math.min(d.Habits, target(d)), 0)) /
        Math.max(
          1,
          elapsed.reduce((n, d) => n + target(d), 0),
        ),
    ),
    moodDays = active.filter((d) => d.Mood),
    focused = active.filter((d) => d.Focus),
    weeks = Array.from({ length: Math.ceil(elapsed.length / 7) }, (_, i) =>
      elapsed.slice(i * 7, i * 7 + 7),
    ).filter((w) => w.filter((d) => d.Mood).length >= 4 && w.length === 7);
  const metrics = [
    ["Focus hours", num(s.Focus / 60) + "h", "Total time"],
    ["Average mood", s.Mood ? num(s.Mood) + "/5" : "—", "All check-ins"],
    ["Habit consistency", habit + "%", "Current schedule"],
    ["Journal entries", s.Journal, "Written entries"],
    ["Study sessions", sessions.length, "Focus sessions"],
    ["Active days", active.length, `Of ${elapsed.length} days`],
  ];
  const byDay = weekdays
    .map((name, i) => [name, focused.filter((d) => d.date.getDay() === i).length] as const)
    .sort((a, b) => b[1] - a[1]);
  const morning = sessions.filter((e) => e.at.getHours() < 12).length;
  return (
    <div className="stack">
      <div className="between">
        <h1>Analytics</h1>
        <div className="row">
          <button className="circle" aria-label="Previous year" onClick={() => setYear(year - 1)}>
            <ChevronLeft />
          </button>
          {year}
          <button
            className="circle"
            aria-label="Next year"
            disabled={year >= now.getFullYear()}
            onClick={() => setYear(year + 1)}
          >
            <ChevronRight />
          </button>
        </div>
      </div>
      <p>
        {sample ? "Includes illustrative sample activity" : "This prototype session only"} · {year}
      </p>
      <Tabs items={["Overview", "Patterns", "Correlations", "Wellbeing"]} set={set} value={tab} />
      <div className="stack enter" key={year + tab}>
        {tab === "Overview" ? (
          <>
            <Tabs items={["Day", "Week", "Month", "Year"]} value={period} set={range} />
            {period !== "Year" && (
              <small>
                {elapsed[0]?.date.toLocaleDateString()} –{" "}
                {elapsed.at(-1)?.date.toLocaleDateString()} · {elapsed.length} days
              </small>
            )}
            {!events.length && <p>No activity for this period.</p>}
            <div className="pair" key={period}>
              {metrics.map(([label, value, detail], i) => {
                const Icon = [Timer, Smile, ListChecks, BookOpen, GraduationCap, CalendarDays][i];
                return (
                  <div key={label} className="panel">
                    <span className="row !gap-2 text-sm">
                      <Icon size={18} className="accent" />
                      {label}
                    </span>
                    <h2 className="tile">{value}</h2>
                    <p>{detail}</p>
                  </div>
                );
              })}
            </div>
            <h3>Year in review</h3>
            <ActivityHeatmap days={all} timeline={timeline} />
            <Trend days={all} previous={past} />
          </>
        ) : tab === "Patterns" ? (
          <>
            <Trend days={all} previous={past} focus />
            {active.length < 14 ? (
              <p>Record 14 active days to explore routines.</p>
            ) : (
              <>
                {[
                  [
                    "Focus routine",
                    focused.length >= 14
                      ? `${byDay[0][0]} · ${byDay[0][1]} focus days, the most of any weekday.`
                      : "Record 14 focus days to compare weekdays.",
                  ],
                  [
                    "Focus time",
                    sessions.length >= 14
                      ? `${morning} of ${sessions.length} sessions began before noon.`
                      : "Record 14 sessions to compare times.",
                  ],
                  [
                    "Habit consistency",
                    `${active.filter((d) => target(d) > 0 && d.Habits >= target(d)).length} of ${active.length} active days included all scheduled habits.`,
                  ],
                  [
                    "Journal activity",
                    `${active.filter((d) => d.Journal).length} writing days across ${new Set(active.filter((d) => d.Journal).map((d) => d.date.getMonth())).size} months.`,
                  ],
                ].map(([title, note]) => (
                  <div key={title} className="panel">
                    <h3>{title}</h3>
                    <p>{note}</p>
                  </div>
                ))}
              </>
            )}
          </>
        ) : tab === "Correlations" ? (
          <>
            <p>Each dot pairs two observations. An association does not establish cause.</p>
            <CorrelationChart
              title="Focus minutes × daily mood"
              pairs={moodDays.filter((d) => d.Focus).map((d) => [d.Focus, d.Mood])}
            />
            <section className="panel">
              <h3>Sleep × focus quality</h3>
              <p>No paired sleep and focus quality records available.</p>
            </section>
            <CorrelationChart
              title="Habits completed × daily mood"
              pairs={moodDays.map((d) => [d.Habits, d.Mood])}
            />
            <CorrelationChart
              title="Weekly entries × mood range"
              pairs={weeks.map((w) => {
                const a = w.map((d) => d.Mood).filter(Boolean);
                return [w.reduce((s, d) => s + d.Journal, 0), Math.max(...a) - Math.min(...a)];
              })}
            />
            <small>
              Smaller weekly mood ranges indicate less variation. Weeks need at least four mood
              records on separate days.
            </small>
          </>
        ) : (
          <>
            <Trend days={all} previous={past} />
            <section className="panel stack">
              <h3>Wellbeing profile</h3>
              <p>Share of elapsed days this year, not a health assessment.</p>
              {[
                ["Focus or habits", pct(active.filter((d) => d.Focus || d.Habits).length)],
                ["Habit completion", habit],
                [
                  "Reflection days",
                  pct(
                    active.filter((d) => d.list.some((e) => reflections.includes(e.kind))).length,
                  ),
                ],
                ["Focus days", pct(focused.length)],
                ["Mood check-in days", pct(moodDays.length)],
              ].map(([k, v]) => (
                <div key={k}>
                  <div className="between mb-2">
                    {k}
                    <small>{v}%</small>
                  </div>
                  <Progress value={v} />
                </div>
              ))}
            </section>
          </>
        )}
      </div>
    </div>
  );
}
