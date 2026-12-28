<img src="docs/design/logo.svg" alt="Evenly" width="260">

An Android expense and budget tracker. It reads bank alert emails (with read-only access you grant),
turns them into expenses, and splits them with households and groups.

**Status: early build.** The app opens to empty tabs and there is no release yet. See [docs/SYSTEM_STATE.md](docs/SYSTEM_STATE.md).

## Repository

| Folder | What |
| --- | --- |
| `android/` | The app (Kotlin, Jetpack Compose) |
| `supabase/` | Database migrations, Edge Functions, tests |
| `web/` | Home, privacy policy, invite links |
| `gateway/` | Forwards the app's requests to Supabase through our domain |
| `shared/` | Test cases used by the app and the server |
| `docs/` | Plan, design, security, setup, releasing |

## Develop

1. Branch from `develop` (`feature/*`).
2. Open a pull request into `develop`. Only `develop` is merged into `main`.

Run the checks:

```bash
cd android && ./gradlew lintDebug testDebugUnitTest assembleDebug
```

```bash
npx supabase@3.8.0 db start && npx supabase@3.8.0 test db
```

```bash
cd web && npm ci && npm run build
```

Setup: [docs/setup-guide.md](docs/setup-guide.md). Releases: [docs/releasing.md](docs/releasing.md).
