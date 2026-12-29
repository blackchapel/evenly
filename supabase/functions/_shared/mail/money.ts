import type { Money } from "./types.ts";

/** Currencies whose smallest unit is not a hundredth. */
const MINOR_DIGITS: Record<string, number> = { BHD: 3, JOD: 3, JPY: 0, KRW: 0, KWD: 3, OMR: 3 };

/** Regular expression source for "Rs.1,00,000.50", "INR 25", "₹ 99.00" and the like. */
export const amountPattern = (name: string) =>
  `(?<${name}Currency>Rs\\.?|₹|[A-Z]{3})\\s*(?<${name}>\\d[\\d,]*(?:\\.\\d+)?)`;

export function parseMoney(currency: string, amount: string): Money {
  const currencyCode = currency === "₹" || /^rs\.?$/i.test(currency) ? "INR" : currency;
  const digits = MINOR_DIGITS[currencyCode] ?? 2;
  const match = /^(\d[\d,]*?)(?:\.(\d+))?$/.exec(amount);
  const fraction = match?.[2] ?? "";
  if (!match || fraction.length > digits) throw new Error("invalid amount");
  const amountMinor = Number(match[1].replaceAll(",", "") + fraction.padEnd(digits, "0"));
  if (!Number.isSafeInteger(amountMinor) || amountMinor <= 0) throw new Error("invalid amount");
  return { amountMinor, currencyCode };
}
