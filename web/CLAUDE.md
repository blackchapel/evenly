# Website rules

Repository rules are in the root `CLAUDE.md`.

- React + Vite + TypeScript, prerendered to static HTML (`npm run build`). Every page must read without JavaScript.
- Domain `evenly.blackchapel.vip`; bump `policyUpdated` in `src/config.ts` when the policy changes.
- Pages: home, `/privacy`, invite page `/i/CODE`, `/.well-known/assetlinks.json`.
- The privacy page must stay true. Change it with any change to data handling or permissions.
- No analytics or third-party scripts.
