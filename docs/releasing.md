# Releasing

## Signing key (once, on your computer)
```sh
keytool -genkeypair -v -keystore evenly-release.jks -alias upload -keyalg RSA -keysize 4096 -validity 10000
base64 -i evenly-release.jks | pbcopy   # value for KEYSTORE_BASE64
```
Keep the file and passwords somewhere safe outside git. Without them no update can install over an existing copy.

## Secrets (GitHub → Settings → Environments)
Set these in both `develop` and `production`, each with that environment's values.

| Secret | From |
| --- | --- |
| `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` | Your signing key |
| `SUPABASE_ACCESS_TOKEN`, `SUPABASE_PROJECT_REF`, `SUPABASE_DB_PASSWORD` | Supabase |
| `SUPABASE_URL`, `SUPABASE_PUBLISHABLE_KEY`, `GOOGLE_WEB_CLIENT_ID` | Public values |
| `GOOGLE_SERVICES_JSON` | Firebase |
| `DISCORD_WEBHOOK_URL` | Optional build messages |

## Workflows
| Workflow | Use |
| --- | --- |
| Deploy backend | Apply migrations and functions to develop or production |
| Android test build | Signed APK from any branch, against develop |
| Android production release | From `main`: tag, notes, APK on GitHub Releases |

## Cutting a release
1. In a pull request, rename `## Unreleased` in `CHANGELOG.md` to `## <version> (<date>)` and add a new empty one above.
   The version is `android/version.properties` plus the next patch number.
2. Merge to `develop`, then `develop` into `main`.
3. Deploy the backend to production, then run Android production release from `main`.
