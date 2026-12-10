# Secure Hospice Management App

Android application (Kotlin, Jetpack Compose, Room) for secure management of patients, staff, appointments, visits and care records at a hospice. Built for East-West Software Development Company.

> **All data is synthetic.** Never commit real patient data, passwords, API keys or signing keys.

## Status
| Release | Tag | Status |
|---|---|---|
| 0 – Requirements and Secure Design | v0.0.0 | Complete |
| 1 – Patient Registration and Basic Security | v1.0.0 | Complete |
| 2 – Appointments and Core Security | v2.0.0 | Complete |
| 3 – Care Records and Advanced Functionality | v3.0.0 | Complete |
| 4 – Advanced Security and Assurance | v4.0.0 | Complete (see docs/testing for what is still to be verified) |

## Documentation
See [`docs/`](docs) – requirements, user stories, acceptance criteria, architecture, database design, threat analysis, security design, release plan.

## Build
Open in Android Studio (JDK 17+), let Gradle sync, run the `app` configuration.
Demo login (synthetic, local only): `admin` / `Admin#2026demo`.

## Demo accounts (synthetic, debug builds only)
| Username | Role | Password |
|---|---|---|
| `admin` | Administrator | `Admin#2026demo` (bootstrap account, all builds) |
| `dr.patel` | Doctor | `Demo#Passw0rd!` |
| `nurse.jones` | Nurse | `Demo#Passw0rd!` |
| `hca.brown` | Healthcare Assistant | `Demo#Passw0rd!` |
| `reception.lee` | Receptionist | `Demo#Passw0rd!` |

These credentials are fictional and exist only for local demonstration. Never reuse them for real data.
