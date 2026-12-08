# System Architecture

## Style
Single-activity Android app using **Jetpack Compose** UI, a **repository layer**, and **Room** for local persistence, with a dedicated **security layer**. Layers depend only downwards.

```
UI (Compose screens)  ->  Navigation  ->  Repositories  ->  DAOs / Room  ->  SQLite file
        |                                       |
        +--------- Security layer (RBAC, session, hashing, encryption, audit) ----------+
```

## Package structure (`com.hospice.app`)
| Package | Responsibility |
|---|---|
| `data/entities`, `data/dao`, `data/database` | Room entities, DAOs, database |
| `data/repository` | Business rules, validation, RBAC checks before data access |
| `ui/*` | Compose screens per module (auth, dashboard, patients, staff, appointments, visits, care_records) |
| `navigation` | NavHost and routes; guards redirect unauthenticated users |
| `security` | PasswordHasher (PBKDF2), Rbac permission matrix, SessionManager, later Keystore encryption and audit logging |

## Key decisions and trade-offs
| Decision | Rationale | Trade-off |
|---|---|---|
| Compose over XML | Less boilerplate, state-driven UI, easier testing | Newer API; fewer legacy examples |
| Room (SQLite) | Required; compile-time checked, parameterised queries | Local only; sync needs cloud layer (Release 4) |
| RBAC in repository *and* UI | UI hiding alone is bypassable; data layer is the enforcement point | Duplicate checks to maintain |
| In-memory session | No token to steal from storage | Session lost on process death (acceptable; forces re-login) |
| PBKDF2-HMAC-SHA256 (210k iterations) | Available in Android platform without extra libraries | bcrypt/Argon2 are stronger but need third-party libs |
| Cloud (Release 4) | Firebase Auth/Firestore investigated for backup/sync | Introduces third-party processor – UK GDPR data-transfer and DPIA implications |

## Deployment
Local-first; debug builds for development; signed release APK built via Gradle (and GitHub Actions) in Release 4.
