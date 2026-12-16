import { useState } from "react";
import {
  ShieldCheck,
  ShieldAlert,
  Smartphone,
  Bell,
  Plug,
  CalendarClock,
  LockKeyhole,
} from "lucide-react";
import { Frame, LinkRow, Choice, Chips } from "./kit";
import { Progress, Tabs } from "./ui";
export function Access({ advanced, go, blocked, setBlocked }) {
  const home = advanced ? "Advanced Focus" : "Blocklist";
  const [page, set] = useState(home),
    [apps, pick] = useState<string[]>([]),
    [start, from] = useState("09:00"),
    [end, until] = useState("17:00"),
    [when, plan] = useState("Focus only"),
    [managed, manage] = useState(false),
    [policy, enforce] = useState("Best effort"),
    [cats, restrict] = useState(["Games"]),
    [sites, write] = useState(""),
    [allowed, allow] = useState(["Calls", "Calendar"]),
    [quiet, mute] = useState(false),
    [integration, connect] = useState(false),
    [active, apply] = useState(false);
  function nav(v) {
    set(v);
    window.scrollTo(0, 0);
  }
  function back() {
    if (page === home) return go(advanced ? "Settings" : "Focus");
    if (page === "Blocked distraction") nav("Active blocking");
    else if (["Permission unavailable", "Notification access"].includes(page)) nav("Notifications");
    else if (
      ["Unsupported device", "Eligibility", "Exit managed mode", "Setup preview"].includes(page)
    )
      nav("Managed mode");
    else if (["Disconnect", "Connection failed", "Connect provider"].includes(page))
      nav("Integrations");
    else nav(home);
  }
  const description = when === "Focus only" ? "During focus sessions" : `${start} – ${end} daily`,
    valid = when === "Focus only" || (start && end && start !== end);
  const schedule = (
    <div className="stack">
      <h3>Schedule</h3>
      <Tabs items={["Focus only", "Daily window"]} value={when} set={plan} />
      {when === "Daily window" && (
        <div className="pair">
          <label>
            From
            <input type="time" value={start} onChange={(e) => from(e.target.value)} />
          </label>
          <label>
            Until
            <input type="time" value={end} onChange={(e) => until(e.target.value)} />
          </label>
        </div>
      )}
      {!valid && <p className="negative">Choose two different times.</p>}
    </div>
  );
  const overview = (
    <div className="heroPanel stack">
      <ShieldCheck size={40} />
      <h2>
        {advanced
          ? managed
            ? "Managed preview"
            : "Device controls"
          : blocked.length
            ? "Blocking preview"
            : "Best-effort blocking"}
      </h2>
      <p>
        {advanced
          ? "Research concept only. Device-owner provisioning or enterprise management may be required. Compatibility is not verified."
          : "Android permissions can help detect interruptions, but cannot guarantee blocking. This preview does not read or restrict your device."}
      </p>
    </div>
  );
  return (
    <Frame title={page} back={back} release={advanced ? 4 : 1}>
      <div className="stack enter" key={page}>
        {page === home ? (
          <>
            {overview}
            {advanced ? (
              <div className="panel">
                {["Managed mode", "Policies", "Notifications", "Integrations"].map((t, i) => (
                  <LinkRow
                    icon={[Smartphone, LockKeyhole, Bell, Plug][i]}
                    key={t}
                    title={t}
                    detail={
                      [
                        managed ? "Simulated setup complete" : "Check eligibility",
                        active ? policy : "App categories and sites",
                        quiet ? "Quiet policy active" : "Allowed alerts",
                        integration ? "Simulated connection" : "Conceptual provider",
                      ][i]
                    }
                    onClick={() => nav(t)}
                  />
                ))}
              </div>
            ) : (
              <>
                <p>{apps.length ? apps.join(" · ") : "No apps selected"}</p>
                <button className="primary" onClick={() => nav("Select apps")}>
                  Select apps
                </button>
                {!!blocked.length && (
                  <button className="secondary" onClick={() => nav("Active blocking")}>
                    View active preview
                  </button>
                )}
              </>
            )}
          </>
        ) : page === "Select apps" ? (
          <>
            <small>Illustrative installed apps</small>
            {["Instagram", "YouTube", "Reddit", "Chrome", "Discord", "Messenger"].map((a) => (
              <Choice
                key={a}
                label={a}
                on={apps.includes(a)}
                change={() => pick(apps.includes(a) ? apps.filter((v) => v !== a) : [...apps, a])}
              />
            ))}
            <button
              className="primary"
              disabled={!apps.length}
              onClick={() => nav("Blocking schedule")}
            >
              Continue · {apps.length} selected
            </button>
          </>
        ) : page === "Blocking schedule" ? (
          <>
            <p>{apps.join(" · ")}</p>
            {schedule}
            <button className="primary" disabled={!valid} onClick={() => nav("Usage access")}>
              Review permissions
            </button>
          </>
        ) : page === "Usage access" ? (
          <>
            <ShieldAlert size={44} />
            <p>
              Usage access helps identify which app is foregrounded. Android may delay this
              information. Ordinary access cannot enforce a strict lock.
            </p>
            <button
              className="primary"
              onClick={() => {
                setBlocked(apps);
                nav("Active blocking");
              }}
            >
              Preview granted access
            </button>
            <button onClick={() => nav("Access unavailable")}>Preview unavailable access</button>
          </>
        ) : page === "Access unavailable" ? (
          <>
            <p>Focus can continue without app detection.</p>
            <button className="primary" onClick={() => go("Focus")}>
              Return to focus
            </button>
          </>
        ) : page === "Active blocking" ? (
          <>
            <div className="heroPanel stack">
              <span className="meta">Simulation · Best effort</span>
              <h2>{blocked.join(" · ")}</h2>
              <p>{description}</p>
            </div>
            <button className="primary" onClick={() => go("Focus")}>
              Go to focus
            </button>
            <button className="secondary" onClick={() => nav("Blocked distraction")}>
              Simulate interruption
            </button>
            <button
              onClick={() => {
                setBlocked([]);
                nav("Blocking complete");
              }}
            >
              End preview
            </button>
          </>
        ) : page === "Blocked distraction" ? (
          <>
            <ShieldAlert size={56} />
            <h2>{blocked[0]} is on your blocklist.</h2>
            <p>Would you like to return to your focus session?</p>
            <button className="primary" onClick={() => go("Focus")}>
              Return to timer
            </button>
            <button onClick={back}>Dismiss</button>
          </>
        ) : page === "Blocking complete" ? (
          <>
            <p>There are no active app restrictions.</p>
            <button onClick={back}>Done</button>
          </>
        ) : page === "Managed mode" ? (
          <>
            {overview}
            <button
              className="primary"
              onClick={() => nav(managed ? "Exit managed mode" : "Eligibility")}
            >
              {managed ? "Disable preview" : "Preview setup"}
            </button>
            {managed && (
              <button className="secondary" onClick={() => nav("Policies")}>
                Blocking policies
              </button>
            )}
          </>
        ) : page === "Eligibility" ? (
          <>
            <p>
              Strict policies require supported provisioning and administrator approval. Choose a
              scenario. No device check will run.
            </p>
            <button className="primary" onClick={() => nav("Setup preview")}>
              Eligible managed device
            </button>
            <button onClick={() => nav("Unsupported device")}>Ordinary personal device</button>
          </>
        ) : page === "Setup preview" ? (
          <>
            <Progress value={75} />
            <h3>Provisioning simulation</h3>
            <p>
              Eligibility checked · Administrator approval simulated. Confirm to preview policy
              setup.
            </p>
            <button
              className="primary"
              onClick={() => {
                manage(true);
                nav("Managed mode");
              }}
            >
              Finish setup
            </button>
          </>
        ) : page === "Unsupported device" ? (
          <>
            <p>
              This scenario does not provide device-owner privileges. Use best-effort controls
              instead.
            </p>
            <button className="primary" onClick={() => go("Blocklist")}>
              Open local blocklist
            </button>
          </>
        ) : page === "Exit managed mode" ? (
          <>
            <p>
              Clear the managed preview and reset enforcement to best effort? Real managed devices
              may require an administrator to exit.
            </p>
            <button
              className="primary"
              onClick={() => {
                manage(false);
                enforce("Best effort");
                apply(false);
                nav(home);
              }}
            >
              Disable managed preview
            </button>
          </>
        ) : page === "Policies" ? (
          <>
            <h3>Restricted categories</h3>
            <Chips
              items={["Games", "Social", "Entertainment", "Shopping"]}
              multi
              value={cats}
              set={restrict}
            />
            <label>
              Websites
              <textarea
                value={sites}
                onChange={(e) => write(e.target.value)}
                placeholder="One domain per line"
              />
            </label>
            {schedule}
            <h3>Enforcement</h3>
            <Chips
              items={managed ? ["Best effort", "Managed concept"] : ["Best effort"]}
              value={policy}
              set={enforce}
            />
            <button
              disabled={!valid || (!cats.length && !sites.trim())}
              className="primary"
              onClick={() => {
                apply(true);
                nav("Active restrictions");
              }}
            >
              Preview restrictions
            </button>
          </>
        ) : page === "Active restrictions" ? (
          <>
            <div className="panel stack">
              <h3>{policy}</h3>
              <p>{description}</p>
              <p>{cats.join(" · ")}</p>
              <p className="whitespace-pre-line">{sites}</p>
            </div>
            <button
              onClick={() => {
                apply(false);
                back();
              }}
            >
              Stop simulation
            </button>
          </>
        ) : page === "Notifications" ? (
          <>
            <p>Choose which alerts to allow. Other listed alerts are restricted in this preview.</p>
            <Chips
              multi
              items={["Calls", "Calendar", "Messages", "Social", "Promotions"]}
              value={allowed}
              set={allow}
            />
            {schedule}
            <button
              className="primary"
              disabled={!valid}
              onClick={() => {
                if (quiet) mute(false);
                else nav("Notification access");
              }}
            >
              {quiet ? "Stop active preview" : "Review notification access"}
            </button>
          </>
        ) : page === "Notification access" ? (
          <>
            <p>
              Notification access may expose private alert content. No data is read by this
              prototype.
            </p>
            <button
              className="primary"
              onClick={() => {
                mute(true);
                nav(home);
              }}
            >
              Simulate permission
            </button>
            <button onClick={() => nav("Permission unavailable")}>Deny</button>
          </>
        ) : page === "Permission unavailable" ? (
          <>
            <p>Notifications remain unchanged.</p>
            <button onClick={back}>Review settings</button>
          </>
        ) : page === "Integrations" ? (
          <>
            <p>No verified integrations. This example models a potential enterprise connection.</p>
            <LinkRow
              title="Enterprise management provider"
              detail={integration ? "Connected · simulation" : "Concept only"}
              icon={Plug}
              onClick={() => nav(integration ? "Disconnect" : "Connect provider")}
            />
          </>
        ) : page === "Connect provider" ? (
          <>
            <p>
              Administrator authorization would be needed to read management status and submit
              policies.
            </p>
            <button
              className="primary"
              onClick={() => {
                connect(true);
                back();
              }}
            >
              Simulate connection
            </button>
            <button onClick={() => nav("Connection failed")}>Simulate denied permission</button>
          </>
        ) : page === "Connection failed" ? (
          <>
            <p>Administrator approval is missing. No policies were shared.</p>
            <button onClick={() => nav("Connect provider")}>Retry</button>
          </>
        ) : (
          <>
            <p>Disconnect this example provider?</p>
            <button
              className="primary"
              onClick={() => {
                connect(false);
                back();
              }}
            >
              Confirm disconnect
            </button>
          </>
        )}
      </div>
    </Frame>
  );
}
