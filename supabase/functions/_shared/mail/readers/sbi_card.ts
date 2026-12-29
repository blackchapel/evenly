import { DATE, parseWhen } from "../dates.ts";
import { cleanMerchant } from "../merchant.ts";
import { amountPattern, parseMoney } from "../money.ts";
import { template } from "../template.ts";
import type { BankReader } from "../types.ts";

const timeZone = "Asia/Kolkata";

export const sbiCard: BankReader = {
  key: "sbi_card",
  timeZone,
  parsers: [
    template(
      new RegExp(
        `${amountPattern("amount")} spent on your SBI Credit Card ending (?<ending>\\d{4}) at ` +
          `(?<merchant>.+?) on (?<date>${DATE})\\.`,
      ),
      (f) => ({
        type: "spend",
        money: parseMoney(f.amountCurrency, f.amount),
        when: parseWhen(f.date, undefined, timeZone),
        account: { institution: "sbi_card", kind: "card", cardType: "credit", ending: f.ending },
        merchant: cleanMerchant(f.merchant),
        reference: null,
      }),
    ),
    // A payment returned to the card. The date is that of the original payment.
    template(
      new RegExp(
        `${amountPattern("amount")} has been credited to your credit card ending with ` +
          `(?<ending>\\d{4}) as reversal of (?:\\w+ )?trxn\\. dated (?<date>${DATE}) at ` +
          `(?<merchant>.+?)(?: \\([^)]*Ref No\\.? ?(?<reference>\\w+)\\))? - SBI Card`,
      ),
      (f) => ({
        type: "refund",
        money: parseMoney(f.amountCurrency, f.amount),
        when: parseWhen(f.date, undefined, timeZone),
        account: { institution: "sbi_card", kind: "card", cardType: "credit", ending: f.ending },
        merchant: cleanMerchant(f.merchant),
        reference: f.reference ?? null,
      }),
    ),
  ],
};
