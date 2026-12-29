import type { When } from "./types.ts";

const MONTHS = ["jan", "feb", "mar", "apr", "may", "jun", "jul", "aug", "sep", "oct", "nov", "dec"];

/** Regular expression source for a day-first date: 05/03/26, 05-03-2026, 5th March 2026, 5 Mar, 2026. */
export const DATE = String.raw`\d{1,2}(?:[/-]\d{1,2}[/-]|(?:st|nd|rd|th)? [A-Za-z]{3,9},? )\d{2,4}`;
export const TIME = String.raw`\d{2}:\d{2}:\d{2}`;

/** How far a time zone is ahead of UTC at a given moment, in milliseconds. */
function offsetAt(instant: number, timeZone: string): number {
  const parts = new Intl.DateTimeFormat("en-US", {
    timeZone,
    hourCycle: "h23",
    year: "numeric",
    month: "numeric",
    day: "numeric",
    hour: "numeric",
    minute: "numeric",
    second: "numeric",
  }).formatToParts(instant);
  const at = (type: string) => Number(parts.find((p) => p.type === type)!.value);
  return Date.UTC(at("year"), at("month") - 1, at("day"), at("hour"), at("minute"), at("second")) -
    instant;
}

export function parseWhen(date: string, time: string | undefined, timeZone: string): When {
  const match = /^(\d{1,2})(?:[/-](\d{1,2})[/-]|(?:st|nd|rd|th)? ([A-Za-z]+),? )(\d{2}|\d{4})$/
    .exec(date);
  if (!match) throw new Error("invalid date");
  const day = Number(match[1]);
  const month = match[2]
    ? Number(match[2])
    : MONTHS.indexOf(match[3].slice(0, 3).toLowerCase()) + 1;
  const year = match[4].length === 2 ? 2000 + Number(match[4]) : Number(match[4]);
  const midnight = new Date(Date.UTC(year, month - 1, day));
  if (month < 1 || midnight.getUTCMonth() !== month - 1 || midnight.getUTCDate() !== day) {
    throw new Error("invalid date");
  }
  const on = midnight.toISOString().slice(0, 10);
  if (!time) return { on, at: null };

  const [hour, minute, second] = time.split(":").map(Number);
  if (hour > 23 || minute > 59 || second > 59) throw new Error("invalid time");
  const local = Date.UTC(year, month - 1, day, hour, minute, second);
  return { on, at: new Date(local - offsetAt(local, timeZone)).toISOString() };
}
