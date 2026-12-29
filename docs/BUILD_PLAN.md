# Build plan

| Phase | Delivers | Done when | Status |
| --- | --- | --- | --- |
| 0 Setup | Accounts, projects, keys and secrets | Every item in `setup-guide.md` is ticked | In progress |
| 1 Skeleton and pipelines | Folders, empty app, documentation, five workflows, website shell | CI is green and a test APK installs | In progress: everything but a test APK from the workflow, which needs the signing key |
| 2 Sign-in and data | Schema, access rules, Google sign-in, develop allowlist, theme, tabs, logo | Sign in on a phone; another address is refused on develop | In progress: schema, access rules, allowlist, theme, tabs, logo and sign-in written; not yet tried on the real project |
| 3 Mail capture | Connect Gmail, parsers, one-minute timer, repeat matching, review list | Sample emails parse in tests; a real purchase appears in about 2 minutes | In progress: email readers written and tested; connecting, saving, the timer and screens not started |
| 4 Daily use | Add and edit, categories, search, filters, offline, currencies | First production release; a week without fixing data by hand | Not started |
| 5 Notifications | Push and the Transactions, Daily and Monthly categories | Each category can be switched off and opens the right page | Not started |
| 6 Sharing | Households, groups, splits, invites, both views | Two phones agree on balances | Not started |
| 7 Planning | Budgets, bills, bill reminders, card bill matching, graphs | Totals match a hand check; no card bill counts twice | Not started |
| 8 Finish | Tour, haptics, animations, backups, account deletion | A restore test and a delete test pass | Not started |
