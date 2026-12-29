/** An email in the shape every provider adapter produces. */
export interface EmailMessage {
  id: string;
  /** The sender's address alone, without a display name. */
  from: string;
  subject: string;
  receivedAt: Date;
  /** The body as plain text (see text.ts). */
  text: string;
  /** True only if the mail provider reports a DMARC pass (see trust.ts). */
  authenticated: boolean;
}

export interface Money {
  amountMinor: number;
  currencyCode: string;
}

export interface When {
  /** Date in the institution's time zone, YYYY-MM-DD. */
  on: string;
  /** Exact moment in UTC, or null when the email gives only a date. */
  at: string | null;
}

/** The card or bank account an email is about. */
export interface Account {
  institution: string;
  kind: "bank" | "card";
  cardType: "credit" | "debit" | null;
  /** The visible last digits. Banks show different lengths, so compare as suffixes. */
  ending: string;
}

interface Payment {
  money: Money;
  when: When;
  account: Account;
  /** The bank's own reference for the payment, if the email states one. */
  reference: string | null;
}

export type ParsedMessage =
  /** Money spent. */
  | ({ type: "spend"; merchant: Merchant } & Payment)
  /** A second notice about a spend, such as a fee warning. Merged into the alert if there is one. */
  | ({ type: "spend_notice"; merchant: Merchant } & Payment)
  /** Money moved to another account. It may or may not be the person's own. */
  | ({ type: "transfer"; toEnding: string } & Payment)
  /** Money returned to the account, such as a reversed payment. */
  | ({ type: "refund"; merchant: Merchant } & Payment)
  /** A card bill that was paid. Recorded, but never counted as spending. */
  | ({ type: "bill_payment" } & Payment)
  /** A bill that is due. */
  | {
    type: "bill";
    account: Account;
    total: Money;
    minimum: Money | null;
    dueOn: string;
  };

export interface Merchant {
  /** Tidied name to show. */
  name: string;
  /** Spelling-independent key used to match the same shop. */
  key: string;
}

/** Strategy: one per email template. */
export interface TransactionParser {
  canParse(message: EmailMessage): boolean;
  /** Returns null when the message is not this template. Throws if it is, but a field is invalid. */
  parse(message: EmailMessage): ParsedMessage | null;
}

/** Everything known about how one institution writes its emails. */
export interface BankReader {
  /** Matches institutions.parser_key. */
  key: string;
  /** IANA time zone the institution writes dates and times in. */
  timeZone: string;
  parsers: TransactionParser[];
}
