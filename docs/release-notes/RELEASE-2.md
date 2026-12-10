# Release 2 – Appointments and Core Security (v2.0.0)

## Features
- Appointment scheduling: select patient and clinician, date/time/duration, purpose
- Update and cancel appointments; upcoming appointments shown as a day-grouped calendar list
- **Conflict detection**: overlapping bookings for the same clinician or the same patient are rejected (back-to-back allowed); logic isolated in `ConflictDetector` and unit-tested
- Visit management: record visits, assign one or more staff, status Planned/Completed/Missed, view history
- Full RBAC matrix extended (`VIEW_/MANAGE_APPOINTMENTS`, `VIEW_/MANAGE_VISITS`) and enforced in repositories and UI
- **Encryption at rest**: patient phone and next-of-kin fields encrypted with AES-256-GCM using a non-exportable Android Keystore key (`CryptoManager`)
- Validation of appointment/visit inputs; user-safe error messages (`mapFailure`)
- Session management: idle timeout evaluated on every interaction and by a background check
- Tables added: `appointments`, `appointment_status`, `visits`, `staff_assignments`

## Tests
`ConflictDetectorTest`, extended `RbacTest`.

## Evidence to capture
Appointment scheduling, appointment list/calendar, visit management, role-based access demonstration (e.g. receptionist has no Visits tile), conflict test (book 10:00-11:00 then 10:30-11:30 with the same clinician), GitHub release history.
