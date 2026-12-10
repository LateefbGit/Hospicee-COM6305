# Database Design (Room / SQLite)

## Tables by release
| Release | Tables |
|---|---|
| 0–1 | `roles`, `users`, `staff`, `patients` |
| 2 | `appointments`, `appointment_status`, `visits`, `staff_assignments` |
| 3 | `care_records`, `care_plans`, `symptoms`, `observations`, `care_team_assignments` |
| 4 | `audit_log` (append-only) |

## Core columns
- **roles**(id PK, name UNIQUE)
- **users**(id PK, username UNIQUE, passwordHash, salt, roleId FK→roles, active, failedAttempts, lockedUntilMillis)
- **staff**(id PK, userId FK→users, firstName, surname, jobTitle, email)
- **patients**(id PK, patientNumber UNIQUE, firstName, surname, dateOfBirth, gender, phone, nextOfKinName, nextOfKinPhone, admissionDate, createdAtMillis)
- **appointments**(id PK, patientId FK, clinicianId FK→staff, startMillis, endMillis, purpose, statusId FK)
- **visits**(id PK, patientId FK, visitDateMillis, status) – staff are linked through `staff_assignments`
- **care_records**(id PK, patientId FK, authorId FK→staff, type, encryptedContent, createdAt, updatedAt)
- **audit_log**(id PK, timestamp, actorUserId, action, targetType, targetId, outcome) — no passwords/clinical text

## Relationships
```
roles 1──* users 1──1 staff
patients 1──* appointments *──1 staff(clinician)
patients 1──* visits *──1 staff
patients 1──* care_records, care_plans, symptoms, observations
patients *──* staff via care_team_assignments / staff_assignments
```

## Integrity and protection
- Foreign keys and unique indexes (username, patientNumber) enforce integrity and reject duplicates.
- Only DAO `@Query` with bound parameters is used (no string-built SQL).
- Sensitive clinical columns are stored as AES-GCM ciphertext (Keystore-backed key) from Release 3.
- Data minimisation: only fields required for care/administration are stored.

## Final schema notes (v4.0.0, Room database version 5)
- `appointments.statusId` references `appointment_status` (1 Scheduled, 2 Cancelled, 3 Completed).
- `staff_assignments` links staff to **visits**; `care_team_assignments` links staff to **patients** and drives need-to-know access to clinical data.
- `care_plans` stores one row per version (`UNIQUE(patientId, version)`), preserving plan history.
- Encrypted columns (AES-256-GCM, `enc1:` prefix): `patients.phone`, `patients.nextOfKinName`, `patients.nextOfKinPhone`, `care_records.encryptedContent`, `care_plans.encryptedPlan`, `symptoms.encryptedDescription`, `observations.encryptedValue`.
- `fallbackToDestructiveMigration` is enabled for development only (synthetic data); production would require explicit migrations.
