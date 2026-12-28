# 0001 Supabase with no separate server
**Decision.** Auth, Postgres, Edge Functions and cron on Supabase; the website on Vercel is static only. No MongoDB or Redis.
**Why.** Free, one place for data and access rules, and money calculations can be enforced in SQL.
**Consequences.** Edge Function CPU limits mean mail is read in small resumable batches.
