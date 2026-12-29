import { assertEquals } from "jsr:@std/assert@1";
import { fixtures, institutions } from "./fixtures.ts";
import { createReader } from "./registry.ts";
import { htmlToText } from "./text.ts";
import type { Account, EmailMessage } from "./types.ts";

const read = createReader(institutions);

const email = (from: string, text: string, authenticated = true): EmailMessage => ({
  id: "message-1",
  from,
  subject: "",
  receivedAt: new Date("2026-03-22T00:00:00Z"),
  text,
  authenticated,
});

const parsed = (name: keyof typeof fixtures) => {
  const { from, html } = fixtures[name];
  const result = read(email(from, htmlToText(html)));
  if (result.status !== "parsed") throw new Error(`${name}: ${JSON.stringify(result)}`);
  return result.message;
};

const inr = (amountMinor: number) => ({ amountMinor, currencyCode: "INR" });
const card = (institution: string, cardType: "credit" | "debit", ending: string): Account => ({
  institution,
  kind: "card",
  cardType,
  ending,
});
const bank = (ending: string): Account => ({
  institution: "hdfc",
  kind: "bank",
  cardType: null,
  ending,
});
const shop = (name: string, key: string) => ({ name, key });

Deno.test("HDFC credit card spend, with the time converted from India to UTC", () => {
  assertEquals(parsed("hdfcCreditCard"), {
    type: "spend",
    money: inr(41250),
    when: { on: "2026-03-05", at: "2026-03-05T13:00:05.000Z" },
    account: card("hdfc", "credit", "1234"),
    merchant: shop("BLUEBIRD CAFE", "bluebirdcafe"),
    reference: null,
  });
});

Deno.test("HDFC debit card spend drops the gateway code and the company ending", () => {
  assertEquals(parsed("hdfcDebitCard"), {
    type: "spend",
    money: inr(129900),
    when: { on: "2026-03-07", at: "2026-03-07T03:45:00.000Z" },
    account: card("hdfc", "debit", "5678"),
    merchant: shop("GREEN LEAF FOODS", "greenleaffoods"),
    reference: null,
  });
});

Deno.test("HDFC debit card alert and its fee notice describe the same purchase", () => {
  const alert = parsed("hdfcDebitCardThankYou");
  const notice = parsed("hdfcForexNotice");
  assertEquals(alert, {
    type: "spend",
    money: inr(245075),
    when: { on: "2026-03-08", at: "2026-03-08T18:29:59.000Z" },
    account: card("hdfc", "debit", "5678"),
    merchant: shop("EXAMPLE.DEV", "exampledev"),
    reference: null,
  });
  assertEquals(
    notice,
    {
      ...alert,
      type: "spend_notice",
      when: { on: "2026-03-08", at: null },
    } as typeof notice,
  );
});

Deno.test("HDFC UPI payment uses the payee's name and keeps the reference", () => {
  assertEquals(parsed("hdfcUpi"), {
    type: "spend",
    money: inr(15000),
    when: { on: "2026-03-09", at: null },
    account: bank("9012"),
    merchant: shop("ASHA EXAMPLE", "ashaexample"),
    reference: "100000000001",
  });
});

Deno.test("HDFC IMPS transfer reads Indian grouping and both accounts, not the balance", () => {
  assertEquals(parsed("hdfcImps"), {
    type: "transfer",
    money: inr(13750000),
    when: { on: "2026-03-10", at: null },
    account: bank("9012"),
    toEnding: "3456",
    reference: "100000000002",
  });
});

Deno.test("SBI Card spend matches the same shop written without spaces", () => {
  assertEquals(parsed("sbiCard"), {
    type: "spend",
    money: inr(64000),
    when: { on: "2026-03-11", at: null },
    account: card("sbi_card", "credit", "4321"),
    merchant: shop("BLUEBIRDCAFEPVTLTD", "bluebirdcafe"),
    reference: null,
  });
});

Deno.test("SBI Card reversal is a refund, not a spend", () => {
  assertEquals(parsed("sbiCardReversal"), {
    type: "refund",
    money: inr(7500),
    when: { on: "2026-03-13", at: null },
    account: card("sbi_card", "credit", "4321"),
    merchant: shop("CORNER MART", "cornermart"),
    reference: "100000000003",
  });
});

Deno.test("American Express spend from labelled fields", () => {
  assertEquals(parsed("amexSpend"), {
    type: "spend",
    money: inr(87520),
    when: { on: "2026-03-12", at: null },
    account: card("amex", "credit", "7001"),
    merchant: shop("CORNER MART", "cornermart"),
    reference: null,
  });
});

Deno.test("American Express payment reminder is a bill, not a spend", () => {
  assertEquals(parsed("amexBill"), {
    type: "bill",
    account: card("amex", "credit", "7001"),
    total: inr(1840000),
    minimum: inr(92000),
    dueOn: "2026-03-25",
  });
});

Deno.test("BillDesk confirmation is a payment of the American Express bill", () => {
  assertEquals(parsed("billdeskAmex"), {
    type: "bill_payment",
    money: inr(1840000),
    when: { on: "2026-03-21", at: null },
    account: card("amex", "credit", "17001"),
    reference: "EXAMPLE0001",
  });
});

Deno.test("mail from an unknown sender is ignored, even with a bank's wording", () => {
  const { html } = fixtures.hdfcCreditCard;
  assertEquals(read(email("alerts@hdfcbank.example", htmlToText(html))), {
    status: "ignored",
    reason: "unknown_sender",
  });
});

Deno.test("mail that failed sender checks is ignored", () => {
  const { from, html } = fixtures.hdfcCreditCard;
  assertEquals(read(email(from, htmlToText(html), false)), {
    status: "ignored",
    reason: "unverified",
  });
});

Deno.test("a bank email no template understands goes to review", () => {
  assertEquals(
    read(email("alerts@hdfcbank.bank.in", "Your transaction of Rs.10.00 was declined.")),
    { status: "unreadable", parserKey: "hdfc", reason: "unknown_template" },
  );
});

Deno.test("an impossible date goes to review instead of being guessed", () => {
  const { from, html } = fixtures.sbiCard;
  assertEquals(read(email(from, htmlToText(html).replace("11/03/26", "31/02/26"))), {
    status: "unreadable",
    parserKey: "sbi_card",
    reason: "invalid_field",
  });
});
