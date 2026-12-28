# Known gaps

Open limits and risks. Update as part of the change that touches them.

## Untested
- Only the repository checks in CI have run. `deploy-backend.yml`, `build-apk.yml` and `release.yml` have never run.

## Open decisions
- Domain name, which also sets the app's package name. Needed before the empty app.
- A free exchange rate source; until then rates are entered by hand.
- One person may belong to several households (assumed yes).
- First email import covers 90 days (assumed).
- Whether the name Evenly is free to use.

## Limits
- Only Gmail at first. Mail services without a free API cannot be read.
- Samples still needed: refund, money received, declined payment, ATM withdrawal, card bill reminders.
- Gmail's read scope is restricted: at most 100 users until Google verification.
- Supabase free projects pause after a week of inactivity and have no backups.

## Risks
| Risk | Response |
| --- | --- |
| A bank changes its email format | Review list, versioned templates, reprocessing |
| One purchase sends two emails | Reference and time-window matching; manual merge |
| Public repository: anyone can read the code and download releases | Develop is allowlisted; make the repository private to close it |
