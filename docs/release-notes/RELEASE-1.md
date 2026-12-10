# Release 1 – Patient Registration and Basic Security (v1.0.0)

## Features
- Login / logout, in-memory session with 10-minute idle timeout, lockout after 5 failed attempts
- PBKDF2-HMAC-SHA256 salted password hashing; password policy for new accounts
- Patient registration (ID, name, DOB, gender, contact, next of kin, admission date, care team)
- Patient list, search by name/ID, profile view, edit
- Duplicate patient ID rejected (unique index + repository check)
- Staff and account management for Administrators (create, deactivate/reactivate)
- Basic RBAC enforced in the data layer (`AccessControl`) and UI
- Input validation (`Validators`) and parameterised Room queries
- Tables: `roles`, `users`, `staff`, `patients`
- Synthetic demo data in debug builds only

## Tests
Unit tests: `ValidatorsTest`, `RbacTest`.

## Evidence to capture
Login, registration, patient list, profile, database records (synthetic), commits and this release page.
