# Secure Hospice Management Application: Assessment Report

## 1. Introduction and project overview

Hospices hold some of the most sensitive information in healthcare: diagnoses, care plans and observations about people near the end of life, together with their families' contact details. This report describes a Secure Hospice Management Application built for a fictional hospice in Leeds. It is an Android application written in Kotlin with Jetpack Compose and Room, supporting patient registration, staff management, appointments, visits and electronic care records for five roles: Administrator, Doctor/Clinician, Nurse, Healthcare Assistant and Receptionist.

The work was delivered as Release 0 (design and documentation) and Releases 1 to 4 (implementation). Each release was developed on a feature branch, merged to `main` and tagged `v0.0.0` to `v4.0.0` in GitHub (https://github.com/LateefbGit/secure-hospice-app). Only synthetic data was used throughout. Supporting evidence is organised by release in the repository: documents under `docs/`, screenshots and exported evidence under `screenshots/` and `evidence/`, and a recorded demonstration video submitted alongside this report.

## 2. Requirements and security analysis

Functional requirements covered secure login, patient registration and search, staff and account management, appointment scheduling with conflict detection, visit recording, care records, observations and audit logging. Non-functional requirements stressed security, usability on a phone and acceptable response times. Health data is special-category personal data, so the UK GDPR and the Data Protection Act 2018 shaped decisions on minimisation, access and cloud use.

I produced a STRIDE-based threat analysis (Shostack, 2014) with eleven threats: credential guessing, theft of a device or database file, staff misusing privileges, access to records outside a care relationship, SQL injection, sensitive data in logs, unattended sessions, repudiation, tampering with the APK, cloud misconfiguration, and default credentials left in production. Each threat was mapped to a control in `docs/security-design.md`. Threats were rated by likelihood and impact so that effort went first to the highest risks, notably a lost or stolen device and staff viewing records they had no reason to open.

Two principles guided the design. Least privilege means each role holds only the permissions its work needs: the receptionist cannot read clinical notes, and the administrator manages accounts but cannot see patient data. Need-to-know goes further: clinical records require both the right permission and membership of that patient's care team. These rules were written as acceptance criteria before any code existed.

## 3. System design and architecture

The application uses three layers: Compose screens and navigation, repositories, and Room data-access objects over SQLite. The key decision is that authorisation is enforced in the repository layer, through `AccessControl.require(permission)`, rather than only by hiding buttons. A user-interface defect therefore cannot expose data. The permission matrix follows the role-based access control model (Ferraiolo et al., 2001). Sessions are held only in memory and expire after ten minutes of inactivity. Failures are converted into user-safe messages in one place, so an exception never shows internal details to the user, and decryption errors are handled without crashing or revealing content. Dependencies are supplied by a small service locator rather than a framework such as Hilt: it is easier to read at this project size, although it makes components slightly harder to test in isolation.

The database has fourteen tables, including separate care-team and visit-staff assignments. Care plans are stored as versions, so history is preserved.

Several trade-offs were deliberate. I encrypted sensitive fields (contact details, next of kin, care notes, plans, symptoms and observations) with AES-256-GCM, using a non-exportable Android Keystore key (Android Developers, n.d.), instead of encrypting the whole database. Names, patient numbers and dates of birth stay readable so search and sorting stay simple, at the cost that a stolen database file reveals them. Whole-database encryption would close that gap but adds a dependency and overhead. Passwords use salted PBKDF2-HMAC-SHA256 (Turan et al., 2010), which is built into the platform; Argon2 would resist GPU attacks better but needs a third-party library.

## 4. Implementation and release progression

**Release 0 (v0.0.0)** produced requirements, user stories, acceptance criteria, architecture and database design, the threat analysis, security design and release plan.

**Release 1 (v1.0.0)** added patient registration, search and profiles, and authentication: salted hashes, a lockout of five minutes after five failed attempts, and a password policy requiring twelve characters with upper case, lower case, a digit and a symbol. Validation covers every input, and administrators can create and deactivate staff accounts.

**Release 2 (v2.0.0)** added appointments with conflict detection, using half-open time intervals so back-to-back bookings are allowed, and visits with staff assignment. It introduced the permission matrix, encryption of contact fields, `FLAG_SECURE` in release builds and disabled backups.

**Release 3 (v3.0.0)** added care records, versioned care plans, symptoms and observations with validated ranges, and care-team assignment with a "My patients" list. Clinical text is encrypted before storage.

**Release 4 (v4.0.0)** added an append-only audit log recording logins, failures, lockouts, denials and data changes, but never passwords or clinical text. It also added change-password, user-safe error mapping, release hardening (code shrinking, log stripping and signing through an untracked keystore file) and a GitHub Actions workflow. It also contains the cloud investigation.

Development followed a feature-branch workflow with `--no-ff` merges, annotated tags and descriptive commits. Fixes made after testing, described below, are on `main` and `v4.0.0` points to the final commit.

## 5. Testing and security evaluation

Twenty-six JUnit tests cover validators, the permission matrix and the conflict detector; all pass. Twenty functional test cases (TC01 to TC20) were run on a physical Android phone (a vivo V60 Pro) using synthetic accounts, and all passed. They included the brief's black-box questions: a receptionist can register a patient; a nurse can open an assigned patient's records; a receptionist cannot reach clinical information; and overlapping appointments are rejected.

Security tests covered lockout, injection-style input in text fields, role boundaries and need-to-know denial, session expiry, and inspection of the stored database with Android Studio's Database Inspector, which showed protected fields as `enc1:` ciphertext rather than readable text. Reading the code, every data-access query uses bound parameters, and the only methods that skip a permission check are the internal seeding helpers used for the first-run administrator and the debug-only demo data. The audit log recorded the sign-ins, failures and actions performed. Results are in `docs/testing/`, and screenshots and the video are in the evidence folders. Each case recorded its expected result, actual result, status and action taken, so a failure would have been traceable to a fix.

Testing also found a usability defect: the on-screen keyboard covered form fields. It was fixed by adding keyboard-aware padding (commit `9541807`). A design decision was also revised: `FLAG_SECURE` now applies to release builds only, so debug builds containing synthetic data can be recorded for evidence.

Not every claim could be tested. I did not test on a rooted device, did not run a professional penetration test, and did not benchmark performance with large datasets.

## 6. Deployment and discussion

Release builds are signed using credentials read from a git-ignored `keystore.properties` file, so secrets never enter the repository; `docs/deployment.md` describes the process and verification steps. The CI workflow runs unit tests, lint and a debug build on each push.

The cloud investigation assessed Firebase Authentication, Firestore and Storage. They would add multi-factor authentication and synchronisation, but a cloud provider becomes a data processor. Real use would need a data protection impact assessment, a processing agreement, a UK or EU region, security rules that replicate the role model, and client-side encryption so the provider cannot read clinical content. I therefore recommended against integration for now and kept the application local-first.

Limitations remain. Data lives on one device with no synchronisation or backup. There is no multi-factor authentication. Names and dates of birth are unencrypted. The audit log is local, so someone with device access could remove it. The PBKDF2 iteration count is lower than current guidance (OWASP Foundation, n.d.). The lockout can be used to deny service to a user, doctors can assign themselves to care teams, which is audited but not prevented, and the database uses destructive migration, which is acceptable for synthetic data only. Future work would add Argon2, whole-database encryption, multi-factor authentication, a remote tamper-evident audit log, emergency "break-glass" access and automated interface tests. Each of these is a trade-off rather than an oversight: for example, break-glass access helps a clinician in an emergency but weakens need-to-know unless every use is reviewed.

## 7. Conclusion

The application meets its core aims: five role-based access levels, field-level encryption, validated input, audit logging and a documented release history from design to a signed build. Its strongest feature is layered authorisation, with permissions and care-team membership enforced beneath the interface. Its main weaknesses are the single-device design and unencrypted identifying fields, both traded for simplicity and searchability. Further work should address them before any real clinical use. The project also showed that security is easier to build in early: because permissions, validation and audit hooks lived in one layer from Release 1, later releases could add clinical features without reopening the access model. Writing the threat analysis first, rather than adding controls afterwards, made the later design choices easier to justify.

## References

Android Developers. (n.d.). *Android Keystore system*. https://developer.android.com/privacy-and-security/keystore

Data Protection Act 2018, c. 12. https://www.legislation.gov.uk/ukpga/2018/12/contents

Ferraiolo, D. F., Sandhu, R., Gavrila, S., Kuhn, D. R., & Chandramouli, R. (2001). Proposed NIST standard for role-based access control. *ACM Transactions on Information and System Security, 4*(3), 224–274. https://doi.org/10.1145/501978.501980

OWASP Foundation. (n.d.). *Password storage cheat sheet*. https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html

Shostack, A. (2014). *Threat modeling: Designing for security*. Wiley.

Turan, M. S., Barker, E., Burr, W., & Chen, L. (2010). *Recommendation for password-based key derivation: Part 1: Storage applications* (NIST Special Publication 800-132). National Institute of Standards and Technology. https://doi.org/10.6028/NIST.SP.800-132
