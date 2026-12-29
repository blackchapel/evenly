import type { EmailMessage, ParsedMessage, TransactionParser } from "./types.ts";

/**
 * Factory for a parser of one email template. The pattern must match the whole sentence that carries
 * the data, never the first amount in the email, because footers carry offers.
 */
export function template(
  pattern: RegExp,
  build: (fields: Record<string, string>, message: EmailMessage) => ParsedMessage,
): TransactionParser {
  return {
    canParse: (message) => pattern.test(message.text),
    parse(message) {
      const fields = pattern.exec(message.text)?.groups;
      return fields ? build(fields, message) : null;
    },
  };
}
