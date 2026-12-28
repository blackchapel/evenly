# Known gaps

Open limits and risks. Update as part of the change that touches them.

## Untested
- Google sign-in against the real develop project, including the refusal of an address that is not on the list. Tests
  use a stand-in server.
- The privacy policy describes the design, not a working app. Check it against the app before release.
- Invite links do not open the app until `assetlinks.json` exists.
- `deploy-backend.yml`, `build-apk.yml` and `release.yml` have never run.
- The app has only been run on an emulator, not on a phone.

## Open decisions
- A private contact address for the privacy policy (it points to public GitHub issues for now).
- A free exchange rate source; until then rates are entered by hand.
- One person may belong to several households (assumed yes).
- First email import covers 90 days (assumed).
- Whether the name Evenly is free to use.

## Limits
- The access rules cover reading. Writes arrive as SQL functions with each feature, so the app cannot add data yet.
- Some Android libraries and the target version (35) are behind current releases; update before the first production release.
- The welcome tour from the mockup is not built.
- The develop website needs a Vercel login, so invite links cannot open the test app until that address is public.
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
