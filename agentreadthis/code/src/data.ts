import { shift, dateKey } from "./ui";
export const habits = ["Drink water", "Read for 15 minutes", "Mindful breathing"];
export const prompts = [
  [
    "What is the most important thing today?",
    "What do I want to accomplish?",
    "What am I grateful for?",
    "How am I feeling right now?",
    "What might distract me today?",
  ],
  [
    "What went well today?",
    "What could have gone better?",
    "What did I learn?",
    "Did I achieve my priorities?",
    "How am I feeling now?",
  ],
];
export const reflections = ["Morning preparation", "Evening reflection"];
export type Entry = {
  at: Date;
  kind: string;
  title: string;
  note?: string;
  mood?: number;
  minutes?: number;
  cover?: number;
  image?: string;
  sample?: boolean;
};
export function examples() {
  const now = new Date();
  const list: Entry[] = [];
  let seed = 212;
  const rand = () => (seed = (seed * 16807) % 2147483647) / 2147483647;
  for (let n = 0; n < 366; n++) {
    const add = (hour: number, kind: string, title: string, props: Partial<Entry> = {}) => {
      const at = shift(now, -n);
      at.setHours(hour, Math.floor(rand() * 60));
      list.push({ at, kind, title, sample: true, ...props });
    };
    if (!n) {
      add(Math.max(0, now.getHours() - 1), "Habit", habits[0]);
      continue;
    }
    if (n > 9 && rand() < 0.17) continue;
    if (rand() < 0.81)
      add(9 + Math.floor(rand() * 9), "Focus", "Studying", {
        minutes: [25, 45, 50, 75][Math.floor(rand() * 4)],
      });
    if (rand() < 0.9) add(20, "Mood", "Evening check-in", { mood: Math.round(2 + rand() * 3) });
    habits.forEach((h, i) => {
      if (rand() < 0.69) add(8 + i * 4, i === 2 ? "Breathing" : "Habit", h);
    });
    if (n === 1)
      add(7, reflections[0], reflections[0], {
        note: "What is the most important thing today?\nGive myself an uninterrupted hour to read.",
      });
    if (n === 2)
      add(21, reflections[1], reflections[1], {
        note: "What went well today?\nTaking the long way home to see the river.",
      });
    const stories = [
      [
        "Finding Focus",
        "I left my phone in the kitchen this morning. For the first time in days I got through a whole chapter before looking at the clock.",
        4,
      ],
      [
        "A Small Win",
        "The outline is finished. It took three short sessions and one long walk to see how the pieces fit.",
        5,
      ],
      [
        "Learning to Slow Down",
        "I put away the list after lunch and sat by the window. It felt strange to do nothing for a while.",
        3,
      ],
      [
        "A Quiet Reset",
        "Fresh sheets, a clear desk, and a little time to write. I want to make room for this every week.",
        4,
      ],
      [
        "The Loop of Motivation",
        "I kept waiting to feel ready. Getting the first paragraph down was the part that actually helped.",
        2,
      ],
      [
        "Conversations with Sam",
        "Our coffee turned into a two-hour conversation about where we want to be next year.",
        5,
      ],
      [
        "A Slower Walk Home",
        "I left my headphones in my bag and listened to the city for a while.",
        4,
      ],
      [
        "Room to Think",
        "I set aside the first half hour before opening my inbox. I finally got the outline down on paper.",
        5,
      ],
      [
        "Small Moments",
        "Coffee, a chapter of my book and a quiet kitchen at the end of the day.",
        4,
      ],
    ] as const;
    if (n <= stories.length) {
      const [title, note, mood] = stories[n - 1];
      add(18, "Journal", title, { note, mood, cover: n - 1 });
    }
  }
  return list;
}
export const forDay = (events: Entry[], date: Date) =>
  events.filter((e) => dateKey(e.at) === dateKey(date));
export const avg = (a: number[]) => (a.length ? a.reduce((s, v) => s + v, 0) / a.length : 0);
export function stats(events: Entry[]) {
  return {
    Focus: events.reduce((s, e) => s + (e.kind === "Focus" ? e.minutes || 0 : 0), 0),
    Mood: avg(events.flatMap((e) => (e.mood ? [e.mood] : []))),
    Habits: events.filter((e) => ["Habit", "Breathing"].includes(e.kind)).length,
    Journal: events.filter((e) => e.kind === "Journal").length,
  };
}
