# Setup guide

"Owner" steps need your sign-in, accept terms or handle a secret. Claude does the rest.

## GitHub
- [x] Claude: push `main` and `develop` with folders, documents and workflows
- [ ] Owner: Settings → Rules: protect `main` (require a pull request and the checks `Repository checks` and `Only develop can merge into main`; block force-push and deletion) and block force-push on `develop`
- [x] Owner: create environments `develop` and `production`
- [ ] Owner: limit `production` to the `main` branch
- [ ] Owner: add the secrets listed in `releasing.md`

## Supabase
- [x] Owner: create `evenly-dev` and `evenly-prod`
- [x] Claude: tables, access rules, reference data and the allowlist hook, as migrations
- [ ] Owner: add the Supabase secrets to the `develop` environment, then run **Deploy backend** for `develop`
- [ ] Claude: Vault, `pg_cron`, `pg_net` (with mail capture)
- [ ] Owner: turn on Google sign-in and enter server secrets in each project
- [ ] Owner: on `evenly-dev` only, after the deploy, add your addresses to the `signup_allowlist` table (Table Editor),
  then Authentication → Hooks → Before User Created → Postgres function `public.hook_allowlist_signup`. With an empty
  list nobody can sign up. Never commit the addresses

## Google Cloud (projects `evenly-dev`, `evenly-prod`)
- [ ] Owner: create the projects and enable the Gmail API
- [ ] Owner: consent screen External and "In production", scope `gmail.readonly`
- [ ] Owner: Web OAuth client with the Supabase redirect addresses
- [ ] Owner: Android OAuth clients with package name and signing fingerprint (test builds add `.dev`)

## Firebase (added to the same projects)
- [ ] Owner: Spark plan, Analytics off; register the Android app; download `google-services.json`
- [ ] Owner: put a service account key into the Supabase server secrets

## Vercel and domain
- [x] Claude: Vercel project `evenly`, root `web/`, production branch `main`, domains `evenly.blackchapel.vip` and `evenly-dev.blackchapel.vip` (`develop`)
- [x] Owner: add the DNS records for `evenly` and `evenly-dev`
- [x] Claude: home, privacy and invite pages
- [ ] Claude: `/.well-known/assetlinks.json`, once the signing key exists

## Computer and phone
- [x] Claude: check the local tools
- [ ] Owner: keep wireless debugging on for testing
