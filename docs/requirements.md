# Requirements – Secure Hospice Management Application

East-West Software Development Company – client: a hospice in Leeds. **All data used in development and testing is synthetic.**

## 1. Scope
An Android application (Kotlin, Jetpack Compose, Room) for secure management of patients, staff, appointments, visits and electronic care records.

## 2. Modules
| Module | Main functionality |
|---|---|
| Authentication | Login, logout, session management |
| Staff management | Register and manage staff |
| Patient management | Register and manage patients |
| Appointments | Schedule and manage appointments, conflict detection |
| Visit management | Record and coordinate visits |
| Care records | Symptoms, observations, care notes, care plans |
| Security | RBAC, encryption, validation, audit logging |
| Local database | Room persistence |

## 3. Roles and permissions (least privilege, need-to-know)
| Role | Permissions |
|---|---|
| Administrator | Manage staff, accounts and system configuration; view audit log. No routine clinical access. |
| Doctor/Clinician | Access authorised patient records and care plans; appointments and visits |
| Nurse | Manage assigned patients, observations and care notes; visits |
| Healthcare Assistant | Permitted care information; record assigned observations |
| Receptionist | Patient registration and appointments. **No access to clinical care notes.** |

## 4. Functional requirements
| ID | Requirement | Release |
|---|---|---|
| FR1 | Users sign in with username and password; invalid attempts are rejected | 1 |
| FR2 | Users can log out; sessions expire after inactivity | 1 |
| FR3 | Register a patient (ID, name, DOB, gender, contact, next of kin, admission date, care team) | 1 |
| FR4 | View, search and edit patients; view patient profile | 1 |
| FR5 | Reject duplicate patient IDs | 1 |
| FR6 | Administrators register and manage staff and accounts | 1 |
| FR7 | Schedule, update, cancel and list appointments | 2 |
| FR8 | Detect overlapping appointments for the same clinician | 2 |
| FR9 | Record visits (staff, date, status) and view history | 2 |
| FR10 | Enforce RBAC at UI and data layers | 2 |
| FR11 | Create, view and update care records, symptoms, observations, care plans | 3 |
| FR12 | Assign clinicians to patients; view assigned patients | 3 |
| FR13 | Search/filter care records; timestamps on create/update | 3 |
| FR14 | Audit log of security-relevant events | 4 |
| FR15 | Cloud service investigation/integration | 4 |
| FR16 | Signed release APK and deployment documentation | 4 |

## 5. Non-functional requirements
| ID | Category | Requirement |
|---|---|---|
| NFR1 | Security | Passwords stored only as salted PBKDF2 hashes; clinical data encrypted at rest using Android Keystore keys |
| NFR2 | Security | All input validated; only parameterised queries (Room) |
| NFR3 | Privacy | UK GDPR / DPA 2018 – data minimisation, confidentiality, no sensitive data in logs |
| NFR4 | Privacy | Cloud backup/device transfer of app data disabled; screenshots blocked |
| NFR5 | Performance | Screens load within 1 s for up to 1,000 synthetic patients |
| NFR6 | Usability | Clear error messages; accessible labels and contrast; empty/loading states |
| NFR7 | Reliability | Data persists across restarts; errors never crash or leak details |
| NFR8 | Maintainability | Layered architecture (UI / repository / data / security); unit-tested logic |
| NFR9 | Compatibility | Android 8.0 (API 26) and above |
