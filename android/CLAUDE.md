# Android rules

Repository rules are in the root `CLAUDE.md`.

- Kotlin and Jetpack Compose only. Gradle project lives in `android/`, app module `app`.
- Package name `vip.blackchapel.evenly`; test builds add `.dev`.
- Packages: `ui`, `domain`, `data`. UI → use cases → repositories → data sources; no layer is skipped.
- Screens read only from Room. ViewModels expose `StateFlow`. Hilt does the wiring.
- Money is whole minor units plus a currency code; never floating point.
- Changes made offline go through the outbox. Records get their ID on the phone.
- Match the approved Material You mockup (`docs/design/mockup.html`); do not redesign silently.
- The build accepts `-PappVersionName`, `-PappVersionCode` and `-PappIdSuffix`, and reads
  `SUPABASE_URL`, `SUPABASE_PUBLISHABLE_KEY`, `GOOGLE_WEB_CLIENT_ID`, `KEYSTORE_PATH`, `KEYSTORE_PASSWORD`,
  `KEY_ALIAS`, `KEY_PASSWORD` from the environment (the workflows depend on this).
- On a developer's computer the three server settings (`SUPABASE_URL`, `SUPABASE_PUBLISHABLE_KEY`,
  `GOOGLE_WEB_CLIENT_ID`) can instead go in `android/local.properties`, which git ignores. All three are public values.
  Without them the app shows the sign-in screen and says sign-in isn't set up.
