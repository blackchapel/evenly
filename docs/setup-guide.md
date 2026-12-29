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
- [ ] Owner: turn on Google sign-in and enter server secrets in each project (dev: sign-in added; prod: not yet)
- [ ] Owner: on `evenly-dev` only, after the deploy, add your addresses to the `signup_allowlist` table (Table Editor),
  then Authentication → Hooks → Before User Created → Postgres function `public.hook_allowlist_signup`. With an empty
  list nobody can sign up. Never commit the addresses

## Google Cloud (projects `evenly-dev-84f6f8`, `evenly-prod-84f6f8`)
- [x] Claude: create the projects and enable the Gmail and messaging APIs
- [ ] Owner: consent screen External and "In production" (dev created; prod not yet). Add the `gmail.readonly`
  scope with mail capture
- [ ] Owner: Web OAuth client with the Supabase redirect addresses (dev done; prod not yet)
- [ ] Owner: Android OAuth clients with package name and signing fingerprint (dev done: debug and release keys; prod
  not yet)

## Firebase (added to the same projects)
- [x] Claude: add Firebase (Spark plan, no Analytics), register the Android apps with signing fingerprints, save
  `google-services.json`
- [x] Claude: `push-sender` service account (send messages only) and its key, in each project
- [ ] Owner: put the service account key into the Supabase server secrets (needed with notifications)

Signing key, `google-services.json` and service account keys are in `~/evenly-keys/` on the owner's computer, never in git.

## Vercel and domain
- [x] Claude: Vercel project `evenly`, root `web/`, production branch `main`, domains `evenly.blackchapel.vip` and `evenly-dev.blackchapel.vip` (`develop`)
- [x] Claude: Vercel projects `evenly-api-dev` and `evenly-api`, root `gateway/`, with their domains
- [x] Claude: `SUPABASE_PROJECT_REF` in `evenly-api-dev`
- [ ] Owner: `SUPABASE_PROJECT_REF` in `evenly-api` (until then its builds are skipped)
- [x] Owner: DNS records for `api.evenly-dev` and `api.evenly`
- [ ] Owner: in `evenly-api-dev`, set the production branch to `develop`
- [x] Claude: develop `SUPABASE_URL` GitHub secret set to `https://api.evenly-dev.blackchapel.vip`
- [ ] Owner: set the production `SUPABASE_URL` secret to `https://api.evenly.blackchapel.vip` at release
- [x] Owner: add the DNS records for `evenly` and `evenly-dev`
- [x] Claude: home, privacy and invite pages
- [ ] Claude: `/.well-known/assetlinks.json`, once the signing key exists

## Computer and phone
- [x] Claude: check the local tools
- [ ] Owner: keep wireless debugging on for testing
