// Forwards the app's server requests to one environment's Supabase project, for networks that
// redirect supabase.co. One Vercel project per environment; each sets SUPABASE_PROJECT_REF.
// Changing which services are reachable means changing this list, its test and docs/security.md.

/** The Supabase services the app may call. Nothing else is forwarded. */
const services = ["auth", "rest", "functions"];

const ref = process.env.SUPABASE_PROJECT_REF;
if (!ref || !/^[a-z]{20}$/.test(ref)) {
  throw new Error("Set SUPABASE_PROJECT_REF to the 20-letter reference of the Supabase project.");
}

export const config = {
  framework: null,
  buildCommand: "",
  outputDirectory: "public",
  rewrites: services.map((service) => ({
    source: `/${service}/v1/:path*`,
    destination: `https://${ref}.supabase.co/${service}/v1/:path*`,
  })),
  headers: [
    {
      source: "/(.*)",
      // Answers hold one person's data, so Vercel must never cache them.
      headers: [{ key: "x-vercel-enable-rewrite-caching", value: "0" }],
    },
  ],
};
