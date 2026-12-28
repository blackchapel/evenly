# System state

What actually exists. Keep it current with every change.

- **Repository:** folders, documentation and workflows. CI runs repository checks; the Android, backend and website jobs
  are skipped until those parts exist.
- **Android app:** not created.
- **Backend:** the owner created the Supabase projects `evenly-dev` and `evenly-prod`. No schema or functions.
- **Website:** `web/` holds home, privacy and invite pages (React, Vite, prerendered), deployed by the Vercel project
  `evenly`. Production domain `evenly.blackchapel.vip` (serves `main`). No `assetlinks.json` yet.
- **GitHub:** environments `develop` and `production` exist; secret values have not been exercised by a workflow yet.
- **Google Cloud, Firebase, signing key:** not confirmed.
- **Design:** approved mockup (`design/mockup.html`, made-up data) and logo.
