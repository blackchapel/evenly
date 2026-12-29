import { assertEquals, assertThrows } from "jsr:@std/assert@1";
import { parseWhen } from "./dates.ts";
import { parseMoney } from "./money.ts";
import { htmlToText } from "./text.ts";
import { dmarcPassed } from "./trust.ts";

Deno.test("amounts use the currency's smallest unit", () => {
  assertEquals(parseMoney("Rs.", "1,00,000.5"), { amountMinor: 10000050, currencyCode: "INR" });
  assertEquals(parseMoney("₹", "7"), { amountMinor: 700, currencyCode: "INR" });
  assertEquals(parseMoney("JPY", "1,200"), { amountMinor: 1200, currencyCode: "JPY" });
  assertThrows(() => parseMoney("INR", "1.005"));
  assertThrows(() => parseMoney("INR", "0.00"));
});

Deno.test("dates are read day first, in the institution's time zone", () => {
  assertEquals(parseWhen("01/02/26", undefined, "Asia/Kolkata"), { on: "2026-02-01", at: null });
  // A zone with summer time, so the offset is worked out for the date itself.
  assertEquals(
    parseWhen("1 July 2026", "12:00:00", "Europe/London").at,
    "2026-07-01T11:00:00.000Z",
  );
  assertThrows(() => parseWhen("13-13-2026", undefined, "Asia/Kolkata"));
});

Deno.test("HTML becomes one line of visible text", () => {
  assertEquals(
    htmlToText("<style>p{}</style><p>Pay&nbsp;<b>Rs</b>.10</p><!-- x --><div>now&shy;\u034f</div>"),
    "Pay Rs.10 now",
  );
});

Deno.test("only the provider's own DMARC result for the sender's domain counts", () => {
  const from = "alerts@bank.example";
  const pass = "mx.google.com; dkim=pass; dmarc=pass (p=REJECT) header.from=bank.example";
  const forged = "mx.google.com; dmarc=pass header.from=bank.example";
  const check = (headers: string[]) => dmarcPassed(headers, "mx.google.com", from);

  assertEquals(check([pass]), true);
  assertEquals(check(["mx.google.com; dmarc=fail header.from=bank.example", forged]), false);
  assertEquals(check(["mx.attacker.example; dmarc=pass header.from=bank.example"]), false);
  assertEquals(check(["mx.google.com; dmarc=pass header.from=other.example"]), false);
  assertEquals(check([]), false);
});
