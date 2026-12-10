# Functional Testing

Executed on a physical Android phone (debug build, synthetic demo accounts) on 10 December 2026. Device: vivo V60 Pro (physical Android phone). Tester: the project author. "As expected" means the behaviour matched the Expected result column; defects found along the way are in `bug-report.md`.

Accounts: see README (synthetic). Debug build.

| Test ID | Release | Scenario | Steps | Expected result | Actual result | Status | Action taken |
|---|---|---|---|---|---|---|---|
| TC01 | 1 | Login with valid credentials | Sign in as `admin` | Dashboard for Administrator shown | As expected | Pass | None |
| TC02 | 1 | Login with incorrect password | Sign in as `admin` with a wrong password | Generic error; no session | As expected | Pass | None |
| TC03 | 1 | Register a patient | Receptionist: Patients > + > fill valid data > Save | Patient saved and listed | As expected | Pass | None |
| TC04 | 1 | Register duplicate patient ID | Register `P-1001` again | Rejected: "A patient with this ID already exists." | As expected | Pass | None |
| TC05 | 2 | Schedule appointment | Receptionist: Appointments > + > valid data | Appointment saved and listed on its date | As expected | Pass | None |
| TC06 | 2 | Schedule conflicting appointment | Book clinician 10:00-11:00, then 10:30-11:30 same clinician | Conflict message; not saved | As expected | Pass | None |
| TC07 | 3 | Create care record | Nurse: My patients > P-1001 > Open care records > add note | Record saved with timestamp and author | As expected | Pass | None |
| TC08 | 3 | Receptionist accesses clinical notes | Receptionist opens a patient profile | No "Open care records" button; no clinical data shown | As expected | Pass | None |
| TC09 | 3 | Nurse accesses assigned patient | Nurse opens P-1001 care records | Access granted | As expected | Pass | None |
| TC10 | 1 | Logout | Press Log out | Login screen; Back does not reopen dashboard | As expected | Pass | None |
| TC11 | 3 | Nurse accesses non-assigned patient | Nurse opens care records for P-1004 (not on team) | "Access denied ... not on this patient's care team" | As expected | Pass | None |
| TC12 | 1 | Lockout | 5 wrong passwords for `nurse.jones` | Account locked message; correct password refused during lockout | As expected | Pass | None |
| TC13 | 1 | Session timeout | Sign in, leave idle > 10 minutes | Returned to login | As expected | Pass | None |
| TC14 | 1 | Input validation | Register patient with DOB in the future / phone "abc" | Clear validation message; nothing saved | As expected | Pass | None |
| TC15 | 2 | Visit recording | Nurse: Visits > + > patient, staff, date | Visit listed; status can be marked Completed/Missed | As expected | Pass | None |
| TC16 | 3 | Care plan versioning | Edit care plan twice | Versions 1 and 2 listed; current shows latest | As expected | Pass | None |
| TC17 | 3 | Observation validation | Temperature "99" | Rejected with range message | As expected | Pass | None |
| TC18 | 1 | Admin creates account | Admin: Staff > + > valid data | Account created; weak password rejected | As expected | Pass | None |
| TC19 | 4 | Change password | Change password with wrong current password | Rejected; correct flow succeeds and old password stops working | As expected | Pass | None |
| TC20 | 4 | Audit log | Admin: Audit log after TC01-TC19 | Entries for logins, patient/appointment/care actions, denials; no passwords or clinical text | As expected | Pass | None |

## Unit test run
| Date | Command | Tests run | Passed | Failed | Notes |
|---|---|---|---|---|---|
| 2026-12-10 | Android Studio: Run tests in `app/src/test` | 26 | 26 | 0 | ValidatorsTest, RbacTest, ConflictDetectorTest |
