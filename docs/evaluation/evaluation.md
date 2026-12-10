# Evaluation

> Written from the implementation and design review. Sections marked **[after testing]** must be completed with real results from `docs/testing/`.

## 1. What was achieved
- All five releases implemented as incremental, tagged versions: secure design (R0), patient registration and authentication (R1), appointments/visits with RBAC and field encryption (R2), care records with need-to-know access (R3), audit logging, password change, signing, CI and cloud investigation (R4).
- Defence in depth: UI hides what a role cannot use, but repositories re-check permissions, so a UI bug cannot expose data.
- Clinical free text and patient contact/next-of-kin data are encrypted with a non-exportable Keystore key.

## 2. How the controls protect sensitive information
| Control | Protects against | Residual weakness |
|---|---|---|
| PBKDF2 + salt, lockout, policy | offline cracking, brute force | Lockout is per-account, so it can be abused to lock a victim out (denial of service) |
| RBAC + care-team check | snooping by staff outside their role/team | Doctors can assign themselves to any patient (audited but not prevented) |
| AES-GCM field encryption (Keystore) | lost device / copied database file | Name, ID, DOB, appointment times and audit rows are not encrypted; keys are lost on app reinstall (data unreadable) |
| FLAG_SECURE, backups off | screenshots, OS backup leakage | Does not stop a rooted device or screen-reading malware |
| Audit log | repudiation, misuse investigation | Local table: an administrator with device access could delete the database; no remote tamper-proof copy |
| Parameterised Room queries + validation | SQL injection, malformed data | `LIKE` wildcards in search are not escaped |

## 3. Requirements coverage
FR1-FR14 and FR16 are implemented in code. FR15 (cloud) is an investigation only (`docs/cloud-investigation.md`). NFR5 (performance) and NFR6 (accessibility) are **[after testing]**.

## 4. Limitations
- Single-device, local-only data: no sync, no shared hospice database, no backup (deliberate for privacy, but a real hospice needs both).
- `fallbackToDestructiveMigration` is used for development; production needs explicit Room migrations to avoid data loss.
- Passwords are the only authentication factor; no MFA.
- Demo bootstrap admin password is documented in the README and must be changed on first real use.
- Date/time pickers, pagination and richer search are not implemented.
- Instrumented (UI) tests and CI have not been run yet.

## 5. Challenges (development)
- Gradle/JDK compatibility: Android Studio's bundled JDK 25 and Gradle 9.x are incompatible with AGP 8.13; the project pins Gradle 8.13 and JDK 17.
- Room needs a single row model per joined query; DAO queries were written as explicit joins with aliases to keep decryption in the repository layer.
- Enforcing both permission and care-team membership consistently led to the `requireAssigned` helper.

## 6. Improvements made following testing **[after testing]**
Record here the bugs from `bug-report.md` and the fixes made.

## 7. Technical trade-offs
| Decision | Benefit | Cost |
|---|---|---|
| Encrypt only sensitive fields, not the whole DB | Search/sort by name/ID stays simple and fast | Metadata remains readable on a stolen file; SQLCipher would encrypt everything at a performance/size cost |
| PBKDF2 (platform-provided) instead of Argon2/bcrypt | No third-party dependency | Weaker against GPU attacks than memory-hard hashing |
| In-memory sessions | No token to steal at rest | Re-login after process death |
| Local-first, no cloud | Smallest privacy/legal surface | No collaboration or off-device recovery |
| Service locator instead of Hilt | Simple, readable for the project size | Less testable than constructor injection |

## 8. Future work
Argon2/bcrypt, SQLCipher, MFA, Firebase/other sync with client-side encryption after a DPIA, break-glass emergency access with enhanced auditing, remote tamper-evident audit log, UI tests, pickers and accessibility audit, explicit database migrations.
