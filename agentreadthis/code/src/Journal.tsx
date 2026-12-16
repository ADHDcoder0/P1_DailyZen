import { useId, useState } from "react";
import {
  CalendarDays,
  Search,
  Plus,
  Smile,
  Frown,
  Meh,
  Laugh,
  X,
  ChevronLeft,
  ChevronRight,
} from "lucide-react";
import { Calendar } from "./kit";
import { dateKey, dateLabel, shift, moods } from "./ui";
import type { Entry } from "./data";
const inks = [
  "#27956d",
  "#436ec5",
  "#c37b29",
  "#8256be",
  "#c75757",
  "#17889e",
  "#517787",
  "#ad587c",
];
export function JournalCard({
  item,
  index,
  open,
}: {
  item: Entry;
  index: number;
  open: () => void;
}) {
  const id = useId(),
    ink = inks[(item.cover ?? index) % inks.length],
    Face = [Frown, Frown, Meh, Smile, Laugh][(item.mood || 3) - 1],
    d = item.at;
  return (
    <button className="cover" style={{ "--ink": ink } as React.CSSProperties} onClick={open}>
      <svg className="coverArt" viewBox="0 0 320 260" preserveAspectRatio="none" aria-hidden="true">
        <defs>
          <linearGradient id={id} x1="0" y1="0" x2=".85" y2="1">
            <stop stopColor={ink} />
            <stop offset="1" stopColor={ink} stopOpacity=".57" />
          </linearGradient>
          <linearGradient id={id + "a"} x1="0" y1="0" x2="0" y2="1">
            <stop stopColor={ink} stopOpacity=".15" />
            <stop offset="1" stopColor="#061127" stopOpacity=".34" />
          </linearGradient>
        </defs>
        <path d="M-10 99C54 141 82 13 165 64S278 148 340 122V280H-10Z" fill={ink} opacity=".39" />
        <path d="M-10 111C76 158 104 63 199 110S293 116 340 81V280H-10Z" fill={ink} opacity=".42" />
        <path d="M-10 110C54 156 71 89 180 145S296 98 340 99V280H-10Z" fill={`url(#${id})`} />
        <path d="M-10 178C109 118 151 204 241 173Q304 151 340 128V280H-10Z" fill={`url(#${id}a)`} />
      </svg>
      <div className="between">
        <time dateTime={dateKey(d)}>
          {d.getDate()} {d.toLocaleDateString("en", { weekday: "long" })}
          <span>{d.toLocaleDateString("en", { month: "long" })}</span>
        </time>
        {!!item.mood && <Face className="face" size={22} aria-label={moods[item.mood - 1]} />}
      </div>
      <strong className="line-clamp-2">{item.title}</strong>
    </button>
  );
}
export default function Journal({ data, date, setDate, tab, setTab, open, write, checkIn, entry }) {
  const [query, search] = useState(""),
    [searching, toggle] = useState(false),
    [filter, calendar] = useState(false);
  const grid = tab === "Entries",
    ratings = tab === "Ratings",
    all = data.filter((e: Entry) => (grid ? e.kind === "Journal" : ratings ? e.mood : true)),
    day = (e: Entry) => dateKey(e.at) === dateKey(date),
    results = all.filter(
      (e) =>
        ((grid && !filter) || day(e)) &&
        [e.title, e.note].join(" ").toLowerCase().includes(query.toLowerCase()),
    );
  return (
    <section className="stack diary">
      <div className="between">
        <div>
          <h1>Journal</h1>
          <p className="mt-1 text-sm">{dateLabel(date)}</p>
        </div>
        <div className="row">
          {grid && (
            <button
              className="circle"
              aria-label="Search entries"
              aria-pressed={searching}
              onClick={() => {
                toggle(!searching);
                search("");
              }}
            >
              {searching ? <X size={20} /> : <Search size={20} />}
            </button>
          )}
          <button
            className={"circle " + ((ratings ? !filter : filter) ? "accent" : "")}
            aria-label="Filter by date"
            aria-pressed={ratings ? !filter : filter}
            onClick={() => calendar(!filter)}
          >
            <CalendarDays size={20} />
          </button>
          <button className="primary" aria-label="New entry" onClick={() => write()}>
            <Plus size={19} />
            New entry
          </button>
        </div>
      </div>
      <div className="booktabs">
        {["Entries", "Timeline", "Ratings"].map((v) => (
          <button
            key={v}
            aria-pressed={tab === v}
            onClick={() => {
              setTab(v);
              search("");
              toggle(false);
              calendar(false);
            }}
          >
            {v}
          </button>
        ))}
        {all.some((e) => e.sample) && <small>Includes samples</small>}
      </div>
      {searching && grid && (
        <input
          autoFocus
          type="search"
          placeholder="Search titles and writing"
          aria-label="Search journal"
          value={query}
          onChange={(e) => search(e.target.value)}
        />
      )}
      {(ratings ? !filter : filter) && (
        <Calendar
          date={date}
          set={setDate}
          mark={(d) => all.some((e) => dateKey(e.at) === dateKey(d))}
        />
      )}
      {grid && filter && (
        <button className="accent" onClick={() => calendar(false)}>
          Show all dates
        </button>
      )}
      {!grid && (
        <div className="between">
          <button
            className="circle"
            aria-label="Previous day"
            onClick={() => setDate(shift(date, -1))}
          >
            <ChevronLeft />
          </button>
          <button
            className="secondary"
            onClick={checkIn}
            disabled={dateKey(date) > dateKey(new Date())}
          >
            <Smile />
            Mood check-in
          </button>
          <button
            className="circle"
            aria-label="Next day"
            onClick={() => setDate(shift(date, 1))}
            disabled={dateKey(date) >= dateKey(new Date())}
          >
            <ChevronRight />
          </button>
        </div>
      )}
      {results.length ? (
        <div key={tab} className={"enter " + (grid ? "covers" : "stack")}>
          {results.map((e, i) =>
            grid ? (
              <JournalCard item={e} index={i} open={() => open(e)} key={i} />
            ) : (
              entry(e, i, true)
            ),
          )}
        </div>
      ) : (
        <div className="text-center py-10">
          <h2>
            {grid
              ? all.length
                ? "No matches"
                : "A blank page"
              : ratings
                ? "No ratings on this day"
                : "No activity on this day"}
          </h2>
          {grid && (
            <button className="accent p-4" onClick={() => write()}>
              Write a new entry
            </button>
          )}
        </div>
      )}
    </section>
  );
}
