# Test Plan

All testing uses **synthetic data only**.

## Objectives
Verify functionality, security, usability and performance of the Secure Hospice Management App across Releases 1-4.

## Approach
| Type | Method | Where recorded |
|---|---|---|
| Unit (white-box) | JUnit tests on pure logic: validation, RBAC matrix, conflict detection | Section "Automated tests" below |
| Functional (black-box) | Manual scenarios TC01-TC20 on an emulator/device, using the demo accounts | `functional-testing.md` |
| Security (black-box + white-box) | Manual attacks plus code review of auth, queries, RBAC, encryption, errors | `security-testing.md` |
| Usability | Task-based walk-through with timings and observations | `usability-testing.md` |
| Performance | Seed 1,000 synthetic patients; time list/search/screens | `performance-testing.md` |

## Environment
Android emulator (Medium Phone API 37) and, if available, a physical device. Debug build for demo accounts; release build for deployment checks.

## Entry / exit criteria
- Entry: build succeeds, unit tests pass.
- Exit: all TC items executed, every failure logged in `bug-report.md` with a fix or a documented decision.

## Automated tests (exist in the repository)
| Class | Covers |
|---|---|
| `ValidatorsTest` | names, patient ID, phone, dates, DOB, password policy, usernames, times, observations, severity, injection-style input rejected |
| `RbacTest` | permission matrix: receptionist cannot read clinical data, admin has no clinical access, nurse/assistant limits, care-team permission |
| `ConflictDetectorTest` | overlap, back-to-back, containment, separate bookings, edit-self |

Run: `gradle testDebugUnitTest` or *Run > app > Tests* in Android Studio. **Record the actual pass/fail count in `functional-testing.md` after running.**

## Known gaps in automated coverage
Repository, Room and Compose UI behaviour, `CryptoManager` (needs Android Keystore) and session timing are verified manually or would need instrumented tests (`androidTest`), which are not yet written.
