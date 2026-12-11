# Performance Testing

Method: the actions below were timed by hand on a vivo V60 Pro (physical Android phone), debug build, using a phone stopwatch / screen recording. Each action was repeated three times. The data set was the five synthetic demo patients created by the debug seeder; the planned 1,000-patient and 200-note data sets were **not** tested (the app has no bulk seeder), so results do not show behaviour at scale. Times were judged to the nearest second, and every run was reported as under one second, so exact figures were not recorded.

| Measurement | Target (NFR5) | Run 1 | Run 2 | Run 3 | Notes |
|---|---|---|---|---|---|
| Cold start to login screen | < 3 s | < 1 s | < 1 s | < 1 s | Met |
| Login (PBKDF2 210k iterations) | < 1.5 s | < 1 s | < 1 s | < 1 s | Met; deliberately slow hashing is not noticeable on this phone |
| Patient list load (5 patients) | < 1 s | < 1 s | < 1 s | < 1 s | Small data set, not 1,000 rows |
| Patient search keystroke to result | < 0.5 s | < 1 s | < 1 s | < 1 s | Stopwatch cannot resolve 0.5 s; no delay noticed |
| Open patient profile | < 0.5 s | < 1 s | < 1 s | < 1 s | Stopwatch cannot resolve 0.5 s; no delay noticed |
| Care records load (decrypting) | < 1 s | Not measured | Not measured | Not measured | Not timed |
| Audit log screen | < 1 s | < 1 s | < 1 s | < 1 s | Small number of rows |

## Analysis
- All timed actions completed in under one second with the small data set, so the stated targets were met where they could be measured.
- Hand timing cannot confirm the 0.5 s targets, and the results say nothing about 1,000 patients or 200 notes. Scaling behaviour, including the cost of AES-GCM decryption on list screens, remains untested.
- No index changes were made. With real volumes, search and list queries should be re-measured before any claim about scalability.
