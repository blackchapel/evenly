# 0006: Reach Supabase through our own domain

**Date:** 2026-12-29 · **Status:** accepted

**Problem.** At least one home internet provider in India redirects lookups of `supabase.co`, so the app cannot connect
there, even though Supabase is up.

**Decision.** The app calls `api.evenly.blackchapel.vip` (develop: `api.evenly-dev.blackchapel.vip`). Vercel forwards
those requests to the matching Supabase project. The server address is a build setting, so the app code is unchanged.

**Not chosen.** A Cloudflare Worker (would move the domain's DNS), Supabase's custom domain (paid), and asking people
to set up Private DNS (not workable for a public app).

**Costs.** App traffic, including sign-in tokens, passes through Vercel. Vercel's free plan is for non-commercial use.
Supabase sees Vercel's addresses, so its per-address limits are shared by everyone.
