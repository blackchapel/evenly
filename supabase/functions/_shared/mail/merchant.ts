import type { Merchant } from "./types.ts";

/** Payment gateways that put their own code before the shop, as in "PTM*SHOP". */
const GATEWAY_PREFIX = /^[A-Z0-9]{2,8}\*\s*/i;
/** Company endings, including ones banks cut short. */
const SUFFIX = /(?:\s+(?:pvt|private|pri|priv|ltd|limited|llp)\.?)+$/i;

export function cleanMerchant(raw: string): Merchant {
  const bare = raw.trim().replace(GATEWAY_PREFIX, "").replace(/\.$/, "");
  const name = bare.replace(SUFFIX, "").trim() || bare;
  // Some banks remove the spaces, so the key also drops a company ending from mid-word.
  const key = name.toLowerCase().replace(/(?:pvt|private)\s*(?:ltd|limited)/g, "")
    .replace(/[^\p{L}\p{N}]/gu, "");
  if (!key) throw new Error("invalid merchant");
  return { name, key };
}
