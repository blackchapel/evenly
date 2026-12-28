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
- [ ] Claude: migrations, Vault, `pg_cron`, `pg_net`
- [ ] Owner: turn on Google sign-in and enter server secrets in each project
- [ ] Owner: on `evenly-dev` only, enable the Before User Created hook that checks the allowlist

## Google Cloud (projects `evenly-dev`, `evenly-prod`)
- [ ] Owner: create the projects and enable the Gmail API
- [ ] Owner: consent screen External and "In production", scope `gmail.readonly`
- [ ] Owner: Web OAuth client with the Supabase redirect addresses
- [ ] Owner: Android OAuth clients with package name and signing fingerprint (test builds add `.dev`)

## Firebase (added to the same projects)
- [ ] Owner: Spark plan, Analytics off; register the Android app; download `google-services.json`
- [ ] Owner: put a service account key into the Supabase server secrets

## Vercel and domain
- [x] Claude: Vercel project `evenly`, root `web/`, production branch `main`, domain `evenly.blackchapel.vip`
- [ ] Owner: add the DNS record for `evenly` where `blackchapel.vip` is managed (Vercel shows the value under the project's Domains)
- [x] Claude: home, privacy and invite pages
- [ ] Claude: `/.well-known/assetlinks.json`, once the signing key exists

## Computer and phone
- [ ] Claude: check the local tools
- [ ] Owner: keep wireless debugging on for testing
