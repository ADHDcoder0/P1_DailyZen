import { useEffect, useRef } from "react";
import {
  House,
  ChartNoAxesColumn,
  Timer,
  BookOpen,
  Settings,
  ArrowRight,
  MoonStar,
  Sunrise,
  Check,
  X,
} from "lucide-react";
export const names = ["Home", "Analytics", "Focus", "Journal", "Settings"];
export const moods = ["Terrible", "Low", "Okay", "Good", "Great"];
export function Logo() {
  return (
    <div className="row brand">
      <svg width="36" height="36" viewBox="0 0 40 40" fill="var(--accent)">
        <path d="M20 3Q8 15 20 28Q32 15 20 3" />
        <path d="M4 10Q4 26 18 30Q11 23 12 14ZM36 10Q36 26 22 30Q29 23 28 14Z" />
        <path d="M0 23Q3 36 20 34Q37 36 40 23Q32 31 20 32Q8 31 0 23" />
      </svg>
      DailyZen
    </div>
  );
}
export function FloatingBottomBar({ page, go, running }) {
  return (
    <nav className="glass glassbar">
      {[House, ChartNoAxesColumn, Timer, BookOpen, Settings].map((Icon, i) => (
        <button
          key={i}
          onClick={() => go(names[i])}
          aria-current={page === names[i] ? "page" : undefined}
        >
          <span className={i === 2 ? "circle pop" : ""}>
            <Icon
              size={i === 2 ? 26 : 23}
              fill={page === names[i] && i === 0 ? "currentColor" : "none"}
            />
          </span>
          {i === 2 && running ? "In focus" : names[i]}
        </button>
      ))}
    </nav>
  );
}
export function Tabs({ items, value, set }) {
  return (
    <div className="segments">
      {items.map((item) => (
        <button key={item} aria-pressed={item === value} onClick={() => set(item)}>
          {item}
        </button>
      ))}
    </div>
  );
}
export function Sheet({ title, close, children }) {
  const ref = useRef<HTMLDialogElement>(null);
  useEffect(() => {
    ref.current?.showModal();
  }, []);
  return (
    <dialog
      ref={ref}
      aria-label={title}
      onCancel={close}
      onClick={(e) => {
        if (e.target === ref.current) close();
      }}
    >
      <div className="stack" onClick={(e) => e.stopPropagation()}>
        <div className="between">
          <h2>{title}</h2>
          <button aria-label="Close" className="circle" onClick={close}>
            <X />
          </button>
        </div>
        {children}
      </div>
    </dialog>
  );
}
export function MoodSelector({ value, set }) {
  return (
    <div className="flex justify-between">
      {moods.map((s, i) => (
        <button
          key={s}
          className="mood"
          aria-pressed={i + 1 === value}
          onClick={() => set(i + 1 === value ? 0 : i + 1)}
        >
          <svg width="42" height="42" viewBox="0 0 40 40">
            <circle cx="20" cy="20" r="19" fill="currentColor" />
            <g fill="var(--bg)">
              <circle cx="14" cy="16" r="1.7" />
              <circle cx="26" cy="16" r="1.7" />
            </g>
            <path
              d={`M13 ${26 - i} Q20 ${14 + i * 5} 27 ${26 - i}`}
              stroke="var(--bg)"
              strokeWidth="2"
              fill="none"
              strokeLinecap="round"
            />
          </svg>
          {s}
        </button>
      ))}
    </div>
  );
}
export const dateKey = (d: Date) =>
  [
    d.getFullYear(),
    String(d.getMonth() + 1).padStart(2, "0"),
    String(d.getDate()).padStart(2, "0"),
  ].join("-");
export const shift = (d: Date, n: number) =>
  new Date(d.getFullYear(), d.getMonth(), d.getDate() + n, 12);
export const dateLabel = (d: Date) =>
  d.toLocaleDateString("en-US", { weekday: "long", month: "long", day: "numeric" });
export const clock = (d: Date) =>
  d.toLocaleTimeString("en-US", { hour: "numeric", minute: "2-digit" });
export function DateSelector({ date, set }) {
  return (
    <div className="week">
      {Array.from({ length: 7 }, (_, i) => {
        const day = shift(date, i - ((date.getDay() + 6) % 7));
        return (
          <button
            aria-label={dateLabel(day)}
            key={i}
            aria-pressed={dateKey(day) === dateKey(date)}
            onClick={() => set(day)}
          >
            {day.toLocaleDateString("en-US", { weekday: "short" })}
            <strong>{day.getDate()}</strong>
          </button>
        );
      })}
    </div>
  );
}
export function ReflectionCard({ evening = false, done, onClick }) {
  const Icon = evening ? MoonStar : Sunrise;
  return (
    <button
      className="panel reflection"
      style={{ "--art": `url('/${evening ? "evening" : "morning"}.webp')` } as React.CSSProperties}
      onClick={onClick}
    >
      <Icon color={evening ? "#c0c6ff" : "#ffb490"} size={28} />
      <h3>
        {evening ? "Evening" : "Morning"}
        <br />
        {evening ? "reflection" : "preparation"}
      </h3>
      <span className={"circle " + (done ? "done" : "")}>
        {done ? <Check size={19} /> : <ArrowRight size={18} />}
      </span>
    </button>
  );
}
export function Progress({ value }) {
  return (
    <div className="progress">
      <div style={{ width: value + "%" }} />
    </div>
  );
}
export function Waves() {
  return (
    <svg className="waves" viewBox="0 0 280 100" preserveAspectRatio="none">
      {Array.from({ length: 23 }, (_, i) => (
        <path
          key={i}
          d={`M0 ${74 + i * 2} C110 ${105 - i * 5} 103 ${-56 + i * 8} 280 ${64 - i * 2}`}
          stroke="#ff9486"
          strokeWidth=".8"
          opacity=".32"
          fill="none"
        />
      ))}
    </svg>
  );
}
export const timerText = (s: number) =>
  [Math.floor(s / 60), s % 60].map((n) => String(n).padStart(2, "0")).join(":");
export function CircularFocusTimer({ seconds, total, label }) {
  return (
    <div className="dial">
      <svg viewBox="0 0 300 300">
        <circle cx="150" cy="150" r="141" stroke="#ffffff14" strokeWidth="7" fill="none" />
        <circle
          cx="150"
          cy="150"
          r="141"
          stroke="var(--accent)"
          strokeWidth="7"
          strokeLinecap="round"
          fill="none"
          pathLength="100"
          strokeDasharray={`${(seconds / total) * 100} 100`}
          transform="rotate(-90 150 150)"
          style={{ transition: "stroke-dasharray 1s linear" }}
        />
      </svg>
      <div>
        <h1>{timerText(seconds)}</h1>
        <span className="meta accent">{label}</span>
      </div>
    </div>
  );
}
