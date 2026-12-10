# Video Script (about 7 minutes)

Record the phone screen, talk over it. Turn on Do Not Disturb first. Synthetic data only.
Debug build allows recording; release build has FLAG_SECURE.

## 1. Intro (0:00-0:30)
**Show:** login screen.
**Say:** "This is the Secure Hospice Management App for a hospice in Leeds. It is built in Kotlin with Jetpack Compose and Room, and it protects sensitive patient data with role-based access control, encryption, input validation and audit logging. It was delivered as Release 0 to Release 4, each tagged on GitHub. All data you see is synthetic."

## 2. Authentication (0:30-1:30)
**Show:** type `nurse.jones` with a wrong password.
**Say:** "A wrong password gives a generic message, so an attacker cannot tell whether the username exists."
**Show:** fail five times.
**Say:** "After five failed attempts the account locks for five minutes. Passwords are stored as salted PBKDF2 hashes, never in plain text."
**Show:** log in as `admin` / `Admin#2026demo`.

## 3. Administrator: least privilege (1:30-2:30)
**Show:** admin dashboard (3 tiles), then Staff.
**Say:** "The administrator manages accounts but has no access to patient or clinical data, which is least privilege."
**Show:** Staff > + > try a weak password such as `password`.
**Say:** "The password policy rejects weak passwords: at least 12 characters with upper, lower, digit and symbol."
**Show:** Audit log.
**Say:** "Every login, failure and sensitive action is recorded with who, what and when, but never passwords or clinical text." Log out.

## 4. Receptionist (2:30-3:30)
**Show:** log in as `reception.lee` / `Demo#Passw0rd!`.
**Say:** "The receptionist registers patients and books appointments."
**Show:** Patients > + > enter bad phone `abc` > validation error > fix and save.
**Say:** "Input is validated before it reaches the database. Queries are parameterised, so injection is not possible."
**Show:** register `P-1001` again > duplicate rejected. Open a patient profile.
**Say:** "There is no clinical record button here. The receptionist cannot see clinical notes."
**Show:** Appointments > book one > book an overlapping slot with the same clinician > conflict message.

## 5. Nurse and need-to-know (3:30-5:00)
**Show:** log out, log in as `nurse.jones`. Open My patients.
**Say:** "Clinical data needs two things: the right role, and membership of that patient's care team. The nurse only sees assigned patients."
**Show:** open a patient > care records > add a note > add an observation > enter temperature `99` > rejected > enter `36.8` > saved.
**Say:** "Clinical text is encrypted with AES-256-GCM, using a key held in the Android Keystore."
**Show:** edit the care plan twice and show versions.
**Say:** "Care plans are versioned so history is preserved."
**Show:** Visits > record a visit.

## 6. Other roles (5:00-5:30)
**Show:** log in as `hca.brown`, show the narrower access. Optionally `dr.patel`.
**Say:** "Healthcare assistants and doctors get different permissions from the same matrix."

## 7. Encryption evidence (5:30-6:15)
**Show (Android Studio):** App Inspection > Database Inspector > `patients` and `care_records`.
**Say:** "Phone numbers, next of kin and clinical content are stored as ciphertext starting enc1. Someone copying the database file cannot read them."

## 8. Engineering and testing (6:15-6:50)
**Show:** GitHub tags v0.0.0 to v4.0.0, `docs/testing`, unit tests (26 passing), GitHub Actions run if available.
**Say:** "Each release was built on a feature branch, merged and tagged. There are automated unit tests for validation, RBAC and appointment conflicts, plus documented functional, security, usability and performance tests."

## 9. Evaluation and close (6:50-7:20)
**Say:** "Limitations: no multi-factor authentication, data is local only, names and dates of birth are not encrypted so they can be searched, and the audit log is local. A cloud service was investigated, but no real data should leave the device without a data protection impact assessment. Future work includes MFA, whole-database encryption and a tamper-proof remote audit log. Thank you."

## Checklist before recording
- [ ] Uninstall and reinstall the app for a clean demo database
- [ ] Rehearse the lockout so it happens quickly
- [ ] Do not change the demo passwords on the recorded run
- [ ] Do not show real names, numbers or notifications
