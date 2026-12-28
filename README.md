<img src="docs/design/logo.svg" alt="Evenly" width="260">

An Android expense and budget tracker. It reads bank alert emails (with read-only access you grant),
turns them into expenses, and splits them with households and groups.

**Status: setting up.** There is no app to install yet. See [docs/SYSTEM_STATE.md](docs/SYSTEM_STATE.md).

## Repository

| Folder | What |
| --- | --- |
| `android/` | The app (Kotlin, Jetpack Compose) |
| `supabase/` | Database migrations, Edge Functions, tests |
| `web/` | Home, privacy policy, invite links |
| `shared/` | Test cases used by the app and the server |
| `docs/` | Plan, design, security, setup, releasing |

## Develop

1. Branch from `develop` (`feature/*`).
2. Open a pull request into `develop`. Only `develop` is merged into `main`.

Setup: [docs/setup-guide.md](docs/setup-guide.md). Releases: [docs/releasing.md](docs/releasing.md).
