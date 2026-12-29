# Evenly: working memory for Claude

Read this first. Keep it accurate: update it in the same commit as any change that affects it.
When the owner gives a new "always do this" instruction, add it under **Standing instructions** that day.

## Standing instructions
1. **Branches.** `main` = production, `develop` = integration. Work happens on `feature/*` or `claude/*`, always cut from `develop`.
2. **Merging.** Claude opens pull requests into `develop` and never merges. Never push to `main`. Never force-push `main` or `develop`.
   Only the owner merges `develop` into `main`. (The first push to the empty repository was the one exception.)
3. **This repository is public.** Never commit secrets, keys, real bank emails, account numbers, amounts from real data or personal details.
   Test fixtures are invented or fully blanked.
4. **Docs change with the code**, in the same pull request. A phase is finished only when its tests and docs are.
5. **Design for extension.** Role-based names (`email_accounts`, not `gmail_accounts`), multi-currency from the start,
   SOLID, DRY, separation of concerns, and patterns such as Strategy and Factory only where behaviour really varies.
6. **Explain in simple language** and list what the owner must do by hand.
7. **Finish phases completely.** If something cannot be done or verified, say exactly what and why.
8. **Free tiers only.** The domain is the only running cost.
9. The develop backend limits sign-ups to an allowlist. Production does not.
10. Claude chooses the version bump (`android/version.properties`) and writes the `CHANGELOG.md` line.
11. Any change to what is stored, shared or asked for in permissions updates the privacy page.

## Product
Android app that turns bank emails into expenses and splits them with households and groups.
Scope and phases: `docs/BUILD_PLAN.md`. What exists today: `docs/SYSTEM_STATE.md`. Limits and risks: `docs/KNOWN_GAPS.md`.

## Fixed decisions (details in `docs/decisions/`)
Kotlin + Jetpack Compose (min Android 8.0) with a Room cache; Supabase (Auth with Google, Postgres with row level security,
Edge Functions, pg_cron); Firebase Cloud Messaging for a data-only push; static site on Vercel, which also forwards the app's requests to Supabase. No server code of our own there.

## Read before changing code
`docs/architecture.md`, `docs/security.md`, `docs/design.md`, and the folder's own `CLAUDE.md`.

## Folder map
`android/` app · `supabase/` migrations, functions, tests · `web/` website · `gateway/` forwarding rules · `shared/` test cases used by both app and server ·
`docs/` · `.github/` workflows and scripts.
