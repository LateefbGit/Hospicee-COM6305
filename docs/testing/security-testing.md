# Security Testing

Executed on a vivo V60 Pro (physical Android phone) on 10 December 2026 (debug build, synthetic data). Results are recorded as reported by the tester: "As expected" means the behaviour matched the Expected column. S08 and S12 were checked on the signed release build installed on the phone (the screenshot block was photographed with a second device; see `evidence/release-4/s08-s12-release-build.jpg`). S07 (logcat), S10 (APK inspection) and S11 (backup) were not executed because the adb tooling was not set up; they are recorded as not executed rather than passed.

| ID | Threat (see threat-analysis.md) | Test | Expected | Actual | Status | Action |
|---|---|---|---|---|---|---|
| S01 | T1 | 5 wrong passwords then correct password | Lockout for 5 min; audit entries | As expected | Pass | None |
| S02 | T1 | Create account with weak passwords ("password", "Short1!") | Rejected by policy | As expected | Pass | None |
| S03 | T5 | Enter `' OR 1=1 --` and `Robert'); DROP TABLE patients;--` in login, search and name fields | No SQL effect; names rejected by validation; search returns nothing | As expected | Pass | None |
| S04 | T3/T4 | Receptionist tries clinical routes (no UI path; confirm no tile/button) | No access; `ACCESS_DENIED` audit if a call is attempted | As expected | Pass | None |
| S05 | T3 | Nurse opens patient not on care team | Denied and audited (`CARE_RECORD_ACCESS` / `DENIED`) | As expected | Pass | None |
| S06 | T2 | Pull the DB from an emulator (`adb exec-out run-as com.hospice.app cat databases/hospice.db`) and inspect with sqlite3 | Patient phone / next-of-kin and all clinical text start with `enc1:`; password hashes salted | As expected | Pass | None |
| S07 | T6 | Use the app with `adb logcat` open | No patient data, passwords or tokens in logs | Not executed | Not run | adb-based check not performed; verify before release |
| S08 | T7 | Leave app idle; press Recents | Session expires after 10 min; thumbnail blank (FLAG_SECURE); screenshots blocked | As expected | Pass | None |
| S09 | T8 | Perform actions; open audit log as admin | Entries present, no secrets / clinical text | As expected | Pass | None |
| S10 | T9 | Install release APK; decompile with `apkanalyzer`/jadx | No hard-coded keys; code shrunk; signed | Not executed | Not run | adb-based check not performed; verify before release |
| S11 | - | Try backup: `adb backup` / cloud backup | No app data extracted | Not executed | Not run | adb-based check not performed; verify before release |
| S12 | T11 | Check release build for demo accounts | Only bootstrap admin exists | As expected | Pass | None |

## White-box review checklist (code inspection)
| Area | File(s) | Checked | Finding |
|---|---|---|---|
| Authentication logic | `AuthRepository.kt`, `PasswordHasher.kt` | | |
| Database queries | `*Daos.kt` (all bind parameters) | Yes (code reading) | No raw or string-built SQL found; all queries use bound parameters |
| RBAC | `Permissions.kt`, `AccessControl.kt`, repositories | Yes (code reading) | Every public repository method checks a permission; only internal seeding helpers (`createAccountUnchecked`, `insertUnchecked`, `assignUnchecked`) skip it |
| Encryption | `CryptoManager.kt`, repositories | | |
| Input validation | `Validators.kt` | | |
| Error handling | `mapFailure` in `PatientRepository.kt` | | |

## Design-time observations (from code authoring, to be confirmed by testing)
- Searching patients uses `LIKE` with user text: `%` and `_` act as wildcards (widens results, no injection). Consider escaping.
- Changing password is rate-limited through the shared lockout counter; the bootstrap admin password is public in the README for demo purposes and must be changed on first real use.
- Patient names/IDs/DOB are not encrypted (needed for search); an attacker with the database file can read them. See `security-design.md`.
