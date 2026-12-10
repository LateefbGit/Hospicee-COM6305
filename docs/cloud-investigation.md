# Cloud Service Investigation

The brief requires integration of, or investigation into, an appropriate cloud service. This document records the **investigation**. No cloud service is integrated in v4.0.0; the reasons are part of the evaluation.

## Candidate services
| Need | Firebase option | Alternative |
|---|---|---|
| Authentication | Firebase Authentication (email/password, MFA via identity platform) | Self-hosted OIDC (Keycloak), Azure AD B2C |
| Cloud database / sync | Cloud Firestore (security rules, offline cache) | PostgreSQL behind an authenticated REST API |
| Secure storage | Cloud Storage for Firebase | Object storage with server-side encryption |
| API integration | Cloud Functions | Dedicated API on a UK-hosted platform |

## Assessment against the project's requirements
| Criterion | Finding |
|---|---|
| Data protection law | Patient data is special-category data under UK GDPR. A cloud provider becomes a **processor**: a data-processing agreement, a DPIA and a lawful international-transfer mechanism are required before any real data is stored. |
| Data location | Firestore can be pinned to a UK/EU region (e.g. `europe-west2` London). Region cannot be changed later, so it must be chosen up front. |
| Authentication strength | Firebase Auth supports MFA and token revocation, which would improve on the local-only password model. Tokens would need secure storage (Android Keystore / EncryptedSharedPreferences). |
| Access control | Firestore security rules must replicate the RBAC and care-team rules enforced locally; rules errors are a common cause of data exposure and need automated tests (Firebase emulator). |
| Encryption | Data is encrypted in transit and at rest by the provider, but the provider holds the keys. Field-level encryption with client-held keys (as already implemented for clinical text) would be needed to keep content unreadable to the provider; it prevents server-side search. |
| Availability / offline | Hospice staff may work in homes with poor signal: an offline-first design (local Room DB as the source of truth plus background sync) is preferable to cloud-first. |
| Cost / lock-in | Pay-as-you-go pricing; proprietary APIs create vendor lock-in. |

## Recommendation
1. Keep Room as the local source of truth (already implemented).
2. If synchronisation is later needed, add Firebase Authentication with MFA and a UK-region Firestore, syncing **only client-encrypted** clinical fields, after a DPIA and processor agreement.
3. Until then, do not send any patient data off the device. The Android manifest disables cloud backup so data cannot leak via OS backup either.

## Security implications of integrating
- New attack surface: network traffic (enforce TLS, certificate pinning where practical), API keys in `google-services.json` (not secrets, but must be restricted by package name/SHA-1), token theft.
- Account recovery flows become a social-engineering target.
- Audit logs would need to be centralised and protected from tampering.
- Offboarding: leavers must be disabled centrally and tokens revoked.

## Not done / future work
No prototype was built. A spike (Auth + one Firestore collection of synthetic data, with emulator-tested rules) is the suggested next step.
