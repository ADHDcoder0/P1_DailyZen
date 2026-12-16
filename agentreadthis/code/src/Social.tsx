import { useState } from "react";
import { QRCodeSVG } from "qrcode.react";
import {
  Users,
  UserRound,
  BookOpen,
  CalendarDays,
  ScanLine,
  QrCode,
  Settings,
  MessageCircle,
  Radio,
  ClipboardCheck,
  Plus,
  Send,
  Sticker,
  Heart,
  Leaf,
  Sun,
  Star,
  Shield,
  ChevronRight,
} from "lucide-react";
import { Frame, LinkRow, Choice, Calendar, Chips } from "./kit";
import { dateKey, dateLabel, clock, Tabs, Progress } from "./ui";
const stickers = [Heart, Leaf, Sun, Star];
const groupsSeed = ["Kotlin Study Circle", "Quiet Reading Room", "Database Club"].map(
  (title, i) => ({
    title,
    about: [
      "Weeknight practice, one Kotlin concept at a time.",
      "Read together for 25 quiet minutes.",
      "Work through query plans and database design.",
    ][i],
    people: [
      ["Maya", "Sam", "Iris"],
      ["Ellis", "Avery"],
      ["Jo", "Mina", "Kai", "Theo"],
    ][i],
    joined: false,
    posts: i
      ? []
      : [
          { author: "Maya", text: "I’m reviewing coroutines today. Anyone joining?", icon: -1 },
          { author: "Sam", text: "I have 25 minutes. Let’s start.", icon: -1 },
        ],
    live: false,
    sessions: [] as Date[],
    events: [] as { title: string; at: Date }[],
    muted: false,
    private: false,
  }),
);
export default function Social({ go, name, setName, visible }) {
  const [page, set] = useState("Social"),
    [groups, update] = useState(groupsSeed),
    [index, pick] = useState(0),
    [account, login] = useState(false),
    [email, type] = useState(""),
    [bio, write] = useState("Kotlin learner · Morning reader"),
    [privacy, share] = useState(true),
    [message, compose] = useState(""),
    [picker, toggle] = useState(false),
    [label, rename] = useState(""),
    [about, describe] = useState(""),
    [code, scan] = useState(""),
    [day, select] = useState(new Date()),
    [time, schedule] = useState("18:00"),
    [sync, connect] = useState(false),
    [person, member] = useState(""),
    [session, view] = useState<Date>(),
    [event, open] = useState<any>(),
    [error, fail] = useState("");
  const group = groups[index],
    people = [...group.people, ...(group.joined ? [name] : [])],
    invite = "ZEN-" + (4120 + index),
    actions = [
      "Members",
      "Invite",
      "Live study",
      "Attendance",
      "Chat",
      "Calendar",
      "Group settings",
    ],
    dates = group.events.filter((e) => dateKey(e.at) === dateKey(day));
  function edit(patch) {
    update(groups.map((g, i) => (i === index ? { ...g, ...patch } : g)));
  }
  function nav(v) {
    fail("");
    set(v);
    window.scrollTo(0, 0);
  }
  function back() {
    if (page === "Social") go("Home");
    else if (
      actions.includes(page) ||
      ["Leave group", "Session complete", "Group joined"].includes(page)
    )
      nav("Group");
    else if (["Session attendance", "Member attendance"].includes(page)) nav("Attendance");
    else if (["Schedule", "Event", "Calendar access", "Sync failed"].includes(page))
      nav("Calendar");
    else if (["Group", "Create group", "Group details"].includes(page)) nav("Discover");
    else if (
      ["Sign up", "Login", "Privacy", "Edit profile", "Forgot password", "Verification"].includes(
        page,
      )
    )
      nav("Account");
    else if (page === "Chat settings") nav("Chat");
    else nav("Social");
  }
  function send(icon = -1) {
    if (!message.trim() && icon === -1) return;
    edit({ posts: [...group.posts, { author: name, text: message.trim(), icon }] });
    compose("");
    toggle(false);
  }
  function join() {
    edit({ joined: true });
    nav("Group joined");
  }
  function discover(g, i) {
    return (
      <LinkRow
        key={i}
        icon={BookOpen}
        title={g.title}
        detail={`${g.people.length + Number(g.joined)} members · ${g.joined ? "Joined" : "Open group"}`}
        onClick={() => {
          pick(i);
          nav(g.joined ? "Group" : "Group details");
        }}
      />
    );
  }
  const groupCard = (
    <div className="heroPanel stack">
      <span className="meta">Study group</span>
      <h2>{group.title}</h2>
      <p>{group.about}</p>
      <div className="row">
        {people.map((n, i) => (
          <span className="glyph !rounded-full" key={i}>
            {n[0]}
          </span>
        ))}
      </div>
    </div>
  );
  const editName = (
    <>
      <label>
        Group name
        <input value={label} onChange={(e) => rename(e.target.value)} />
      </label>
      <label>
        Purpose
        <textarea value={about} onChange={(e) => describe(e.target.value)} />
      </label>
    </>
  );
  const status = (
    <div className="panel">
      {people.map((p, i) => (
        <div className="between py-3" key={i}>
          <div className="row">
            <span className="glyph !rounded-full">{p[0]}</span>
            {p}
          </div>
          <small>
            {i === 0 ? "Reading · 12 min" : p === name && group.live ? "Focusing now" : "Away"}
          </small>
        </div>
      ))}
    </div>
  );
  return (
    <Frame release={3} title={page === "Group" ? "Study room" : page} back={back}>
      <small>Simulation · No real accounts, messages or calendar access.</small>
      <div className="stack enter" key={page}>
        {page === "Social" ? (
          <>
            <button className="heroPanel between text-left" onClick={() => nav("Account")}>
              <div className="row">
                <UserRound size={32} />
                <div>
                  <h2>{name}</h2>
                  <p>{account ? bio : "Preview profile · Sign up or log in"}</p>
                </div>
              </div>
              <ChevronRight />
            </button>
            <div className="panel">
              <LinkRow
                icon={Users}
                title="Discover groups"
                detail="Find a shared study routine"
                onClick={() => nav("Discover")}
              />
              <LinkRow
                icon={ScanLine}
                title="Scan invitation"
                onClick={() => {
                  scan("");
                  nav("Scan invitation");
                }}
              />
            </div>
            <h3>Your study groups</h3>
            {groups.some((g) => g.joined) ? (
              groups.map((g, i) => g.joined && discover(g, i))
            ) : (
              <p>Join or create your first study room.</p>
            )}
          </>
        ) : page === "Account" ? (
          <>
            <div className="panel stack">
              <h2>{name}</h2>
              <p>{bio}</p>
              {!account ? (
                <div className="pair">
                  <button className="secondary" onClick={() => nav("Login")}>
                    Login
                  </button>
                  <button className="primary" onClick={() => nav("Sign up")}>
                    Sign up
                  </button>
                </div>
              ) : (
                <button className="secondary" onClick={() => login(false)}>
                  Sign out
                </button>
              )}
            </div>
            <LinkRow icon={UserRound} title="Edit profile" onClick={() => nav("Edit profile")} />
            <LinkRow icon={Shield} title="Privacy" onClick={() => nav("Privacy")} />
          </>
        ) : page === "Privacy" ? (
          <>
            <Choice
              on={privacy}
              label="Share focus status with groups"
              change={() => share(!privacy)}
            />
            <p>Journal entries and ratings stay private.</p>
          </>
        ) : page === "Edit profile" ? (
          <>
            <label>
              Display name
              <input maxLength={16} value={name} onChange={(e) => setName(e.target.value)} />
            </label>
            <label>
              About me
              <textarea value={bio} onChange={(e) => write(e.target.value)} />
            </label>
            <button className="primary" disabled={!name.trim()} onClick={back}>
              Save profile
            </button>
          </>
        ) : ["Login", "Forgot password", "Sign up"].includes(page) ? (
          <>
            <p>Use the demo address. No real credentials are needed.</p>
            <label>
              Email
              <input
                type="email"
                placeholder="alex@example.com"
                value={email}
                onChange={(e) => type(e.target.value)}
              />
            </label>
            <button className="tone" onClick={() => type("alex@example.com")}>
              Use demo address
            </button>
            {page !== "Forgot password" && (
              <label>
                Password
                <input type="password" readOnly value="demo-only" />
              </label>
            )}
            <button
              className="primary"
              disabled={!email.includes("@")}
              onClick={() => {
                if (page === "Forgot password") nav("Reset requested");
                else if (page === "Login") {
                  login(true);
                  nav("Account");
                } else {
                  scan("");
                  nav("Verification");
                }
              }}
            >
              {page === "Forgot password" ? "Preview reset email" : "Continue"}
            </button>
            {page === "Login" && (
              <button onClick={() => nav("Forgot password")}>Forgot password?</button>
            )}
          </>
        ) : page === "Reset requested" ? (
          <>
            <p>A reset link would be sent to {email}.</p>
            <button className="primary" onClick={() => nav("Login")}>
              Return to login
            </button>
          </>
        ) : page === "Verification" ? (
          <>
            <p>Demo verification code for {email}: 246810</p>
            <input
              placeholder="Six digits"
              inputMode="numeric"
              value={code}
              onChange={(e) => scan(e.target.value)}
            />
            <button
              className="primary"
              onClick={() => {
                if (code !== "246810") return fail("Incorrect code. Try 246810.");
                login(true);
                nav("Edit profile");
              }}
            >
              Verify & create profile
            </button>
          </>
        ) : page === "Discover" ? (
          <>
            <button
              className="primary"
              onClick={() => {
                rename("");
                describe("");
                nav("Create group");
              }}
            >
              <Plus />
              Create group
            </button>
            {groups.map(discover)}
          </>
        ) : page === "Create group" ? (
          <>
            {editName}
            <button
              className="primary"
              disabled={!label.trim()}
              onClick={() => {
                update([
                  ...groups,
                  { ...groupsSeed[1], title: label, about, joined: true, people: [] },
                ]);
                pick(groups.length);
                nav("Group");
              }}
            >
              Create room
            </button>
          </>
        ) : page === "Group details" || page === "Invitation preview" ? (
          <>
            {groupCard}
            <button className="primary" onClick={() => (group.joined ? nav("Group") : join())}>
              {group.joined ? "Open group" : "Join group"}
            </button>
          </>
        ) : page === "Group joined" ? (
          <>
            {groupCard}
            <button className="primary" onClick={() => nav("Group")}>
              Enter study room
            </button>
          </>
        ) : page === "Group" ? (
          <>
            {groupCard}
            <div className="panel">
              {actions.map((t, i) => (
                <LinkRow
                  title={t}
                  key={t}
                  icon={
                    [Users, QrCode, Radio, ClipboardCheck, MessageCircle, CalendarDays, Settings][i]
                  }
                  onClick={() => {
                    rename(group.title);
                    describe(group.about);
                    nav(t);
                  }}
                />
              ))}
            </div>
          </>
        ) : page === "Group settings" ? (
          <>
            {editName}
            <button
              disabled={!label.trim()}
              className="primary"
              onClick={() => {
                edit({ title: label, about });
                back();
              }}
            >
              Save changes
            </button>
            <button className="negative" onClick={() => nav("Leave group")}>
              Leave group
            </button>
          </>
        ) : page === "Leave group" ? (
          <>
            <p>Leave {group.title}? You can join again from Discover.</p>
            <button
              className="primary"
              onClick={() => {
                edit({ joined: false, live: false });
                nav("Discover");
              }}
            >
              Confirm leave
            </button>
          </>
        ) : page === "Invite" ? (
          <>
            <h3>{group.title}</h3>
            <button className="primary" onClick={() => nav("QR invitation")}>
              Generate invitation
            </button>
          </>
        ) : page === "QR invitation" ? (
          <>
            <div className="panel stack items-center">
              <QRCodeSVG value={invite} size={200} marginSize={4} />
              <h2>{invite}</h2>
              <p>{group.title} · Demo code only</p>
            </div>
            <button className="primary" onClick={() => nav("Invitation preview")}>
              Preview invitation
            </button>
          </>
        ) : page === "Scan invitation" ? (
          <>
            <div className="heroPanel stack items-center">
              <ScanLine size={100} />
              <small>Simulated scan · no camera access</small>
            </div>
            <input
              placeholder="Enter invite code"
              value={code}
              onChange={(e) => scan(e.target.value)}
            />
            <Chips
              items={["Valid", "Invalid", "Expired"]}
              value={""}
              set={(v) => scan(v === "Valid" ? "ZEN-4120" : v)}
            />
            <button
              className="primary"
              onClick={() => {
                const i = groups.findIndex((_, i) => code === "ZEN-" + (4120 + i));
                if (i < 0)
                  return fail(
                    code === "Expired"
                      ? "Invitation expired. Ask for a new code."
                      : "Invalid invitation. Check the code.",
                  );
                pick(i);
                nav("Invitation preview");
              }}
            >
              Validate invitation
            </button>
          </>
        ) : page === "Members" ? (
          status
        ) : page === "Live study" ? (
          <>
            {status}
            <p>{privacy ? "Status visible to members" : "Your status is private"}</p>
            <button
              className="primary"
              onClick={() => {
                if (group.live) {
                  edit({ live: false, sessions: [new Date(), ...group.sessions] });
                  nav("Session complete");
                } else edit({ live: true });
              }}
            >
              {group.live ? "End group study" : "Start group study"}
            </button>
            <button className="secondary" onClick={() => nav("Chat")}>
              Group chat
            </button>
          </>
        ) : page === "Session complete" ? (
          <>
            <p>Attendance added for {name}.</p>
            <button className="primary" onClick={() => nav("Attendance")}>
              View attendance
            </button>
          </>
        ) : page === "Attendance" ? (
          <>
            <h3>{group.sessions.length} completed sessions</h3>
            {group.sessions.map((d, i) => (
              <LinkRow
                key={i}
                icon={ClipboardCheck}
                title={dateLabel(d)}
                detail={clock(d)}
                onClick={() => {
                  view(d);
                  nav("Session attendance");
                }}
              />
            ))}
            <h3>Members</h3>
            {people.map((p, i) => (
              <LinkRow
                key={i}
                title={p}
                icon={UserRound}
                detail={`${p === name ? group.sessions.length : 0} attended`}
                onClick={() => {
                  member(p);
                  nav("Member attendance");
                }}
              />
            ))}
          </>
        ) : page === "Session attendance" ? (
          <>
            <h3>{session && dateLabel(session)}</h3>
            <p>{name} · Attended</p>
          </>
        ) : page === "Member attendance" ? (
          <>
            <h3>{person}</h3>
            {person === name && group.sessions.length ? (
              group.sessions.map((d, i) => (
                <p key={i}>
                  {dateLabel(d)} · {clock(d)}
                </p>
              ))
            ) : (
              <p>No attendance recorded.</p>
            )}
          </>
        ) : page === "Chat" ? (
          <>
            <div className="between">
              <h3>{group.title}</h3>
              <button aria-label="Chat settings" onClick={() => nav("Chat settings")}>
                <Settings />
              </button>
            </div>
            <div className="stack min-h-52">
              {!group.posts.length && <p>Write the first message.</p>}
              {group.posts.map(({ author, text, icon }, i) => {
                const Icon = stickers[icon];
                return (
                  <div
                    key={i}
                    className={
                      "enter panel max-w-[85%] " +
                      (author === name ? "self-end !bg-indigo-950" : "self-start")
                    }
                  >
                    <small className="tone">{author}</small>
                    <div>{text}</div>
                    {Icon && <Icon size={48} className="tone mt-2" />}
                  </div>
                );
              })}
            </div>
            {picker && (
              <div className="row">
                {stickers.map((Icon, i) => (
                  <button
                    className="circle"
                    aria-label={["Heart", "Leaf", "Sun", "Star"][i]}
                    onClick={() => send(i)}
                    key={i}
                  >
                    <Icon />
                  </button>
                ))}
              </div>
            )}
            <form
              className="row"
              onSubmit={(e) => {
                e.preventDefault();
                send();
              }}
            >
              <button type="button" aria-label="Stickers" onClick={() => toggle(!picker)}>
                <Sticker />
              </button>
              <input
                className="flex-1"
                placeholder="Message"
                value={message}
                onChange={(e) => compose(e.target.value)}
              />
              <button type="submit" disabled={!message.trim()} aria-label="Send">
                <Send />
              </button>
            </form>
            {group.live && (
              <button className="secondary" onClick={() => nav("Live study")}>
                Return to live study
              </button>
            )}
          </>
        ) : page === "Chat settings" ? (
          <Choice
            label="Mute chat alerts"
            on={group.muted}
            change={() => edit({ muted: !group.muted })}
          />
        ) : page === "Calendar" ? (
          <>
            <Calendar
              date={day}
              set={select}
              allowFuture
              mark={(d) => group.events.some((e) => dateKey(d) === dateKey(e.at))}
            />
            {dates.map((e, i) => (
              <LinkRow
                key={i}
                icon={CalendarDays}
                title={e.title}
                detail={clock(e.at)}
                onClick={() => {
                  open(e);
                  nav("Event");
                }}
              />
            ))}
            <button
              className="primary"
              onClick={() => {
                rename("Group review");
                nav("Schedule");
              }}
            >
              Schedule study
            </button>
            <button onClick={() => nav("Calendar access")}>
              {sync ? "Synced · Manage connection" : "Connect calendar"}
            </button>
          </>
        ) : page === "Schedule" ? (
          <>
            <p>{dateLabel(day)}</p>
            <input value={label} onChange={(e) => rename(e.target.value)} />
            <input type="time" value={time} onChange={(e) => schedule(e.target.value)} />
            <button
              className="primary"
              disabled={!time || !label.trim()}
              onClick={() => {
                edit({
                  events: [
                    ...group.events,
                    { title: label, at: new Date(dateKey(day) + "T" + time) },
                  ],
                });
                back();
              }}
            >
              Add event
            </button>
          </>
        ) : page === "Event" ? (
          <>
            <h2>{event.title}</h2>
            <p>
              {dateLabel(event.at)} · {clock(event.at)} · {group.title}
            </p>
          </>
        ) : page === "Calendar access" ? (
          <>
            <p>Calendar permission is needed to copy group events. No events will be sent.</p>
            <button
              className="primary"
              onClick={() => {
                connect(!sync);
                back();
              }}
            >
              {sync ? "Disconnect" : "Simulate permission and sync"}
            </button>
            <button
              onClick={() => {
                connect(false);
                nav("Sync failed");
              }}
            >
              Simulate denied access
            </button>
          </>
        ) : (
          <>
            <p>Calendar access unavailable. Events remain in DailyZen.</p>
            <button className="primary" onClick={() => nav("Calendar access")}>
              Retry
            </button>
          </>
        )}
        {error && (
          <p role="alert" className="negative">
            {error}
          </p>
        )}
      </div>
    </Frame>
  );
}
