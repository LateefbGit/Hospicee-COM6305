# Security Design

## Legal and governance context
- **UK GDPR and Data Protection Act 2018**: health data is *special category data*. Lawful basis: provision of health care (Art. 6(1)(e)/(b) with Art. 9(2)(h)). Principles applied: lawfulness, purpose limitation, **data minimisation**, accuracy, storage limitation, integrity & confidentiality, accountability.
- Common law duty of confidentiality and NHS information-governance good practice (need-to-know, Caldicott principles) guide access rules.
- A DPIA would be required before processing real patient data or adopting a cloud processor.
- **Only synthetic data is used in this project.**

## Controls
| Area | Design |
|---|---|
| Authentication | Username + password; PBKDF2-HMAC-SHA256, per-user random salt, 210,000 iterations; constant-time compare; generic error messages; lockout after 5 failed attempts for 5 min |
| Password policy | ≥ 12 characters, upper/lower/digit/symbol; enforced on account creation |
| Session | In-memory only; 10-minute idle timeout; logout clears session; navigation guard |
| Authorisation | Role → permission matrix (`Rbac`); checked in UI and repositories; assignment-based need-to-know for clinical data |
| Encryption | AES-256-GCM for clinical fields, key generated in Android Keystore (non-exportable); unique IV per value (Releases 3–4) |
| Input validation | Length, format and range checks; Room parameterised SQL |
| Platform hardening | `allowBackup=false`, backup/transfer exclusions, `FLAG_SECURE`, no exported components except launcher |
| Audit logging | Login success/failure, patient/appointment/care-record/staff changes; no secrets or clinical text (Release 4) |
| Error handling | User-safe messages; details never shown or logged with PII |
| Secrets | No keys, passwords or signing keys in the repository (`.gitignore`) |
| Cloud (R4) | Evaluate Firebase Auth/Firestore; EU/UK region, security rules, DPIA, processor agreement |

## Least privilege summary
See the role matrix in `requirements.md` and `Permissions.kt`.

## Implementation status (v4.0.0)
| Control | Status | Where |
|---|---|---|
| PBKDF2 hashing, lockout, policy | Implemented | `PasswordHasher`, `AuthRepository`, `Validators.password` |
| Session: in-memory, 10 min idle, logout, background expiry check | Implemented | `SessionManager`, `MainActivity`, `AppNavigation` |
| RBAC in UI and data layer | Implemented | `Permissions.kt`, `AccessControl`, repositories |
| Need-to-know (care team) for clinical data | Implemented | `ClinicalRepository.requireAssigned` |
| Field encryption with Keystore AES-GCM | Implemented | `CryptoManager` |
| Input validation and parameterised queries | Implemented | `Validators`, DAOs |
| Audit logging | Implemented | `AuditLogger`, `audit_log` |
| FLAG_SECURE, backup/transfer exclusion | Implemented | `MainActivity`, manifest, `data_extraction_rules.xml` |
| Release hardening (R8, log stripping, signing) | Implemented | `proguard-rules.pro`, `app/build.gradle.kts` |
| MFA, whole-database encryption, remote audit sink, certificate pinning | Not implemented | See `evaluation/evaluation.md` |
| Cloud integration | Investigated only | `cloud-investigation.md` |
