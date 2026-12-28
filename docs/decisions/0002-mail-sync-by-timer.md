# 0002 Mail is checked by a one-minute timer
**Decision.** pg_cron calls `mail-sync` every minute, plus a check when the app is opened or pulled to refresh.
**Why.** Gmail Pub/Sub needs a Google Cloud billing account.
**Consequences.** Emails appear within about two minutes. Pub/Sub can later call the same use case.
