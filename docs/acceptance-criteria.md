# Acceptance Criteria (Given / When / Then)

| Story | Criteria |
|---|---|
| US1 | **Given** a valid username/password, **when** I sign in, **then** the dashboard for my role is shown. **Given** a wrong password, **then** a generic "Invalid username or password" is shown and no session starts. After 5 failures the account locks for 5 minutes. |
| US2 | **When** I press Log out, **then** the session ends and the login screen is shown; back navigation does not reopen the dashboard. After 10 minutes idle the session is invalid. |
| US3 | **Given** valid mandatory fields, **when** I save, **then** the patient is stored and appears in the list. **Given** an existing patient ID, **then** the save is rejected with a clear message. Invalid DOB/phone formats are rejected. |
| US4 | Searching by name or patient ID returns matching patients only; selecting one shows the profile. |
| US5 | Only Administrators can create/deactivate accounts; passwords must meet the policy (≥ 12 chars, mixed character classes). |
| US6 | Appointments store patient, clinician, date/time, purpose; they can be edited and cancelled; upcoming ones are listed in time order. |
| US7 | **Given** a clinician booked 10:00–11:00, **when** another appointment 10:30–11:30 is saved, **then** the system reports a conflict and does not save it. Back-to-back (11:00 start) is allowed. |
| US8 | A visit records patient, assigned staff, date and status (Planned/Completed/Missed); previous visits are listed. |
| US9–11 | Authorised roles can create/update care records; every record has created/updated timestamps and author; Healthcare Assistants can add observations but not edit care plans. |
| US12 | **Given** a Receptionist, **when** they attempt to open care notes (UI or direct data call), **then** access is denied and the attempt is audited. |
| US13 | Audit entries (who, what, when, outcome) exist for logins, patient/appointment changes, care-record access and account changes; they contain no passwords or clinical content. |
| US14 | Clinical text columns contain only ciphertext when inspected in the database file; keys live in Android Keystore. |
