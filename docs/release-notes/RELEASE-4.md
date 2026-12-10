# Release 4 – Advanced Security and Assurance (v4.0.0)

## Features
- **Audit logging** (`audit_log`, append-only DAO): login success/failure/lockout, logout, session timeout, patient create/update, appointment create/update/cancel, visit changes, staff account create/activate/deactivate, care-record access/create/update, care-plan, symptom, observation and care-team changes, access-denied events, password changes. No passwords, tokens or clinical text are stored. Unknown-username login failures do not record the attempted username.
- Audit log viewer for Administrators
- Change-password screen (policy enforced, current password verified, shares the lockout counter)
- Secure error handling: failures mapped to user-safe messages; decryption failures never throw or leak details
- Release hardening: R8 shrinking, `android.util.Log` calls stripped in release builds, signing via git-ignored `keystore.properties`, versionName 4.0.0
- Cloud service investigation (`docs/cloud-investigation.md`): Firebase Auth/Firestore/Storage assessed against UK GDPR; recommendation documented, no data leaves the device
- GitHub Actions workflow: unit tests, lint, debug build, artifacts
- Deployment documentation (`docs/deployment.md`)
- Testing plan, test case tables, bug log and evaluation documents (`docs/testing/`, `docs/evaluation/`)

## Evidence to capture
Encryption (database file showing `enc1:` values), role-based access tests, audit log screen, security test results, signed release APK and install demo, GitHub Actions run, final release page.
