# Forwarding rules

Repository rules are in the root `CLAUDE.md`.

- `vercel.ts` only forwards requests to Supabase. No server code, secrets or logging here.
- One Vercel project per environment, root `gateway/`, with `SUPABASE_PROJECT_REF` set:
  `evenly-api-dev` (`develop`, `api.evenly-dev.blackchapel.vip`) and `evenly-api` (`main`, `api.evenly.blackchapel.vip`).
- Test with `node --test gateway/vercel.test.mjs`.
