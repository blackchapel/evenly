const ENTITIES: Record<string, string> = {
  amp: "&",
  lt: "<",
  gt: ">",
  quot: '"',
  apos: "'",
  nbsp: " ",
  reg: "®",
  copy: "©",
  rsquo: "'",
  lsquo: "'",
  zwnj: "",
  zwj: "",
  shy: "",
};

function decodeEntities(text: string): string {
  return text.replace(/&(#x[0-9a-f]+|#\d+|[a-z]+);/gi, (match, name: string) => {
    if (name[0] !== "#") return ENTITIES[name.toLowerCase()] ?? match;
    const hex = name[1].toLowerCase() === "x";
    const code = parseInt(name.slice(hex ? 2 : 1), hex ? 16 : 10);
    return code <= 0x10ffff ? String.fromCodePoint(code) : match;
  });
}

/** Collapses a body to one line of visible text, so templates can match whole sentences. */
export function flatten(text: string): string {
  return text
    // Invisible characters that mail layouts use as padding.
    .replace(/[\u00ad\u034f\u200b-\u200f\u2060\ufeff]/g, "")
    .replace(/\s+/g, " ")
    .trim();
}

export function htmlToText(html: string): string {
  const visible = html
    .replace(/<!--[\s\S]*?-->/g, " ")
    .replace(/<(script|style|head|title)\b[\s\S]*?<\/\1\s*>/gi, " ")
    // Inline tags join their text; every other tag separates it.
    .replace(/<\/?(a|b|i|u|em|strong|span|font|sup|sub)\b[^>]*>/gi, "")
    .replace(/<[^>]*>/g, " ");
  return flatten(decodeEntities(visible));
}
