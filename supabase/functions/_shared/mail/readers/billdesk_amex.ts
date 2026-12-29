import { DATE, parseWhen } from "../dates.ts";
import { parseMoney } from "../money.ts";
import { template } from "../template.ts";
import type { BankReader } from "../types.ts";

const timeZone = "Asia/Kolkata";

/** BillDesk confirms American Express card bill payments, so the account is the Amex card. */
export const billdeskAmex: BankReader = {
  key: "billdesk_amex",
  timeZone,
  parsers: [
    template(
      new RegExp(
        `American Express.{0,3} Card bill payment.*?Last \\d digits of your Card: ` +
          `[Xx ]*(?<ending>\\d{4,5}) Payment Amount \\((?<currency>[A-Z]{3})\\): (?<amount>[\\d,.]+) ` +
          `Payment Date: (?<date>${DATE})` +
          `(?:.*?Transaction Identification Number: (?<reference>\\w+))?`,
      ),
      (f) => ({
        type: "bill_payment",
        money: parseMoney(f.currency, f.amount),
        when: parseWhen(f.date, undefined, timeZone),
        account: { institution: "amex", kind: "card", cardType: "credit", ending: f.ending },
        reference: f.reference ?? null,
      }),
    ),
  ],
};
