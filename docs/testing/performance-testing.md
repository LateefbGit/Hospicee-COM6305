# Performance Testing

Method: temporarily seed 1,000 synthetic patients (debug build) and measure on the emulator/device. Record the device and repeat each measurement three times.

| Measurement | Target (NFR5) | Run 1 | Run 2 | Run 3 | Notes |
|---|---|---|---|---|---|
| Cold start to login screen | < 3 s | | | | |
| Login (PBKDF2 210k iterations) | < 1.5 s | | | | Deliberately slow hashing |
| Patient list load (1,000 rows) | < 1 s | | | | |
| Patient search keystroke to result | < 0.5 s | | | | |
| Open patient profile | < 0.5 s | | | | |
| Care records load (200 notes, decrypting) | < 1 s | | | | AES-GCM per field |
| Audit log screen (300 rows) | < 1 s | | | | |

## Analysis (complete after measuring)
- Cost of encryption on list screens:
- Whether decryption should move off the main flow collector:
- Any index additions needed:
