import {
  Explore,
  TaskRow,
  Planner,
  Welcome,
  FocusTools,
  initialHabits,
  initialTasks,
  weekdays,
  streaks,
} from "./Core";
import { lazy, Suspense } from "react";
const Access = lazy(() => import("./Access").then((m) => ({ default: m.Access })));
const Learning = lazy(() => import("./Learning"));
const Social = lazy(() => import("./Social"));
import Journal from "./Journal";
import { useState, useEffect } from "react";
import {
  History,
  Play,
  Pause,
  Square,
  Feather,
  ChevronRight,
  ChevronLeft,
  Check,
  Wind,
  Droplets,
  BookOpen,
  Smile,
  LayoutGrid,
  ImagePlus,
  ArrowRight,
  ArrowLeft,
  Timer,
  X,
  Sunrise,
} from "lucide-react";
import {
  FloatingBottomBar,
  Logo,
  Tabs,
  Sheet,
  MoodSelector,
  DateSelector,
  dateKey,
  dateLabel,
  clock,
  shift,
  ReflectionCard,
  Progress,
  Waves,
  CircularFocusTimer,
  timerText,
  names,
  moods,
} from "./ui";
import { habits, prompts, reflections, examples, forDay, stats, type Entry } from "./data";
import Analytics from "./Analytics";
const Guide = lazy(() => import("./Guide"));
const daily = [
  "What brought you a moment of calm today?",
  "What’s one small thing you’re grateful for today?",
  "What made you smile today?",
  "What would you like to make more time for?",
  "When did you feel most like yourself today?",
  "What’s something you learned about yourself today?",
  "What would you like to carry into next week?",
];
const modes = ["Focus", "Short break", "Long break"];
const durations = [
  [1, 25, 40, 55],
  [1, 3, 5, 10],
  [10, 15, 20, 30],
];
const periods = ["Morning", "Evening"];
export default function App() {
  const now = new Date(),
    hour = now.getHours(),
    today = dateKey(now);
  const [page, setPage] = useState("Journal"),
    [sheet, show] = useState(""),
    [date, setDate] = useState(now),
    [name, setName] = useState("Alex"),
    [sample, setSample] = useState(true),
    [prefs, setPrefs] = useState<Record<string, any>>({}),
    [events, setEvents] = useState(examples),
    [questions, setQuestions] = useState(prompts),
    [mood, setMood] = useState(0),
    [period, setPeriod] = useState(periods[+(hour >= 12)]),
    [answers, answer] = useState<string[]>([]),
    [step, setStep] = useState(0),
    [title, setTitle] = useState(""),
    [body, setBody] = useState(""),
    [image, setImage] = useState(""),
    [origin, setOrigin] = useState("Home"),
    [view, setView] = useState<Entry>(),
    [journalTab, tab] = useState("Entries"),
    [board, setBoard] = useState(0);
  const [editing, edit] = useState<Entry>(),
    [note, setNote] = useState("");
  const [mode, setMode] = useState("Focus"),
    [lengths, setLengths] = useState([25, 5, 15]),
    [deadline, run] = useState(0),
    [paused, setPaused] = useState(false),
    [left, setLeft] = useState(1500),
    [elapsed, setElapsed] = useState(0);
  const [routines, setRoutines] = useState(initialHabits),
    [tasks, setTasks] = useState(initialTasks),
    [initial, pick] = useState(null),
    [goal, setGoal] = useState("50 min"),
    [tag, setTag] = useState("Studying"),
    [tags, setTags] = useState(["Studying", "Development", "Reading", "Writing", "Personal work"]),
    [blocked, setBlocked] = useState<string[]>([]);
  const scheduled = routines.filter((r) => r.days.includes(weekdays[date.getDay()])),
    due = tasks.filter((t) => (sample || !t.sample) && t.due === dateKey(date));
  function toggleTask(t) {
    setTasks(tasks.map((v) => (v === t ? { ...t, done: !t.done } : v)));
    if (!t.done) add({ at: new Date(), kind: "Task", title: t.title });
    else setEvents(events.filter((e) => !(e.kind === "Task" && e.title === t.title)));
  }
  const total = lengths[modes.indexOf(mode)] * 60,
    active = !!deadline || paused;
  const data = events.filter((e) => sample || !e.sample).sort((a, b) => +b.at - +a.at),
    day = forDay(data, date),
    future = dateKey(date) > today,
    selected = dateKey(date) === today;
  const count = scheduled.filter((r) =>
      day.some((e) => e.title === r.title && ["Habit", "Breathing"].includes(e.kind)),
    ).length,
    ref = reflections.indexOf(page),
    qs = questions[ref] || [],
    prompt = daily[date.getDay()];
  const [visited, visit] = useState<string[]>([]);
  function go(next: string) {
    if (!visited.includes(next)) visit([...visited, next]);
    show("");
    pick(null);
    setPage(next);
    window.scrollTo(0, 0);
    setMood(0);
    setStep(0);
    answer([]);
    if (next === "Home") setDate(new Date());
    if (next === "Journal") tab("Entries");
  }
  function add(...entries: Entry[]) {
    setEvents((old) => [...entries, ...old]);
  }
  function stamp() {
    const at = new Date(date);
    at.setHours(now.getHours(), now.getMinutes(), now.getSeconds());
    return at;
  }
  function write(fromPrompt = false) {
    edit(undefined);
    setOrigin(page);
    setTitle(fromPrompt ? prompt : "");
    setBody("");
    setImage("");
    if (!fromPrompt) setDate(now);
    go("Write");
  }
  function open(e: Entry) {
    setView(e);
    show("Entry");
  }
  function checkIn() {
    setMood(0);
    setNote("");
    setPeriod(periods[+(hour >= 12)]);
    show("Mood check-in");
  }
  function choose(m: string, min = lengths[modes.indexOf(m)]) {
    setMode(m);
    setLengths(lengths.map((v, i) => (modes[i] === m ? min : v)));
    setLeft(min * 60);
  }
  function complete(seconds: number) {
    run(0);
    setPaused(false);
    setElapsed(seconds);
    setLeft(total);
    go("Session complete");
  }
  useEffect(() => {
    if (!deadline) return;
    function tick() {
      const remaining = Math.max(0, Math.ceil((deadline - Date.now()) / 1000));
      setLeft(remaining);
      if (!remaining) complete(total);
    }
    const id = setInterval(tick, 250);
    return () => clearInterval(id);
  }, [deadline]);
  function toggle(
    label: string,
    value = prefs[label],
    action = () => setPrefs({ ...prefs, [label]: !value }),
  ) {
    return (
      <button
        key={label}
        className="between w-full py-2 text-left"
        role="switch"
        aria-checked={!!value}
        onClick={action}
      >
        {label}
        <span className="switch" aria-checked={!!value} />
      </button>
    );
  }
  function habit(i: number) {
    const text = scheduled[i].title,
      done = day.find((e) => e.title === text && ["Habit", "Breathing"].includes(e.kind)),
      Icon = [Droplets, BookOpen, Wind][i % 3];
    return (
      <button
        key={text}
        className="between habit"
        aria-pressed={!!done}
        disabled={future}
        onClick={() =>
          done
            ? setEvents(events.filter((e) => e !== done))
            : add({ at: stamp(), title: text, kind: text === habits[2] ? "Breathing" : "Habit" })
        }
      >
        <span className="row">
          <Icon size={20} color={["#8cbcff", "#c8abff", "#7ed8c6"][i]} />
          {text}
        </span>
        <span className={"tick " + (done ? "done" : "")}>{done && <Check size={16} />}</span>
      </button>
    );
  }
  const home = (
    <>
      <section className="hero">
        <h1>
          Good {hour < 12 ? "morning" : hour < 17 ? "afternoon" : "evening"}, {name || "Alex"}
          <span className="accent">.</span>
        </h1>
        <p>{dateLabel(date)}</p>
        <DateSelector date={date} set={setDate} />
      </section>
      <div className="dashboard">
        <section className="stack">
          <div className="between">
            <h2>Daily reflections</h2>
            <button className="row accent text-sm !gap-2" onClick={checkIn} disabled={future}>
              <Smile size={18} />
              Mood check-in
            </button>
          </div>
          <div className="pair">
            {reflections.map((r, i) => {
              const e = day.find((e) => e.kind === r);
              return (
                <ReflectionCard
                  key={r}
                  evening={!!i}
                  done={!!e}
                  onClick={() => (e ? open(e) : future ? show("Upcoming day") : go(r))}
                />
              );
            })}
          </div>
          <button
            className="panel prompt between"
            onClick={() => (future ? show("Upcoming day") : write(true))}
          >
            <div>
              <span className="row meta accent !gap-2">
                <Feather size={19} />
                Daily journal prompt
              </span>
              <h3>{prompt}</h3>
            </div>
            <span className="circle">
              <ArrowRight size={20} />
            </span>
          </button>
        </section>
        <section className="stack">
          <h2>{selected ? "Today’s rhythm" : "Daily rhythm"}</h2>
          <button
            className="panel focuscard between"
            onClick={() => {
              if (!active) choose("Focus");
              go("Focus");
            }}
          >
            <Waves />
            <div>
              <h3>{active ? "Return to session" : "Focus session"}</h3>
              <p className="mt-1 text-sm">
                {active ? timerText(left) : lengths[0] + " min"} · {active ? mode : "Pomodoro"}
              </p>
            </div>
            <span className="circle pop">
              <Play fill="currentColor" size={21} />
            </span>
          </button>
          <section className="panel habits">
            <div className="between mb-2">
              <button className="row" onClick={() => go("Habits")}>
                <h3>Daily habits</h3>
                <ChevronRight size={16} />
              </button>
              <span className="text-sm text-[#89dbc9]">
                {count} of {scheduled.length}
              </span>
            </div>
            <Progress value={(count / (scheduled.length || 1)) * 100} />
            <div className="mt-2">
              {scheduled.map((_, i) => habit(i))}
              {!scheduled.length && <button onClick={() => go("Habits")}>Add a habit</button>}
            </div>
          </section>
        </section>
        <section className="panel">
          <button className="between w-full mb-2" onClick={() => go("Tasks")}>
            <h3>
              To-do · {due.filter((t) => t.done).length}/{due.length}
            </h3>
            <ChevronRight />
          </button>
          {due.map((t, i) => (
            <TaskRow
              key={i}
              item={t}
              toggle={() => toggleTask(t)}
              open={() => {
                go("Tasks");
                pick(t);
              }}
            />
          ))}
          {!due.length && (
            <button className="accent" onClick={() => go("Tasks")}>
              Plan your day
            </button>
          )}
        </section>
        <button className="panel stack" onClick={() => go("Streaks")}>
          <h3>{streaks(data)[0]} day streak</h3>
          <p>
            {Math.round(stats(day).Focus)} / {goal} focused
          </p>
          <Progress value={Math.min(100, (stats(day).Focus / parseInt(goal)) * 100)} />
        </button>
        <Explore go={go} />
      </div>
    </>
  );
  const focus = (
    <section className="stack narrow text-center">
      <h1 className="!text-3xl">{mode === "Focus" ? "Focus session" : mode}</h1>
      {!active && <Tabs items={modes} value={mode} set={(m: string) => choose(m)} />}
      <CircularFocusTimer
        seconds={left}
        total={total}
        label={deadline ? (mode === "Focus" ? "Focusing" : "Resting") : active ? "Paused" : "Ready"}
      />
      {!active ? (
        <Tabs
          items={durations[modes.indexOf(mode)].map((n) => n + " min")}
          value={total / 60 + " min"}
          set={(n: string) => choose(mode, parseInt(n))}
        />
      ) : (
        <p>{deadline ? "Take it one breath at a time." : "Resume when you’re ready."}</p>
      )}
      <div className="row">
        <button
          className="primary flex-1"
          onClick={() => {
            setPaused(!!deadline);
            run(deadline ? 0 : Date.now() + left * 1000);
          }}
        >
          {deadline ? <Pause size={20} /> : <Play size={20} />}
          {deadline
            ? "Pause"
            : active
              ? "Resume"
              : mode === "Focus"
                ? "Start focus"
                : "Start break"}
        </button>
        {active && (
          <button
            className="secondary"
            onClick={() => {
              run(0);
              setPaused(true);
              show("End session?");
            }}
          >
            <Square size={17} />
            Stop
          </button>
        )}
      </div>
      {!active && mode === "Focus" && (
        <FocusTools {...{ go, tag, setTag, tags, setTags, choose, data }} />
      )}
      {active && mode === "Focus" && (
        <p>
          {tag} ·{" "}
          {blocked.length ? `Blocking preview: ${blocked.join(", ")}` : "No app restrictions"}
        </p>
      )}
      {active && (
        <button
          className="accent py-2"
          onClick={() => complete(total - left)}
          disabled={left === total}
        >
          Complete session
        </button>
      )}
    </section>
  );
  const completed = page === "Session complete";
  const summary = (
    <section className="stack narrow text-center">
      <div className="circle pop mx-auto !w-20 !h-20">
        <Check size={40} />
      </div>
      <h1>{completed ? "Session complete" : "Session summary"}</h1>
      <p>{mode === "Focus" ? "You made time for what matters." : "A little space to reset."}</p>
      <div className="panel stack">
        <div className="between">
          <h3>{mode === "Focus" ? tag : mode}</h3>
          <h2>{timerText(elapsed)}</h2>
        </div>
        {completed ? (
          <>
            <hr />
            <h3>How do you feel?</h3>
            <MoodSelector value={mood} set={setMood} />
          </>
        ) : (
          <p>{mood ? `Mood · ${moods[mood - 1]}` : "No mood recorded"} · Added to timeline</p>
        )}
      </div>
      {completed ? (
        <button
          className="primary"
          onClick={() => {
            add({
              at: new Date(),
              kind: mode,
              title: mode === "Focus" ? tag : mode,
              minutes: elapsed / 60,
              note: timerText(elapsed),
              mood,
            });
            setPage("Summary");
          }}
        >
          View summary <ArrowRight size={18} />
        </button>
      ) : (
        <>
          <button className="primary" onClick={() => go("Home")}>
            Finish
          </button>
          <button className="secondary" onClick={() => go("Focus")}>
            Start another session
          </button>
        </>
      )}
    </section>
  );
  function entry(e: Entry, i: number, timeline = false) {
    const Icon =
      e.kind === "Focus"
        ? Timer
        : e.kind === "Mood"
          ? Smile
          : e.kind === "Journal"
            ? Feather
            : e.kind === "Breathing"
              ? Wind
              : e.kind === "Habit"
                ? Check
                : Sunrise;
    return (
      <button className="panel entry stack !gap-3 w-full" key={i} onClick={() => open(e)}>
        <div className="between">
          <span className="row meta accent">
            <Icon size={18} />
            {timeline ? e.kind : dateLabel(e.at)}
          </span>
          <small>{clock(e.at)}</small>
        </div>
        <h3>
          {e.title}
          {e.sample && <small className="ml-3 font-normal">Sample</small>}
        </h3>
        {e.note ? (
          <p className="line-clamp-2">{e.note}</p>
        ) : e.minutes ? (
          <p>{e.minutes} min</p>
        ) : null}
        {!!e.mood && <small>{moods[e.mood - 1]}</small>}
      </button>
    );
  }
  const journal = (
    <Journal
      data={data}
      date={date}
      setDate={setDate}
      tab={journalTab}
      setTab={tab}
      open={open}
      write={write}
      checkIn={checkIn}
      entry={entry}
    />
  );
  const editor = (
    <section className="stack">
      <div className="between">
        <button className="secondary" onClick={() => show("Discard entry?")}>
          Discard
        </button>
        <button
          className="primary"
          disabled={!body.trim()}
          onClick={() => {
            const saved = {
              ...editing,
              at: editing
                ? new Date(
                    date.getFullYear(),
                    date.getMonth(),
                    date.getDate(),
                    editing.at.getHours(),
                    editing.at.getMinutes(),
                  )
                : stamp(),
              kind: "Journal",
              title: title.trim() || "Untitled entry",
              note: body,
              image,
              mood,
              cover: editing?.cover ?? events.length % 8,
            };
            setEvents([saved, ...events.filter((e) => e !== editing)]);
            go("Journal");
            open(saved);
          }}
        >
          Save entry
        </button>
      </div>
      <label className="row">
        <input
          type="date"
          max={today}
          aria-label="Journal date"
          value={dateKey(date)}
          onChange={(e) => {
            if (e.target.value && e.target.value <= today)
              setDate(new Date(e.target.value + "T12:00"));
          }}
        />
        {clock(editing?.at || now)}
      </label>
      <textarea
        aria-label="Title"
        rows={2}
        className="journal !text-3xl font-bold !leading-tight"
        placeholder="Title"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
      />
      <textarea
        aria-label="Body"
        className="journal"
        rows={6}
        placeholder="What’s on your mind?"
        value={body}
        onChange={(e) => setBody(e.target.value)}
      />
      {image ? (
        <div className="row">
          <img src={image} className="h-28 rounded-xl" />
          <button aria-label="Remove image" onClick={() => setImage("")}>
            <X />
          </button>
        </div>
      ) : (
        <label className="row cursor-pointer accent">
          <ImagePlus />
          Attach image
          <input
            className="sr-only"
            type="file"
            accept="image/*"
            onChange={(e) => {
              const file = e.target.files?.[0];
              if (file) setImage(URL.createObjectURL(file));
            }}
          />
        </label>
      )}
      <hr />
      <p>Mood · Optional</p>
      <MoodSelector value={mood} set={setMood} />
    </section>
  );
  const reflection = (
    <section className="stack">
      <div className="between">
        <button
          className="circle"
          aria-label="Back"
          onClick={() => (step ? setStep(step - 1) : go("Home"))}
        >
          <ArrowLeft />
        </button>
        <h3>{page}</h3>
        <small>
          {step + 1} / {qs.length + 1}
        </small>
      </div>
      <Progress value={((step + 1) / (qs.length + 1)) * 100} />
      <p>{dateLabel(date)}</p>
      {step < qs.length ? (
        <div className="stack enter" key={step}>
          <h1>{qs[step]}</h1>
          <textarea
            rows={6}
            placeholder="Take your time…"
            value={answers[step] || ""}
            onChange={(e) => {
              const a = [...answers];
              a[step] = e.target.value;
              answer(a);
            }}
          />
          <button className="primary" onClick={() => setStep(step + 1)}>
            {answers[step]?.trim() ? "Continue" : "Skip prompt"}
            <ArrowRight size={18} />
          </button>
        </div>
      ) : (
        <>
          <h1>How do you feel?</h1>
          <MoodSelector value={mood} set={setMood} />
          <button
            className="primary mt-6"
            onClick={() => {
              add({
                at: stamp(),
                title: page,
                kind: page,
                note: qs
                  .map((q, i) => (answers[i]?.trim() ? q + "\n" + answers[i] : ""))
                  .filter(Boolean)
                  .join("\n\n"),
                mood,
              });
              go("Home");
              setDate(date);
            }}
          >
            Complete reflection
          </button>
        </>
      )}
    </section>
  );
  const settings = (
    <section className="stack">
      <h1>Settings</h1>
      <Explore go={go} />
      <div className="panel stack">
        <h3>Profile & appearance</h3>
        <label className="between">
          First name
          <input
            className="w-1/2"
            maxLength={16}
            value={name}
            onChange={(e) => setName(e.target.value)}
          />
        </label>
        {toggle("Plain midnight background")}
        {toggle("Reduce motion")}
      </div>
      <div className="panel stack">
        <h3>Focus preferences</h3>
        {modes.map((m, i) => (
          <label className="between" key={m}>
            {m}
            <select
              disabled={active}
              value={lengths[i]}
              onChange={(e) => {
                const minutes = +e.target.value;
                setLengths(lengths.map((v, j) => (j === i ? minutes : v)));
                if (mode === m) setLeft(minutes * 60);
              }}
            >
              {durations[i].map((n) => (
                <option value={n} key={n}>
                  {n} min
                </option>
              ))}
            </select>
          </label>
        ))}
        {active && <small>Finish your session to change durations.</small>}
        {toggle("Do Not Disturb")}
        {toggle("Always-on display")}
        {toggle("Daily reflection reminder")}
        {prefs["Daily reflection reminder"] && (
          <input
            type="time"
            aria-label="Reminder time"
            value={prefs.time || "20:00"}
            onChange={(e) => setPrefs({ ...prefs, time: e.target.value })}
          />
        )}
        <small>
          These three switches preview Android preferences only. They don’t change your device or
          send notifications.
        </small>
      </div>
      <div className="panel">
        <h3>Reflection prompts</h3>
        {reflections.map((r, i) => (
          <details key={r}>
            <summary>{r}</summary>
            {prompts[i].map((q) =>
              toggle(q, questions[i].includes(q), () => {
                const next = questions[i].includes(q)
                  ? questions[i].filter((v) => v !== q)
                  : [...questions[i], q];
                if (next.length) setQuestions(questions.map((qs, j) => (j === i ? next : qs)));
              }),
            )}
            <small>Keep at least one prompt.</small>
          </details>
        ))}
      </div>
      <div className="panel stack">
        <h3>Prototype</h3>
        {toggle("Show sample activity", sample, () => setSample(!sample))}
        <small>
          Illustrative history and session-only entries. Reloading resets this prototype.
        </small>
        <button className="between" onClick={() => go("Welcome")}>
          Onboarding <ChevronRight />
        </button>
        <button className="between" onClick={() => go("Guide")}>
          Design guide & reference board <ChevronRight />
        </button>
      </div>
    </section>
  );
  const welcome = (
    <Welcome
      {...{ go, name, setName, routines, setRoutines, goal, setGoal, choose, prefs, setPrefs }}
    />
  );
  const main = names.includes(page);
  return (
    <div
      className={
        "shell " +
        (prefs["Reduce motion"] ? "quiet " : "") +
        (prefs["Plain midnight background"] ? "flat" : "")
      }
    >
      {["Home", "Focus", "Summary", "Session complete", "Welcome"].includes(page) && (
        <div className="scene" />
      )}
      <div className="wrap">
        <header className="between">
          <button onClick={() => go("Home")} aria-label="DailyZen home">
            <Logo />
          </button>
          <div className="row">
            {page === "Journal" ? (
              <button
                className="glass timeline row"
                aria-label="Explore releases"
                onClick={() => show("Explore")}
              >
                <LayoutGrid size={18} />
                Explore
              </button>
            ) : (
              main && (
                <button
                  aria-label="Daily timeline"
                  className="glass timeline row"
                  onClick={() => {
                    go("Journal");
                    tab("Timeline");
                  }}
                >
                  <History size={18} />
                  Timeline
                </button>
              )
            )}
            <button
              aria-label="Profile and settings"
              className="circle avatar"
              onClick={() => show("Profile")}
            />
          </div>
        </header>
        <main key={page} className={"enter " + (page === "Home" ? "" : "content")}>
          {page === "Home" ? (
            home
          ) : page === "Focus" ? (
            focus
          ) : page === "Journal" ? (
            journal
          ) : page === "Write" ? (
            editor
          ) : ref >= 0 ? (
            reflection
          ) : page === "Analytics" ? (
            <Analytics
              routines={routines}
              data={data}
              sample={sample}
              timeline={(d: Date) => {
                setDate(d);
                go("Journal");
                tab("Timeline");
              }}
            />
          ) : ["Tasks", "Habits", "Streaks"].includes(page) ? (
            <Planner
              {...{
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
                day: date,
                toggleTask,
              }}
            />
          ) : ["Learning", "Social", "Advanced Focus", "Blocklist"].includes(page) ? null : page ===
            "Settings" ? (
            settings
          ) : page === "Welcome" ? (
            welcome
          ) : page === "Guide" ? (
            <Suspense fallback={<p role="status">Opening design guide…</p>}>
              <Guide board={board} setBoard={setBoard} go={go} mood={checkIn} />
            </Suspense>
          ) : (
            summary
          )}
        </main>
        {["Learning", "Social", "Advanced Focus", "Blocklist"].map(
          (route) =>
            (page === route || visited.includes(route)) && (
              <div key={route} hidden={page !== route} className="content">
                <Suspense fallback={<p role="status">Opening {route}…</p>}>
                  {route === "Learning" ? (
                    <Learning go={go} visible={page === route} />
                  ) : route === "Social" ? (
                    <Social go={go} name={name} setName={setName} visible={page === route} />
                  ) : (
                    <Access
                      advanced={route === "Advanced Focus"}
                      go={go}
                      blocked={blocked}
                      setBlocked={setBlocked}
                    />
                  )}
                </Suspense>
              </div>
            ),
        )}
        {page === "Home" && sample && (
          <div className="mt-6 text-center">
            <button onClick={() => show("Profile")} className="text-xs text-[#a5b0c0]">
              Sample activity · Prototype
            </button>
          </div>
        )}
      </div>
      {main && <FloatingBottomBar page={page} go={go} running={active} />}
      {sheet && (
        <Sheet
          title={sheet === "Entry" ? view?.title : sheet === "Profile" ? name || "Alex" : sheet}
          close={() => show("")}
        >
          {sheet === "Explore" ? (
            <>
              <Explore go={go} />
              <button className="secondary" onClick={() => go("Guide")}>
                Design guide & handoff
              </button>
            </>
          ) : sheet === "Profile" ? (
            <>
              {toggle("Show sample activity", sample, () => setSample(!sample))}
              <p>Prototype changes last until reload.</p>
              <Explore go={go} />
              {["Settings", "Welcome", "Guide"].map((p, i) => (
                <button className="between py-2" key={p} onClick={() => go(p)}>
                  {["Profile & settings", "Onboarding", "Design guide & reference board"][i]}
                  <ChevronRight />
                </button>
              ))}
            </>
          ) : sheet === "Mood check-in" ? (
            <>
              <p>
                {dateLabel(date)} · {clock(now)}
              </p>
              <Tabs items={periods} set={setPeriod} value={period} />
              <MoodSelector value={mood} set={setMood} />
              <textarea
                placeholder="Add a note (optional)"
                value={note}
                onChange={(e) => setNote(e.target.value)}
              />
              <button
                className="primary"
                disabled={!mood}
                onClick={() => {
                  add({ at: stamp(), title: period + " check-in", kind: "Mood", note, mood });
                  show("Mood recorded");
                }}
              >
                Save check-in
              </button>
            </>
          ) : sheet === "Mood recorded" ? (
            <>
              <p>
                {period} · {moods[mood - 1]} · {clock(now)}
              </p>
              <button className="primary" onClick={() => show("")}>
                Done
              </button>
              <button
                className="secondary"
                onClick={() => {
                  go("Journal");
                  tab("Ratings");
                }}
              >
                Rating history
              </button>
            </>
          ) : sheet === "Entry" && view ? (
            <div className="entry stack">
              <div className="editorial">
                <small>
                  {dateLabel(view.at)} · {clock(view.at)} {view.sample ? "· Sample" : ""}
                </small>
                {view.note || (view.minutes ? view.minutes + " min" : view.kind)}
                {!!view.mood && <p>Mood · {moods[view.mood - 1]}</p>}
                {view.image && <img src={view.image} alt="Journal attachment" />}
              </div>
              {view.kind === "Journal" && (
                <div className="between">
                  <button className="secondary negative" onClick={() => show("Delete entry?")}>
                    Delete
                  </button>
                  <button
                    className="primary"
                    onClick={() => {
                      setOrigin(page);
                      go("Write");
                      edit(view);
                      setTitle(view.title);
                      setBody(view.note || "");
                      setImage(view.image || "");
                      setMood(view.mood || 0);
                      setDate(view.at);
                    }}
                  >
                    Edit entry
                  </button>
                </div>
              )}
            </div>
          ) : sheet === "Delete entry?" ? (
            <>
              <p>This removes the entry from your journal and timeline.</p>
              <button
                className="primary"
                onClick={() => {
                  setEvents(events.filter((e) => e !== view));
                  show("");
                }}
              >
                Delete entry
              </button>
              <button className="secondary" onClick={() => show("Entry")}>
                Cancel
              </button>
            </>
          ) : sheet === "End session?" ? (
            <>
              <p>{timerText(total - left)} elapsed</p>
              <button
                className="primary"
                disabled={left === total}
                onClick={() => complete(total - left)}
              >
                Complete session
              </button>
              <button
                className="secondary"
                onClick={() => {
                  setPaused(false);
                  setLeft(total);
                  show("");
                }}
              >
                Discard session
              </button>
            </>
          ) : sheet === "Discard entry?" ? (
            <>
              <button className="primary" onClick={() => go(origin)}>
                Discard
              </button>
              <button className="secondary" onClick={() => show("")}>
                Keep writing
              </button>
            </>
          ) : (
            <p>Come back on {dateLabel(date)} to record this reflection.</p>
          )}
        </Sheet>
      )}
    </div>
  );
}
