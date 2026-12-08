# Release Plan

| Release | Tag | Title | Contents |
|---|---|---|---|
| 0 | v0.0.0 | Requirements and Secure Design | Requirements, user stories, acceptance criteria, architecture, DB design, threat analysis, security design, project skeleton (Compose, Room, navigation, login, dashboard) |
| 1 | v1.0.0 | Patient Registration and Basic Security | Login/logout, session, password hashing, patient CRUD + search + profile, basic RBAC, tables Users/Staff/Patients/Roles |
| 2 | v2.0.0 | Appointments and Core Security | Appointments, conflict detection, visits, full RBAC, encryption of sensitive data, tables Appointments/Visits/AppointmentStatus/StaffAssignments |
| 3 | v3.0.0 | Care Records and Advanced Functionality | Care records, symptoms, observations, care plans, care team, history, advanced data protection, key management |
| 4 | v4.0.0 | Advanced Security and Assurance | Audit logging, Keystore key management, cloud investigation, signed release APK, CI (GitHub Actions), UI polish, full testing |

## Workflow per release
Issue → feature branch → code → test → commit → push → Pull Request → merge → tag → GitHub Release (with screenshots/evidence).

## Testing schedule
Unit tests with each feature; functional (TC01–TC10), security, usability and performance testing documented in `docs/testing/` and completed by Release 4.

## Deliverables
1,500-word report (PDF), demonstration video, repository link, source ZIP, release evidence (0–4), testing and evaluation evidence.
