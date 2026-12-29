import { DATE, parseWhen } from "../dates.ts";
import { cleanMerchant } from "../merchant.ts";
import { amountPattern, parseMoney } from "../money.ts";
import { template } from "../template.ts";
import type { Account, BankReader } from "../types.ts";

const timeZone = "Asia/Kolkata";

const card = (ending: string): Account => ({
  institution: "amex",
  kind: "card",
  cardType: "credit",
  ending,
});

export const amex: BankReader = {
  key: "amex",
  timeZone,
  parsers: [
    template(
      new RegExp(
        `Account ending: (?<ending>\\d{4,5}) .*?Date: (?<date>${DATE}) Merchant: (?<merchant>.+?) ` +
          `Amount: ${amountPattern("amount")}`,
      ),
      (f) => ({
        type: "spend",
        money: parseMoney(f.amountCurrency, f.amount),
        when: parseWhen(f.date, undefined, timeZone),
        account: card(f.ending),
        merchant: cleanMerchant(f.merchant),
        reference: null,
      }),
    ),
    // Payment due reminder. The labels can carry a footnote number.
    template(
      new RegExp(
        `Account ending: (?<ending>\\d{4,5}) .*?` +
          `Minimum amount due[^₹A-Z]{0,8}${amountPattern("minimum")} ` +
          `Total amount due[^₹A-Z]{0,8}${amountPattern("total")} ` +
          `Payment due date[^A-Za-z]{0,8}?(?<due>${DATE})`,
      ),
      (f) => ({
        type: "bill",
        account: card(f.ending),
        total: parseMoney(f.totalCurrency, f.total),
        minimum: parseMoney(f.minimumCurrency, f.minimum),
        dueOn: parseWhen(f.due, undefined, timeZone).on,
      }),
    ),
  ],
};
