import { DATE, parseWhen, TIME } from "../dates.ts";
import { cleanMerchant } from "../merchant.ts";
import { amountPattern, parseMoney } from "../money.ts";
import { template } from "../template.ts";
import type { Account, BankReader } from "../types.ts";

const timeZone = "Asia/Kolkata";
const AMOUNT = amountPattern("amount");

const card = (cardType: "credit" | "debit", ending: string): Account => ({
  institution: "hdfc",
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

/** Card alerts share their fields and differ only in wording. */
const cardSpend = (
  cardType: "credit" | "debit",
  sentence: string,
  type: "spend" | "spend_notice" = "spend",
) =>
  template(new RegExp(sentence), (f) => ({
    type,
    money: parseMoney(f.amountCurrency, f.amount),
    when: parseWhen(f.date, f.time, timeZone),
    account: card(cardType, f.ending),
    merchant: cleanMerchant(f.merchant),
    reference: null,
  }));

export const hdfc: BankReader = {
  key: "hdfc",
  timeZone,
  parsers: [
    cardSpend(
      "credit",
      `${AMOUNT} has been debited from your HDFC Bank Credit Card ending (?<ending>\\d{4}) towards ` +
        `(?<merchant>.+?) on (?<date>${DATE}) at (?<time>${TIME})`,
    ),
    cardSpend(
      "debit",
      `${AMOUNT} is debited from your HDFC Bank Debit Card ending (?<ending>\\d{4}) at ` +
        `(?<merchant>.+?) on (?<date>${DATE}) at (?<time>${TIME})`,
    ),
    cardSpend(
      "debit",
      `using HDFC Bank Debit Card ending with (?<ending>\\d{4}) for ${AMOUNT} at ` +
        `(?<merchant>.+?) on (?<date>${DATE}) (?<time>${TIME})`,
    ),
    cardSpend(
      "debit",
      `HDFC Bank Debit Card ending in [Xx]*(?<ending>\\d{4}) was used for an international purchase of ` +
        `${AMOUNT} on (?<date>${DATE}) at (?<merchant>.+?)\\.(?= |$)`,
      "spend_notice",
    ),
    // UPI payment from a bank account.
    template(
      new RegExp(
        `${AMOUNT} is debited from your account ending (?<ending>\\d{4}) towards VPA ` +
          `(?<vpa>\\S+)(?: \\((?<payee>[^)]+)\\))? on (?<date>${DATE})\\.` +
          `(?: UPI transaction reference no\\.?: (?<reference>\\d+))?`,
      ),
      (f) => ({
        type: "spend",
        money: parseMoney(f.amountCurrency, f.amount),
        when: parseWhen(f.date, undefined, timeZone),
        account: bank(f.ending),
        merchant: cleanMerchant(f.payee ?? f.vpa),
        reference: f.reference ?? null,
      }),
    ),
    // Transfer between bank accounts.
    template(
      new RegExp(
        `${AMOUNT} has been debited from your account ending [Xx]*(?<ending>\\d{4}) on ` +
          `(?<date>${DATE}) and credited to the account ending [Xx]*(?<to>\\d{4}) via \\w+\\.` +
          `(?: \\w+ Reference No: (?<reference>\\w+))?`,
      ),
      (f) => ({
        type: "transfer",
        money: parseMoney(f.amountCurrency, f.amount),
        when: parseWhen(f.date, undefined, timeZone),
        account: bank(f.ending),
        toEnding: f.to,
        reference: f.reference ?? null,
      }),
    ),
  ],
};
