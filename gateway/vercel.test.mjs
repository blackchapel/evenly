import assert from "node:assert/strict";
import { test } from "node:test";

const ref = "abcdefghijklmnopqrst"; // made up

// The query makes Node evaluate the file again for each case.
const load = async (value, name) => {
  if (value === undefined) delete process.env.SUPABASE_PROJECT_REF;
  else process.env.SUPABASE_PROJECT_REF = value;
  return (await import(`./vercel.ts?${name}`)).config;
};

test("forwards only the services the app calls, to this environment's project", async () => {
  const { rewrites } = await load(ref, "valid");
  assert.deepEqual(
    rewrites.map((rule) => [rule.source, rule.destination]),
    ["auth", "rest", "functions"].map((service) => [
      `/${service}/v1/:path*`,
      `https://${ref}.supabase.co/${service}/v1/:path*`,
    ]),
  );
});

test("never lets answers be cached", async () => {
  const { headers } = await load(ref, "cache");
  assert.deepEqual(headers[0].headers, [{ key: "x-vercel-enable-rewrite-caching", value: "0" }]);
});

test("refuses to build without a proper project reference", async () => {
  await assert.rejects(load(undefined, "missing"), /SUPABASE_PROJECT_REF/);
  await assert.rejects(load("evil.example.com/x#", "malformed"), /SUPABASE_PROJECT_REF/);
});
