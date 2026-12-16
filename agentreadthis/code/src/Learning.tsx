import { useState } from "react";
import {
  BookOpen,
  ChartNoAxesColumn,
  FileUp,
  Globe,
  MonitorPlay,
  Plus,
  ChevronRight,
  Layers,
  RotateCw,
  Check,
  Clock,
} from "lucide-react";
import { Frame, LinkRow, Calendar, Chips } from "./kit";
import { Progress, shift, dateKey, dateLabel, clock, Tabs } from "./ui";
import { streaks } from "./Core";
const blank = { q: "", a: "", category: "", tags: "", due: 0, confidence: "" };
const decksSeed = [
  {
    title: "Kotlin fundamentals",
    cards: [
      ["How does val differ from var?", "A val cannot be reassigned. A var can be reassigned."],
      [
        "What does the Elvis operator do?",
        "The ?: operator returns the right side if the value on the left is null.",
      ],
      [
        "What is a data class?",
        "A class that generates methods such as equals, hashCode, copy and toString from its primary constructor properties.",
      ],
    ],
  },
  {
    title: "Data structures",
    cards: [
      ["How does a stack order its elements?", "Last in, first out."],
      [
        "What is the average lookup time of a hash map?",
        "O(1), assuming a good distribution of keys.",
      ],
    ],
  },
].map((d) => ({ ...d, cards: d.cards.map(([q, a]) => ({ ...blank, q, a })) }));
const sample = [
  ["Prompt", "Response", "Subject", "Topic"],
  ["What is a process?", "A program in execution.", "Operating systems", "Processes"],
  [
    "What is paging?",
    "Dividing virtual memory into fixed-size pages.",
    "Operating systems",
    "Memory",
  ],
];
function Importer({ save, exit }) {
  const [rows, load] = useState<string[][]>([]),
    [mapping, map] = useState([0, 1, -1, -1]),
    [name, rename] = useState(""),
    [stage, step] = useState("Choose file"),
    [error, fail] = useState("");
  function preview(r: string[][], n: string) {
    if (r.length < 2 || r[0].length < 2) {
      step("Choose file");
      fail("Include a header and at least one row with two columns.");
      return;
    }
    load(r);
    rename(n);
    map([0, 1, -1, -1]);
    fail("");
    step("File preview");
  }
  async function parse(file: File) {
    step("Reading file…");
    try {
      if (file.size > 5000000) throw Error();
      if (file.name.toLowerCase().endsWith(".xlsx")) {
        const { readSheet } = await import("read-excel-file/browser");
        const cells = await readSheet(file);
        preview(
          cells.map((row) => row.map((v) => String(v ?? ""))),
          file.name.slice(0, -5),
        );
      } else {
        const { default: Papa } = await import("papaparse");
        const result = Papa.parse<string[]>(await file.text(), { skipEmptyLines: "greedy" });
        if (result.errors.length) throw Error();
        preview(result.data, file.name.replace(/\.csv$/i, ""));
      }
    } catch {
      fail("Unable to read this file. Try a CSV or XLSX under 5 MB.");
      step("Choose file");
    }
  }
  const cards = rows
      .slice(1)
      .map((r) => ({
        ...blank,
        q: r[mapping[0]]?.trim(),
        a: r[mapping[1]]?.trim(),
        category: r[mapping[2]] || "",
        tags: r[mapping[3]] || "",
      })),
    bad = cards.findIndex((c) => !c.q || !c.a),
    used = mapping.filter((n) => n >= 0);
  return (
    <Frame title={stage} release={2} back={exit}>
      {stage === "Choose file" ? (
        <>
          <p>
            Import flashcards from CSV or Excel (.xlsx). Only the first worksheet is read, on this
            device.
          </p>
          <input
            type="file"
            accept=".csv,.xlsx"
            onChange={(e) => {
              if (e.target.files?.[0]) parse(e.target.files[0]);
            }}
          />
          <button className="secondary" onClick={() => preview(sample, "Operating systems")}>
            Try a sample spreadsheet
          </button>
        </>
      ) : stage === "File preview" ? (
        <>
          <label>
            Deck name
            <input value={name} onChange={(e) => rename(e.target.value)} />
          </label>
          <div className="panel overflow-auto">
            <table className="text-left text-sm">
              <tbody>
                {rows.slice(0, 5).map((r, i) => (
                  <tr key={i}>
                    {r.map((v, j) => (
                      <td key={j} className="p-3 border-b border-white/10 min-w-32">
                        {v}
                      </td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <p>{cards.length} rows</p>
          <button className="primary" disabled={!name.trim()} onClick={() => step("Map columns")}>
            Map columns
          </button>
          <button onClick={() => step("Choose file")}>Choose another file</button>
        </>
      ) : stage === "Map columns" ? (
        <>
          {["Question", "Answer", "Category (optional)", "Tags (optional)"].map((label, i) => (
            <label key={label}>
              {label}
              <select
                value={mapping[i]}
                onChange={(e) => map(mapping.map((n, j) => (i === j ? +e.target.value : n)))}
              >
                {i > 1 && <option value={-1}>Skip</option>}
                {rows[0].map((v, j) => (
                  <option key={j} value={j}>
                    {v || `Column ${j + 1}`}
                  </option>
                ))}
              </select>
            </label>
          ))}
          <button
            className="primary"
            onClick={() => {
              if (new Set(used).size !== used.length) return fail("Use each column only once.");
              if (bad !== -1) return fail(`Row ${bad + 2} is missing a question or answer.`);
              fail("");
              step("Confirm import");
            }}
          >
            Validate cards
          </button>
          <button
            onClick={() => {
              fail("");
              step("File preview");
            }}
          >
            Back to preview
          </button>
        </>
      ) : stage === "Confirm import" ? (
        <>
          <h3>
            {name} · {cards.length} cards validated
          </h3>
          <div className="panel stack">
            {cards[0].q}
            <hr />
            <p>{cards[0].a}</p>
          </div>
          <button
            className="primary"
            onClick={() => {
              step("Importing…");
              setTimeout(() => step("Import successful"), 650);
            }}
          >
            Import deck
          </button>
        </>
      ) : stage === "Import successful" ? (
        <>
          <p>{cards.length} cards ready for review.</p>
          <button className="primary" onClick={() => save({ title: name, cards })}>
            Open {name}
          </button>
        </>
      ) : (
        <progress className="w-full" />
      )}
      {error && (
        <p role="alert" className="negative">
          {error}
        </p>
      )}
    </Frame>
  );
}
export default function Learning({ go, visible }) {
  const [page, set] = useState("Learning"),
    [decks, update] = useState(decksSeed),
    [index, pick] = useState(0),
    [card, select] = useState(0),
    [draft, edit] = useState(blank),
    [title, rename] = useState(""),
    [queue, order] = useState<number[]>([]),
    [flip, reveal] = useState(false),
    [message, feedback] = useState(""),
    [history, log] = useState<any[]>([]),
    [date, day] = useState(new Date()),
    [site, source] = useState(""),
    [length, duration] = useState("25 min"),
    [video, watch] = useState(false),
    [filter, by] = useState("All decks");
  const deck = decks[index],
    cards = deck?.cards || [],
    all = decks.flatMap((d) => d.cards),
    due = (c) => c.due <= Date.now(),
    next = cards[queue[0]],
    records = history.filter((e) => filter === "All decks" || filter === e.title),
    pool = filter === "All decks" ? all : decks.find((d) => d.title === filter)?.cards || [];
  function nav(v) {
    set(v);
    reveal(false);
    window.scrollTo(0, 0);
  }
  function save(d) {
    pick(decks.length);
    update([...decks, d]);
    nav("Deck");
  }
  function revise(items) {
    update(decks.map((d, i) => (i === index ? { ...d, cards: items } : d)));
  }
  function review() {
    order(cards.map((_, i) => i).filter((i) => due(cards[i])));
    feedback("");
    nav("Review");
  }
  function rate(c, i) {
    const days = [0, 1, 3, 7][i],
      at = new Date(),
      due = days ? +shift(at, days) : Date.now() + 600000;
    feedback(`${c} · Next review ${days ? dateLabel(new Date(due)) : "in 10 minutes"}`);
    revise(cards.map((v, j) => (j === queue[0] ? { ...v, confidence: c, due } : v)));
    log([{ at, title: deck.title, q: next.q, confidence: c }, ...history]);
    order(queue.slice(1));
    reveal(false);
    if (queue.length === 1) nav("Review complete");
  }
  function back() {
    if (page === "Learning") go("Home");
    else
      nav(
        [
          "Review",
          "Card",
          "Delete deck",
          "Edit deck",
          "Edit card",
          "New card",
          "Review complete",
        ].includes(page)
          ? "Deck"
          : "Learning",
      );
  }
  if (page === "Import") return <Importer exit={back} save={save} />;
  const studyMode = video ? "YouTube" : "Browser",
    metrics = [
      ["Cards due", pool.filter(due).length],
      ["Mastered · Easy", pool.filter((c) => c.confidence === "Easy").length],
      ["Review days", new Set(records.map((e) => dateKey(e.at))).size],
      ["Reviews", records.length],
    ];
  return (
    <Frame title={page === "Deck" ? deck.title : page} back={back} release={2}>
      <div key={page} className="stack enter">
        {page === "Learning" || page === "Decks" ? (
          <>
            {page === "Learning" && (
              <div className="heroPanel stack">
                <span className="meta">Daily review · Sample library</span>
                <h2>{all.filter(due).length} cards due</h2>
                <p>
                  {streaks(history)[0]} day study streak · {all.length - all.filter(due).length}{" "}
                  scheduled
                </p>
                <Progress value={(1 - all.filter(due).length / (all.length || 1)) * 100} />
                <button
                  className="primary"
                  disabled={!all.some(due)}
                  onClick={() => {
                    const i = decks.findIndex((d) => d.cards.some(due));
                    pick(i);
                    order(decks[i].cards.flatMap((c, j) => (due(c) ? [j] : [])));
                    feedback("");
                    nav("Review");
                  }}
                >
                  Quick study <Arrow />
                </button>
              </div>
            )}
            <div className="between">
              <h2>Study sets</h2>
              <button
                className="tone row"
                onClick={() => {
                  rename("");
                  nav("New deck");
                }}
              >
                <Plus size={18} />
                New deck
              </button>
            </div>
            {!decks.length && <p>Create a deck or import a spreadsheet to begin.</p>}
            {decks.map((d, i) => (
              <button
                key={i}
                className="panel stack"
                onClick={() => {
                  pick(i);
                  nav("Deck");
                }}
              >
                <div className="between">
                  <h3>{d.title}</h3>
                  <ChevronRight />
                </div>
                <p>
                  {d.cards.length} cards · {d.cards.filter(due).length} due
                </p>
                <Progress
                  value={(100 * d.cards.filter((c) => !due(c)).length) / (d.cards.length || 1)}
                />
              </button>
            ))}
            <div className="panel">
              {["Import", "Progress", "Browser", "YouTube"].map((v, i) => (
                <LinkRow
                  title={
                    ["Import cards", "Learning analytics", "Browser study", "YouTube study"][i]
                  }
                  icon={[FileUp, ChartNoAxesColumn, Globe, MonitorPlay][i]}
                  key={v}
                  onClick={() => {
                    watch(i === 3);
                    source("");
                    by("All decks");
                    nav(v);
                  }}
                />
              ))}
            </div>
            {!!history.length && (
              <>
                <h3>Recently reviewed</h3>
                {history.slice(0, 3).map((r, i) => (
                  <p key={i}>
                    {r.q} · {r.confidence}
                  </p>
                ))}
              </>
            )}
          </>
        ) : page === "New deck" || page === "Edit deck" ? (
          <>
            <label>
              Deck name
              <input value={title} onChange={(e) => rename(e.target.value)} />
            </label>
            <button
              className="primary"
              disabled={!title.trim()}
              onClick={() => {
                if (page === "New deck") save({ title, cards: [] });
                else {
                  update(decks.map((d) => (d === deck ? { ...d, title } : d)));
                  nav("Deck");
                }
              }}
            >
              Save deck
            </button>
          </>
        ) : page === "Deck" ? (
          <>
            <button className="primary" disabled={!cards.some(due)} onClick={review}>
              Review {cards.filter(due).length} due
            </button>
            <div className="chips">
              <button
                onClick={() => {
                  edit(blank);
                  nav("New card");
                }}
              >
                Add card
              </button>
              <button
                onClick={() => {
                  rename(deck.title);
                  nav("Edit deck");
                }}
              >
                Rename
              </button>
              <button
                onClick={() => {
                  by(deck.title);
                  nav("Progress");
                }}
              >
                Progress
              </button>
              <button className="negative" onClick={() => nav("Delete deck")}>
                Delete
              </button>
            </div>
            {!cards.length && <p>Add a question to start your deck.</p>}
            {cards.map((c, i) => (
              <button
                key={i}
                className="panel"
                onClick={() => {
                  select(i);
                  nav("Card");
                }}
              >
                {c.q}
                <p className="mt-2 text-sm">
                  {due(c) ? "Due now" : dateLabel(new Date(c.due))} · {c.category || deck.title}{" "}
                  {c.tags}
                </p>
              </button>
            ))}
          </>
        ) : page === "Delete deck" ? (
          <>
            <p>
              Remove {deck.title} and all {cards.length} cards?
            </p>
            <button
              className="primary"
              onClick={() => {
                update(decks.filter((d) => d !== deck));
                nav("Learning");
              }}
            >
              Confirm deletion
            </button>
          </>
        ) : page === "New card" || page === "Edit card" ? (
          <>
            {["q", "a", "category", "tags"].map((key, i) => (
              <label key={key}>
                {["Question", "Answer", "Category", "Tags"][i]}
                <textarea
                  rows={i < 2 ? 3 : 1}
                  value={draft[key]}
                  onChange={(e) => edit({ ...draft, [key]: e.target.value })}
                />
              </label>
            ))}
            <button
              className="primary"
              disabled={!draft.q.trim() || !draft.a.trim()}
              onClick={() => {
                revise(
                  page === "New card"
                    ? [...cards, draft]
                    : cards.map((c, i) => (i === card ? draft : c)),
                );
                nav("Deck");
              }}
            >
              Save card
            </button>
          </>
        ) : page === "Card" || page === "Review" ? (
          <>
            <div className="between">
              <h3>{deck.title}</h3>
              <small>
                {page === "Card" ? `${card + 1} / ${cards.length}` : `${queue.length} left`}
              </small>
            </div>
            {page === "Review" && <Progress value={100 * (1 - queue.length / cards.length)} />}
            <button
              className="heroPanel stack min-h-72 justify-center"
              onClick={() => reveal(!flip)}
            >
              <span className="meta">{flip ? "Answer" : "Question"}</span>
              <h2 key={String(flip)} className="turn !text-2xl whitespace-pre-wrap">
                {(page === "Card" ? cards[card] : next)[flip ? "a" : "q"]}
              </h2>
              <small>{flip ? "Show question" : "Reveal answer"}</small>
            </button>
            {page === "Card" ? (
              <div className="between">
                <button
                  disabled={!card}
                  onClick={() => {
                    select(card - 1);
                    reveal(false);
                  }}
                >
                  Previous
                </button>
                <button
                  className="secondary"
                  onClick={() => {
                    edit(cards[card]);
                    nav("Edit card");
                  }}
                >
                  Edit card
                </button>
                <button
                  disabled={card === cards.length - 1}
                  onClick={() => {
                    select(card + 1);
                    reveal(false);
                  }}
                >
                  Next
                </button>
              </div>
            ) : (
              <>
                {flip && (
                  <div className="pair">
                    {["Again", "Hard", "Good", "Easy"].map((v, i) => (
                      <button className="secondary" key={v} onClick={() => rate(v, i)}>
                        {v} · {["10m", "1d", "3d", "7d"][i]}
                      </button>
                    ))}
                  </div>
                )}
                <p aria-live="polite">{message}</p>
              </>
            )}
          </>
        ) : page === "Review complete" ? (
          <>
            <Check className="tone" size={56} />
            <p>{message}</p>
            <button
              className="primary"
              onClick={() => {
                by(deck.title);
                nav("Progress");
              }}
            >
              Learning analytics
            </button>
            <button onClick={back}>Return to deck</button>
          </>
        ) : page === "Progress" ? (
          <>
            <Chips items={["All decks", ...decks.map((d) => d.title)]} value={filter} set={by} />
            <div className="pair">
              {metrics.map(([k, v]) => (
                <div key={k} className="panel">
                  <small>{k}</small>
                  <h2 className="tile">{v}</h2>
                </div>
              ))}
            </div>
            <h3>Review consistency</h3>
            <Calendar
              date={date}
              set={day}
              mark={(d) => records.some((r) => dateKey(r.at) === dateKey(d))}
            />
            <h3>Retention · Good or Easy</h3>
            {[0, 1].map((i) => {
              const range = records.filter(
                (r) => r.at >= shift(new Date(), -6 - 7 * i) && r.at < shift(new Date(), 1 - 7 * i),
              );
              return (
                <p key={i}>
                  {i ? "Previous 7 days" : "Last 7 days"} ·{" "}
                  {range.length
                    ? Math.round(
                        (100 *
                          range.filter((r) => ["Good", "Easy"].includes(r.confidence)).length) /
                          range.length,
                      ) + "%"
                    : "No reviews"}
                </p>
              );
            })}
            <h3>Review history · {dateLabel(date)}</h3>
            {records
              .filter((r) => dateKey(r.at) === dateKey(date))
              .map((r, i) => (
                <div key={i} className="panel">
                  {r.q}
                  <p>
                    {clock(r.at)} · {r.confidence}
                  </p>
                </div>
              ))}
          </>
        ) : page === "Study complete" ? (
          <>
            <p>
              {site} · {length} planned. No external activity was tracked.
            </p>
            <button className="primary" onClick={back}>
              Finish
            </button>
          </>
        ) : page === "Studying" ? (
          <>
            <div className="heroPanel stack">
              <MonitorPlay size={48} />
              <span className="meta">
                {studyMode} · {length} plan
              </span>
              <h2>{site}</h2>
              <p>Only your chosen resource is shown in this preview.</p>
            </div>
            <button className="secondary" onClick={() => nav("Distraction paused")}>
              Preview distraction
            </button>
            <button className="primary" onClick={() => nav("Study complete")}>
              End study
            </button>
          </>
        ) : page === "Distraction paused" ? (
          <>
            <p>Outside your study plan. Return to {site}?</p>
            <button className="primary" onClick={() => nav("Studying")}>
              Return to study
            </button>
          </>
        ) : (
          <>
            <p>
              Choose one {video ? "video" : "website"} to study. This is a session preview, not a
              browser restriction or embedded player.
            </p>
            <Chips
              items={
                video
                  ? ["Kotlin coroutines explained", "How indexes work"]
                  : ["kotlinlang.org", "developer.android.com"]
              }
              value={site}
              set={source}
            />
            <input
              value={site}
              onChange={(e) => source(e.target.value)}
              placeholder={video ? "Video title or link" : "Website"}
            />
            <Tabs items={["25 min", "40 min", "55 min"]} value={length} set={duration} />
            <button className="primary" disabled={!site.trim()} onClick={() => nav("Studying")}>
              Start study preview
            </button>
          </>
        )}
      </div>
    </Frame>
  );
}
function Arrow() {
  return <ChevronRight size={18} />;
}
