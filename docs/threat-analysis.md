# Threat Analysis (STRIDE)

| ID | Threat | STRIDE | Asset | Likelihood | Impact | Control |
|---|---|---|---|---|---|---|
| T1 | Credential guessing / brute force | Spoofing | Accounts | High | High | PBKDF2 hashing, lockout after 5 failures, password policy, audit of failures |
| T2 | Stolen/lost device exposes database | Info disclosure | Patient data | Medium | Very high | Keystore-backed AES-GCM encryption of clinical data, backups disabled, device lock advised |
| T3 | Staff view records outside their role | Elevation of privilege | Care records | High | High | RBAC at repository + UI, assignment checks, audit of access |
| T4 | Receptionist reads clinical notes | Info disclosure | Care notes | Medium | High | Permission matrix denies `VIEW_CLINICAL_RECORDS` |
| T5 | SQL injection via search/forms | Tampering | Database | Medium | High | Room parameterised queries, input validation and length limits |
| T6 | Sensitive data in logs/crash reports | Info disclosure | PII | Medium | Medium | No PII in logs, generic errors, release build strips debug logging |
| T7 | Unattended unlocked app | Info disclosure | Session | High | Medium | Idle timeout, logout, FLAG_SECURE hides content in recents |
| T8 | Repudiation of changes | Repudiation | Audit trail | Medium | Medium | Audit log (who/what/when) for key events |
| T9 | Tampering with APK / reverse engineering | Tampering | App | Low | Medium | Signed release builds, R8 shrinking, no secrets in code |
| T10 | Cloud misconfiguration (Release 4) | Info disclosure | Cloud data | Medium | High | Least-privilege rules, UK/EU region, DPIA, no real data in cloud trial |
| T11 | Default/seed credentials left in production | Spoofing | Admin account | Medium | High | Seed account is demo-only; force password change before real use (documented) |

Residual risks are evaluated in the final report.

## Residual risk after Release 4 (to be confirmed by testing)
| Threat | Residual risk | Reason |
|---|---|---|
| T1 | Low-Medium | Lockout can be used to deny service to a user; no MFA |
| T2 | Medium | Names, IDs, DOB, appointment times remain unencrypted; a stolen **unlocked** device still exposes data |
| T3 | Medium | Doctors may self-assign to a care team (audited, not blocked) |
| T8 | Medium | Audit log is local and could be removed by someone with device/root access |
| T11 | Medium | Bootstrap admin credentials are documented for demonstration and must be changed |
