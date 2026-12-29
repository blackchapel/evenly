# Backend rules

Repository rules are in the root `CLAUDE.md`.

- Schema changes only as migrations in `migrations/`. Never edit an applied migration or change tables in the dashboard.
- Row level security on every table, deny by default, with a test proving outsiders see nothing.
- Anything that changes several rows at once is one SQL function.
- Every table has `id`, `created_at`, `updated_at`, `version`, `deleted_at`. Money is `amount_minor` + `currency_code`.
- Edge Functions depend on interfaces (`EmailProvider`, `TransactionParser`, ...); vendor and bank details sit behind them.
- Email readers live in `functions/_shared/mail/`. Test emails are invented; never paste a real one. Raise
  `PARSER_VERSION` when a template change could read an old email differently.
- Free plan limits: 2 s CPU and 150 s wall time per function call.
- Never log amounts, merchants, email text or tokens.
- Database tests in `tests/` (pgTAP); function tests are `*_test.ts` next to the code.
