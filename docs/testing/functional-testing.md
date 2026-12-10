# Functional Testing

Fill in **Actual result**, **Status** and **Action taken** while executing each test. Entries are intentionally blank: results have not been recorded yet.

Accounts: see README (synthetic). Debug build.

| Test ID | Release | Scenario | Steps | Expected result | Actual result | Status | Action taken |
|---|---|---|---|---|---|---|---|
| TC01 | 1 | Login with valid credentials | Sign in as `admin` | Dashboard for Administrator shown | | | |
| TC02 | 1 | Login with incorrect password | Sign in as `admin` with a wrong password | Generic error; no session | | | |
| TC03 | 1 | Register a patient | Receptionist: Patients > + > fill valid data > Save | Patient saved and listed | | | |
| TC04 | 1 | Register duplicate patient ID | Register `P-1001` again | Rejected: "A patient with this ID already exists." | | | |
| TC05 | 2 | Schedule appointment | Receptionist: Appointments > + > valid data | Appointment saved and listed on its date | | | |
| TC06 | 2 | Schedule conflicting appointment | Book clinician 10:00-11:00, then 10:30-11:30 same clinician | Conflict message; not saved | | | |
| TC07 | 3 | Create care record | Nurse: My patients > P-1001 > Open care records > add note | Record saved with timestamp and author | | | |
| TC08 | 3 | Receptionist accesses clinical notes | Receptionist opens a patient profile | No "Open care records" button; no clinical data shown | | | |
| TC09 | 3 | Nurse accesses assigned patient | Nurse opens P-1001 care records | Access granted | | | |
| TC10 | 1 | Logout | Press Log out | Login screen; Back does not reopen dashboard | | | |
| TC11 | 3 | Nurse accesses non-assigned patient | Nurse opens care records for P-1004 (not on team) | "Access denied ... not on this patient's care team" | | | |
| TC12 | 1 | Lockout | 5 wrong passwords for `nurse.jones` | Account locked message; correct password refused during lockout | | | |
| TC13 | 1 | Session timeout | Sign in, leave idle > 10 minutes | Returned to login | | | |
| TC14 | 1 | Input validation | Register patient with DOB in the future / phone "abc" | Clear validation message; nothing saved | | | |
| TC15 | 2 | Visit recording | Nurse: Visits > + > patient, staff, date | Visit listed; status can be marked Completed/Missed | | | |
| TC16 | 3 | Care plan versioning | Edit care plan twice | Versions 1 and 2 listed; current shows latest | | | |
| TC17 | 3 | Observation validation | Temperature "99" | Rejected with range message | | | |
| TC18 | 1 | Admin creates account | Admin: Staff > + > valid data | Account created; weak password rejected | | | |
| TC19 | 4 | Change password | Change password with wrong current password | Rejected; correct flow succeeds and old password stops working | | | |
| TC20 | 4 | Audit log | Admin: Audit log after TC01-TC19 | Entries for logins, patient/appointment/care actions, denials; no passwords or clinical text | | | |

## Unit test run
| Date | Command | Tests run | Passed | Failed | Notes |
|---|---|---|---|---|---|
| | `gradle testDebugUnitTest` | | | | |
