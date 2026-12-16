import { useState, useEffect } from "react";
import { ArrowLeft, Check, ChevronRight, ChevronLeft } from "lucide-react";
import { dateKey } from "./ui";
export function Frame({ title, back, release = 1, children, action = null }) {
  return (
    <section
      className="stack module"
      style={
        {
          "--tone": `var(--${["", "hot", "learning", "social", "analytics"][release]})`,
        } as React.CSSProperties
      }
    >
      <div className="between">
        <button className="circle" aria-label="Back" onClick={back}>
          <ArrowLeft size={20} />
        </button>
        <span className="meta">
          R{release} ·{" "}
          {["", "DailyZen", "Learning preview", "Social preview", "Research concept"][release]}
        </span>
        {action || <span className="w-10" />}
      </div>
      <h1>{title}</h1>
      {children}
    </section>
  );
}
export function LinkRow({ icon: Icon, title, detail = "", onClick }) {
  return (
    <button className="row shortcut" onClick={onClick}>
      <span className="glyph">
        <Icon size={21} />
      </span>
      <div>
        <b>{title}</b>
        {detail && <p>{detail}</p>}
      </div>
      <ChevronRight size={18} color="var(--sub)" />
    </button>
  );
}
export function Chips({ items, value, set, multi = false }) {
  return (
    <div className="chips">
      {items.map((v) => (
        <button
          key={v}
          aria-pressed={multi ? value.includes(v) : value === v}
          onClick={() =>
            set(multi ? (value.includes(v) ? value.filter((x) => v !== x) : [...value, v]) : v)
          }
        >
          {v}
        </button>
      ))}
    </div>
  );
}
export function Calendar({ date, set, mark, allowFuture = false }) {
  const [month, move] = useState(new Date(date.getFullYear(), date.getMonth(), 1));
  useEffect(() => {
    move(new Date(date.getFullYear(), date.getMonth(), 1));
  }, [date]);
  const y = month.getFullYear(),
    m = month.getMonth();
  return (
    <div className="panel stack">
      <div className="between">
        <button
          className="circle"
          aria-label="Previous month"
          onClick={() => move(new Date(y, m - 1, 1))}
        >
          <ChevronLeft />
        </button>
        <h3>{month.toLocaleDateString("en", { month: "long", year: "numeric" })}</h3>
        <button
          className="circle"
          aria-label="Next month"
          disabled={!allowFuture && new Date(y, m + 1, 1) > new Date()}
          onClick={() => move(new Date(y, m + 1, 1))}
        >
          <ChevronRight />
        </button>
      </div>
      <div className="boardGrid text-sm">
        {"MTWTFSS".split("").map((s, i) => (
          <small key={i}>{s}</small>
        ))}
        {Array.from({ length: (month.getDay() + 6) % 7 }, (_, i) => (
          <span key={i} />
        ))}
        {Array.from({ length: new Date(y, m + 1, 0).getDate() }, (_, i) => {
          const d = new Date(y, m, i + 1);
          return (
            <button
              key={i}
              aria-label={d.toDateString()}
              aria-pressed={dateKey(date) === dateKey(d)}
              disabled={!allowFuture && d > new Date()}
              data-mark={!!mark(d)}
              onClick={() => set(d)}
            >
              {i + 1}
            </button>
          );
        })}
      </div>
    </div>
  );
}
export function Choice({ label, on, change }) {
  return (
    <button className="between w-full text-left py-2" aria-pressed={on} onClick={change}>
      {label}
      <span className={"tick " + (on ? "done" : "")}>{on && <Check size={16} />}</span>
    </button>
  );
}
