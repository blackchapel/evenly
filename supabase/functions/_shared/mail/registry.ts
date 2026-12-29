import type { EmailMessage, ParsedMessage } from "./types.ts";
import { bankReaders } from "./readers/index.ts";

/** Raise when a change to any template could read an old email differently. */
export const PARSER_VERSION = 1;

/** The part of an institutions row the registry needs. */
export interface Institution {
  parserKey: string;
  senderAddresses: string[];
}

export type ReadResult =
  | { status: "parsed"; parserKey: string; message: ParsedMessage }
  /** Not from a bank we know, or not verified. Nothing about it is kept. */
  | { status: "ignored"; reason: "unknown_sender" | "unverified" }
  /** From a known bank but not understood. Goes to the review list. */
  | { status: "unreadable"; parserKey: string; reason: "unknown_template" | "invalid_field" };

/** Registry: picks the institution by sender, then the first template that matches. */
export function createReader(institutions: Institution[]): (email: EmailMessage) => ReadResult {
  return (email) => {
    const sender = email.from.toLowerCase();
    const parserKey = institutions.find((i) =>
      i.senderAddresses.some((address) => address.toLowerCase() === sender)
    )?.parserKey;
    const reader = bankReaders.find((r) => r.key === parserKey);
    if (!reader) return { status: "ignored", reason: "unknown_sender" };
    if (!email.authenticated) return { status: "ignored", reason: "unverified" };

    for (const parser of reader.parsers) {
      if (!parser.canParse(email)) continue;
      try {
        const message = parser.parse(email);
        if (message) return { status: "parsed", parserKey: reader.key, message };
      } catch {
        return { status: "unreadable", parserKey: reader.key, reason: "invalid_field" };
      }
    }
    return { status: "unreadable", parserKey: reader.key, reason: "unknown_template" };
  };
}
