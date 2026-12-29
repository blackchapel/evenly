# System state

What actually exists. Keep it current with every change.

- **Repository:** folders, documentation and workflows. CI checks the app, the database and the website.
- **Android app:** Google sign-in (Credential Manager and Supabase Auth, session encrypted with a Keystore key), an
  account screen with sign out, and five tabs with placeholder screens. Sign-in works against `evenly-dev` on an emulator, through the
  forwarding address. No data yet.
- **Backend:** migrations for the tables, access rules, built-in currencies and categories, and the develop sign-up
  allowlist, with pgTAP tests. Applied to `evenly-dev`, not to `evenly-prod`. No Edge Functions.
- **Website:** `web/` holds home, privacy and invite pages (React, Vite, prerendered), deployed by the Vercel project
  `evenly`. `evenly.blackchapel.vip` is production and still shows the first build (made from a feature branch, as
  `main` has no website yet). `evenly-dev.blackchapel.vip` follows `develop`, behind Vercel's login.
  No `assetlinks.json` yet.
- **Forwarding:** `gateway/` holds the rules for `api.evenly-dev.blackchapel.vip` and `api.evenly.blackchapel.vip`. `api.evenly-dev`
  forwards to `evenly-dev`, and the develop build of the app uses it (sign-in tested with Private DNS off). The
  `evenly-api-dev` production branch is not yet `develop`, so later rule changes do not reach the address.
  `api.evenly` has its DNS record and returns "not found" until a release to `main`.
- **GitHub:** environments `develop` and `production` exist; `deploy-backend.yml` and `build-apk.yml` have run on develop.
- **Google Cloud and Firebase:** projects `evenly-dev-84f6f8` and `evenly-prod-84f6f8`, with Android apps registered.
  Dev has a consent screen and three sign-in clients, added to `evenly-dev` in Supabase. Prod has neither.
- **Signing key:** created, kept outside git. SHA-1 `E3:53:66:7C:98:75:DE:FD:34:F5:84:39:74:52:7B:1F:73:CA:CC:42`.
- **Design:** approved mockup (`design/mockup.html`, made-up data) and logo.
