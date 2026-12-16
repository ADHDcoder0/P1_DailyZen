import { useState } from "react";
import {
  Check,
  Plus,
  ArrowRight,
  Flame,
  ChevronRight,
  Timer,
  NotebookPen,
  Leaf,
  ListChecks,
  GraduationCap,
  Users,
  ShieldCheck,
} from "lucide-react";
import { Frame, Chips, Choice, Calendar, LinkRow } from "./kit";
import { dateKey, dateLabel, shift, Progress, clock, Sheet, Tabs } from "./ui";
import { habits, forDay, type Entry } from "./data";
export const weekdays = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];
export const initialHabits = habits.map((title) => ({
  title,
  days: weekdays,
  priority: "",
  due: "",
}));
export const initialTasks = ["Finish project documentation", "Review today’s lecture"].map(
  (title, i) => ({
    title,
    days: [],
    priority: i ? "Normal" : "High",
    due: dateKey(new Date()),
    sample: true,
    done: false,
  }),
);
export function streaks(data: Entry[], days = weekdays) {
  const keys = new Set(data.map((e) => dateKey(e.at))),
    today = new Date();
  let run = 0,
    best = 0;
  const start = data.length ? Math.min(...data.map((e) => +e.at)) : +today;
  for (let d = shift(new Date(start), 0); dateKey(d) <= dateKey(today); d = shift(d, 1)) {
    if (!days.includes(weekdays[d.getDay()])) continue;
    if (keys.has(dateKey(d))) run++;
    else if (dateKey(d) !== dateKey(today)) run = 0;
    best = Math.max(run, best);
  }
  return [run, best];
}
export function Explore({ go }) {
  return (
    <div className="panel">
      <h3>Explore releases</h3>
      {["Learning", "Social", "Advanced Focus"].map((title, i) => (
        <LinkRow
          key={title}
          icon={[GraduationCap, Users, ShieldCheck][i]}
          title={title}
          detail={
            [
              "R2 · Decks, reviews and study modes",
              "R3 · Profile and study groups",
              "R4 · Managed device research",
            ][i]
          }
          onClick={() => go(title)}
        />
      ))}
    </div>
  );
}
export function TaskRow({ item, toggle, open }) {
  return (
    <div className="between">
      <button className="row text-left py-2 flex-1" aria-pressed={item.done} onClick={toggle}>
        <span className={"tick shrink-0 " + (item.done ? "done" : "")}>
          {item.done && <Check size={16} />}
        </span>
        <span className={item.done ? "line-through opacity-70" : ""}>{item.title}</span>
      </button>
      <button className="row text-sm py-2" aria-label={"Details for " + item.title} onClick={open}>
        <span className={item.priority === "High" ? "accent" : "text-slate-400"}>
          {item.priority}
        </span>
        <ChevronRight size={16} />
      </button>
    </div>
  );
}
export function Planner({
  page,
  go,
  routines,
  tasks,
  setRoutines,
  setTasks,
  events,
  setEvents,
  data,
  sample,
  initial,
  day,
  toggleTask,
}) {
  const isHabit = page === "Habits",
    all = isHabit ? routines : tasks,
    items = all.filter((i) => !i.sample || sample),
    empty = { title: "", days: weekdays, due: dateKey(day), priority: "Normal", done: false };
  const [original, pick] = useState(initial),
    [draft, change] = useState(initial || empty),
    [mode, set] = useState(initial ? "detail" : "list"),
    [date, select] = useState(day),
    [metric, measure] = useState("All activity");
  const subset =
    page === "Streaks"
      ? data.filter(
          (e) =>
            metric === "All activity" ||
            (metric === "Focus"
              ? e.kind === "Focus"
              : e.kind === "Habit" || e.kind === "Breathing"),
        )
      : data.filter((e) => e.title === original?.title && ["Habit", "Breathing"].includes(e.kind));
  const [run, best] = streaks(subset, original?.days),
    keys = new Set<string>(subset.map((e) => dateKey(e.at))),
    count = [...keys].filter((k) => k.slice(0, 7) === dateKey(date).slice(0, 7)).length;
  function back() {
    if (mode === "list") go("Home");
    else set("list");
  }
  function save(remove = false) {
    const next = remove
      ? all.filter((v) => v !== original)
      : original
        ? all.map((v) => (v === original ? draft : v))
        : [...all, draft];
    if (isHabit) {
      setRoutines(next);
      if (original && !remove)
        setEvents(
          events.map((e) =>
            ["Habit", "Breathing"].includes(e.kind) && e.title === original.title
              ? { ...e, title: draft.title }
              : e,
          ),
        );
    } else setTasks(next);
    set("list");
  }
  function detail(item) {
    pick(item);
    change(item);
    set("detail");
  }
  function task(item) {
    return (
      <TaskRow
        key={all.indexOf(item)}
        item={item}
        toggle={() => toggleTask(item)}
        open={() => detail(item)}
      />
    );
  }
  const history = (
    <>
      <div className="pair">
        {["Current streak", "Longest streak"].map((t, i) => (
          <div className="panel" key={t}>
            <small>{t}</small>
            <h2 className="tile">{i ? best : run} days</h2>
          </div>
        ))}
      </div>
      {run >= 7 && <p className="tone">A week of consistency. Take a moment to notice it.</p>}
      <Calendar date={date} set={select} mark={(d) => keys.has(dateKey(d))} />
      <p>{count} active days this month</p>
      <h3>{dateLabel(date)}</h3>
      {forDay(subset, date).map((e, i) => (
        <div key={i} className="between">
          <span>{e.title}</span>
          <small>{clock(e.at)}</small>
        </div>
      ))}
      {!keys.has(dateKey(date)) && <p>No activity recorded.</p>}
    </>
  );
  const noun = isHabit ? "habit" : "task";
  return (
    <Frame
      title={
        mode === "list"
          ? page
          : mode === "detail"
            ? original.title
            : (original ? "Edit " : "New ") + noun
      }
      back={back}
    >
      {page === "Streaks" ? (
        <>
          <Tabs items={["All activity", "Focus", "Habits"]} value={metric} set={measure} />
          {history}
        </>
      ) : mode === "list" ? (
        <>
          <button
            className="primary"
            onClick={() => {
              pick(null);
              change(empty);
              set("edit");
            }}
          >
            <Plus />
            New {noun}
          </button>
          {!items.length && <p>No {page.toLowerCase()} yet.</p>}
          {isHabit ? (
            items.map((item) => (
              <button className="panel between" key={item.title} onClick={() => detail(item)}>
                <div>
                  <h3>{item.title}</h3>
                  <p>{item.days.length === 7 ? "Daily" : item.days.join(" · ")}</p>
                </div>
                <small>
                  {
                    streaks(
                      data.filter((e) => e.title === item.title),
                      item.days,
                    )[0]
                  }{" "}
                  days
                </small>
                <ChevronRight />
              </button>
            ))
          ) : (
            <>
              {items.filter((i) => !i.done).map(task)}
              <h3>Completed</h3>
              {items.filter((i) => i.done).map(task)}
            </>
          )}
        </>
      ) : mode === "detail" ? (
        <>
          <div className="between">
            <p>
              {isHabit
                ? original.days.join(" · ")
                : original.priority + " priority · Due " + original.due}
            </p>
            <button className="secondary" onClick={() => set("edit")}>
              Edit
            </button>
          </div>
          {isHabit ? (
            history
          ) : (
            <button
              className="primary"
              onClick={() => {
                toggleTask(original);
                back();
              }}
            >
              {original.done ? "Reopen task" : "Complete task"}
            </button>
          )}
          <button className="negative" onClick={() => set("delete")}>
            Delete {noun}
          </button>
        </>
      ) : mode === "delete" ? (
        <>
          <p>Remove {original.title} from your list? Past activity stays in your timeline.</p>
          <button className="primary" onClick={() => save(true)}>
            Confirm deletion
          </button>
          <button onClick={() => set("detail")}>Cancel</button>
        </>
      ) : (
        <>
          <label>
            Name
            <input
              value={draft.title}
              onChange={(e) => change({ ...draft, title: e.target.value })}
            />
          </label>
          {isHabit ? (
            <>
              <h3>Schedule</h3>
              <button className="secondary" onClick={() => change({ ...draft, days: weekdays })}>
                Every day
              </button>
              <Chips
                items={weekdays}
                multi
                value={draft.days}
                set={(days) => change({ ...draft, days })}
              />
            </>
          ) : (
            <>
              <label>
                Due date
                <input
                  type="date"
                  value={draft.due}
                  onChange={(e) => change({ ...draft, due: e.target.value })}
                />
              </label>
              <h3>Priority</h3>
              <Tabs
                items={["Low", "Normal", "High"]}
                value={draft.priority}
                set={(priority) => change({ ...draft, priority })}
              />
            </>
          )}
          <button
            className="primary"
            disabled={
              !draft.title.trim() ||
              all.some((v) => v !== original && v.title === draft.title) ||
              (isHabit ? !draft.days.length : !draft.due)
            }
            onClick={() => save()}
          >
            Save {noun}
          </button>
        </>
      )}
    </Frame>
  );
}
export function Welcome({
  go,
  name,
  setName,
  routines,
  setRoutines,
  goal,
  setGoal,
  choose,
  prefs,
  setPrefs,
}) {
  const [step, next] = useState(0),
    [min, set] = useState("25"),
    [choices, select] = useState(routines.map((i) => i.title));
  const titles = [
    "Find your rhythm.",
    "A little time for yourself",
    "One day at a time",
    "What should we call you?",
    "Your daily focus goal",
    "Build a routine",
    "Your first timer",
    "A gentle reminder",
    "Limit interruptions",
    "You’re ready.",
  ];
  return (
    <section className="stack narrow pt-24">
      <Progress value={(step + 1) * 10} />
      <h1>{titles[step]}</h1>
      <div className="panel stack" key={step}>
        {
          [
            <p>Focus with intention. Reflect with honesty. Understand your growth.</p>,
            <p>DailyZen brings focused work and quiet reflection together. No account needed.</p>,
            <>
              <div className="row">
                <Timer />
                Focus on one thing.
              </div>
              <div className="row">
                <Leaf />
                Build a habit.
              </div>
              <div className="row">
                <NotebookPen />
                Write about your day.
              </div>
            </>,
            <input
              aria-label="Name"
              maxLength={16}
              value={name}
              onChange={(e) => setName(e.target.value)}
            />,
            <Tabs items={["25 min", "50 min", "90 min"]} value={goal} set={setGoal} />,
            <Chips items={routines.map((i) => i.title)} value={choices} set={select} multi />,
            <>
              <p>Minutes per session</p>
              <Tabs items={["25", "40", "55"]} value={min} set={set} />
            </>,
            <>
              <p>
                Notifications can remind you to reflect. This preview won’t request Android access.
              </p>
              <Choice
                label="Daily reflection reminder"
                on={prefs["Daily reflection reminder"]}
                change={() =>
                  setPrefs({
                    ...prefs,
                    "Daily reflection reminder": !prefs["Daily reflection reminder"],
                  })
                }
              />
            </>,
            <p>
              Optional app usage access can help detect distractions during focus. Blocking is best
              effort. Configure the preview in Focus → Blocklist.
            </p>,
            <p>
              {name || "Alex"}, start with {min} minutes of focus and {choices.length} habits. You
              can adjust these later.
            </p>,
          ][step]
        }
      </div>
      <button
        className="primary"
        onClick={() => {
          if (step < 9) return next(step + 1);
          setRoutines(routines.filter((i) => choices.includes(i.title)));
          choose("Focus", +min);
          go("Home");
        }}
      >
        {!step ? "Get started" : step === 9 ? "Go to dashboard" : "Continue"}
        <ArrowRight size={18} />
      </button>
      {step > 0 && <button onClick={() => next(step - 1)}>Back</button>}
    </section>
  );
}
export function FocusTools({ go, tag, setTag, tags, setTags, choose, data }) {
  const [sheet, open] = useState(""),
    [text, write] = useState(""),
    [editing, edit] = useState("");
  return (
    <>
      <div className="chips justify-center">
        {[tag, "Custom", "Blocklist", "History"].map((t, i) => (
          <button
            key={i}
            onClick={() => {
              if (i === 2) return go("Blocklist");
              write("");
              edit("");
              open(["Session tags", "Custom minutes", "", "Focus history"][i]);
            }}
          >
            {t}
          </button>
        ))}
      </div>
      {sheet && (
        <Sheet title={sheet} close={() => open("")}>
          {sheet === "Custom minutes" ? (
            <>
              <input
                type="number"
                min={1}
                max={180}
                value={text}
                placeholder="1–180 minutes"
                onChange={(e) => write(e.target.value)}
              />
              <button
                disabled={!Number.isInteger(+text) || +text < 1 || +text > 180}
                className="primary"
                onClick={() => {
                  choose("Focus", +text);
                  open("");
                }}
              >
                Set duration
              </button>
            </>
          ) : sheet === "Focus history" ? (
            <>
              <Chips items={tags} value={tag} set={setTag} />
              {!data.some((e) => e.kind === "Focus" && e.title === tag) && (
                <p>No sessions for this tag yet.</p>
              )}
              {data
                .filter((e) => e.kind === "Focus" && e.title === tag)
                .map((e, i) => (
                  <div className="between" key={i}>
                    {dateLabel(e.at)}
                    <small>{Math.round(e.minutes * 60)} sec</small>
                  </div>
                ))}
            </>
          ) : (
            <>
              <small>Recent tags</small>
              {tags.map((t) => (
                <div className="between" key={t}>
                  <button
                    className={tag === t ? "accent" : ""}
                    onClick={() => {
                      setTag(t);
                      setTags([t, ...tags.filter((v) => v !== t)]);
                      open("");
                    }}
                  >
                    {t}
                  </button>
                  <button
                    onClick={() => {
                      write(t);
                      edit(t);
                    }}
                  >
                    Edit
                  </button>
                </div>
              ))}
              <input
                maxLength={28}
                value={text}
                placeholder="New tag"
                onChange={(e) => write(e.target.value)}
              />
              <button
                className="primary"
                disabled={!text.trim() || tags.includes(text.trim())}
                onClick={() => {
                  setTag(text.trim());
                  setTags([text.trim(), ...tags.filter((t) => t !== editing)]);
                  open("");
                }}
              >
                {editing ? "Rename tag" : "Create tag"}
              </button>
            </>
          )}
        </Sheet>
      )}
    </>
  );
}
