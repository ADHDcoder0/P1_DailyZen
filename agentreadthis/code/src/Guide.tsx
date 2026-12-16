import { JournalCard } from "./Journal";
import { Chips, Choice } from "./kit";
import { useState } from "react";
import { pages, references, tokens, releases } from "./guide";
import { ReflectionCard, Progress, Tabs, MoodSelector, CircularFocusTimer } from "./ui";
import { reflections } from "./data";
const flows = [
  ["First-time setup", "Personalize → Goals → Permissions → Home", "Welcome"],
  ["Daily productivity", "Habits → To-do → Focus → Complete", "Home"],
  ["Journal", "New entry → Save → Detail → History", "Journal"],
  ["Daily rating", "Mood check-in → Rating history", "Home"],
  ["Insights", "Week → Month → Heatmap → Day", "Analytics"],
  ["Blocklist", "Apps → Schedule → Usage access → Interruption", "Blocklist"],
  ["Learning", "Study set → Review → Confidence → Progress", "Learning"],
  ["Import", "Import cards → Preview → Map → Validate → Add", "Learning"],
  ["Study group", "Discover → Join → Live study → Chat", "Social"],
  ["Invitation", "Study room → Invite → Generate → Preview", "Social"],
  ["Managed mode", "Eligibility → Setup → Policies", "Advanced Focus"],
];
export default function Guide({ board, setBoard, go, mood }) {
  const [value, set] = useState(4);
  const [state, change] = useState("Default");
  const release = releases[board - 4];
  return (
    <div className="stack">
      <h1>Design guide</h1>
      <select aria-label="Guide page" value={board} onChange={(e) => setBoard(+e.target.value)}>
        {pages.map((p, i) => (
          <option value={i} key={p}>
            {String(i).padStart(2, "0")} — {p}
          </option>
        ))}
      </select>
      {board === 0 ? (
        <>
          <img className="rounded-3xl" src="/coast.webp" />
          <h2>DailyZen · Find your rhythm.</h2>
          <p>Focus with intention. Reflect with honesty. Understand your growth.</p>
          <p>
            The coast sets a calm tone, while consistent controls connect three different spaces: an
            immersive timer, an editorial journal and a structured view of personal patterns. Glass
            is reserved for controls that float above content.
          </p>
          <button className="primary" onClick={() => go("Welcome")}>
            View onboarding
          </button>
          {releases.map(([r, ...features], i) => (
            <button className="panel" key={r} onClick={() => setBoard(i + 4)}>
              <h3>
                R{i + 1} · {r}
              </h3>
              <p>{features.join(" · ")}</p>
            </button>
          ))}
        </>
      ) : board === 1 ? (
        [
          ...references,
          [
            "Journal card study",
            "Two columns of square covers on mobile. Day and month lead; overlapping colour fields carry the title. Mood stays secondary, and the full text lives in the reader.",
          ],
        ].map(([title, note], i) => (
          <section key={title} className="panel stack">
            <h2>
              0{i + 1} · {title}
            </h2>
            <img
              className="max-h-[640px] object-contain"
              src={i === 5 ? "/journal-reference.png" : `/ref${i + 1}.png`}
              alt={title}
            />
            <p>{note}</p>
          </section>
        ))
      ) : board === 2 ? (
        <>
          <div className="pair">
            {Object.entries(tokens).map(([k, v]) => (
              <div key={k}>
                <div style={{ background: v }} className="panel h-16" />
                {k}
                <p>{v}</p>
              </div>
            ))}
          </div>
          <h2>DM Sans · 400–700</h2>
          <p>
            Display 48 / Mobile 32 · Section 23 · Card 19 · Body 16 · Supporting 14 · Metadata 12 ·
            Timer 76 tabular
          </p>
          <h3>Spacing & radius</h3>
          <p>
            8 px grid · 8, 16, 24, 32, 40, 48 px with 4 px optical adjustments. Controls 12 · Cards
            20 · Sheets 28 · Navigation pill.
          </p>
          <div className="panel">Opaque card · 1px outline</div>
          <div className="glass rounded-3xl p-5">Floating glass · 28px blur · soft elevation</div>
          <h3>Motion</h3>
          <p>
            Press 125 ms · Quick 180 ms · Select 240 ms · Expand 300 ms · Navigate 350 ms · Chart
            600 ms · Ambient 12 s
          </p>
        </>
      ) : board === 3 ? (
        <>
          <h2>JournalCard · Cover / Mood</h2>
          <div className="pair">
            {[0, 1].map((i) => (
              <JournalCard
                key={i}
                item={{
                  at: new Date(),
                  title: i ? "A Small Win" : "Finding Focus",
                  mood: i ? 5 : 4,
                  kind: "Journal",
                }}
                index={i}
                open={() => go("Journal")}
              />
            ))}
          </div>
          <h2>Primary button · States</h2>
          <Chips
            items={["Default", "Active", "Selected", "Disabled", "Loading", "Completed", "Error"]}
            value={state}
            set={change}
          />
          <button
            className={state === "Error" ? "secondary negative" : "primary"}
            disabled={["Loading", "Disabled"].includes(state)}
            onClick={() => change(state === "Completed" ? "Default" : "Completed")}
          >
            {state === "Loading"
              ? "Saving…"
              : state === "Completed"
                ? "Saved"
                : state === "Error"
                  ? "Retry"
                  : state === "Selected"
                    ? "Selected"
                    : state === "Active"
                      ? "Continue"
                      : "Save"}
          </button>
          <h2>ReflectionCard</h2>
          <div className="pair">
            {reflections.map((r, i) => (
              <ReflectionCard key={r} evening={!!i} done={!i} onClick={() => go(r)} />
            ))}
          </div>
          <h2>MoodSelector · GradientProgressBar</h2>
          <MoodSelector value={value} set={set} />
          <Progress value={value * 20} />
          <h2>CircularFocusTimer</h2>
          <CircularFocusTimer seconds={1020} total={1500} label="Focusing" />
          {releases.map(([r, start], i) => (
            <button className="panel" key={r} onClick={() => go(start)}>
              <h3>{r}</h3>
              <p>
                {
                  [
                    "HabitRow · TaskRow · Calendar · Metric · ActivityHeatmap",
                    "Deck · Card · Confidence · Column mapping",
                    "Group · QRInvite · Attendance · Chat bubble",
                    "Access · Schedule · Policy · Permission",
                  ][i]
                }
              </p>
            </button>
          ))}
        </>
      ) : release ? (
        <>
          <h2>{pages[board]}</h2>
          <p>
            {
              [
                "Daily planning, reflection and focus. Switch off sample activity in Profile for an empty day.",
                "Review flashcards or import CSV and Excel. Browser and video study are previews.",
                "Simulated identities, attendance, chat and invitations. No real-time service.",
                "Research only. Administrator access and technical feasibility are unverified.",
              ][board - 4]
            }
          </p>
          {board === 4 ? (
            release.slice(1).map((t) => (
              <button className="panel" key={t} onClick={() => go(t)}>
                {t}
              </button>
            ))
          ) : (
            <>
              <div className="panel stack">
                {release.slice(1).map((t) => (
                  <h3 key={t}>{t}</h3>
                ))}
              </div>
              <button className="primary" onClick={() => go(release[1])}>
                Open {release[0]}
              </button>
            </>
          )}
        </>
      ) : board === 9 ? (
        <>
          <h2>Android handoff</h2>
          {[
            [
              "Layout",
              "393 × 852 dp reference. Scaffold with system bar insets, 16 dp gutters and 8 dp rhythm. LazyColumn for feeds; reserve navigation clearance and apply IME padding to editors.",
            ],
            [
              "Navigation",
              "Home, Analytics, Focus, Journal, Settings. Secondary flows open from Profile, Home or Settings. ModalBottomSheet for confirmation and contextual choices.",
            ],
            [
              "Journal / Cover",
              "LazyVerticalGrid, two equal cells on phones. Draw layered cubic paths on Canvas with a stable per-entry palette. Limit titles to two lines. Preserve line breaks in detail.",
            ],
            [
              "Focus / Timer",
              "Persist a monotonic deadline in the ViewModel. Compute remaining seconds on resume. Animate the ring sweep, not the numeral width.",
            ],
            [
              "Analytics / Activity",
              "Each cell maps to a local calendar date. Months use seven columns; annual view scrolls horizontally. Hide correlations below 14 varied pairs.",
            ],
            [
              "Learning / Review",
              "Confidence preview schedules 10 minutes, 1, 3 or 7 days. Import requires two distinct populated columns. Prototype data resets on reload.",
            ],
            [
              "Accessibility",
              "Use 48 dp touch regions, content descriptions and scalable text. Respect reduced motion. Use explicit states alongside colour.",
            ],
            [
              "Integrations",
              "Do not infer permissions. Group, identity, calendar and device controls are simulations. Confirm managed provisioning support before implementation.",
            ],
          ].map(([t, n]) => (
            <div className="panel" key={t}>
              <h3>{t}</h3>
              <p>{n}</p>
            </div>
          ))}
        </>
      ) : (
        flows.map(([name, path, start]) => (
          <button key={name} className="panel" onClick={() => go(start)}>
            <h3>{name}</h3>
            <p>{path}</p>
          </button>
        ))
      )}
      <button
        className="secondary"
        onClick={() => {
          setBoard((board + 1) % pages.length);
          window.scrollTo(0, 0);
        }}
      >
        Next · {pages[(board + 1) % pages.length]}
      </button>
    </div>
  );
}
