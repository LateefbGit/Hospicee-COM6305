# Release 3 – Care Records and Advanced Functionality (v3.0.0)

## Features
- Electronic care records: care notes (4 types), edit with created/updated timestamps and author
- Symptoms (severity 1-5) and observations (temperature, pulse, blood pressure, respiratory rate, SpO2, pain) with range validation
- Versioned care plans: every update creates a new version; full history visible
- Care-team coordination: assign/remove staff per patient (Doctor, Administrator), "My patients" list, care team shown on the patient profile
- Patient history on the profile: appointment history and visit history
- Search and filter care notes (text + type)
- **Need-to-know access**: clinical data requires BOTH the clinical permission and membership of the patient's care team, enforced in `ClinicalRepository`
- Advanced data protection: all free-text clinical content (notes, plans, symptoms, observation values) encrypted with AES-256-GCM (Android Keystore key); decryption failures never throw or leak details
- No clinical content is written to logs (the app contains no logging of patient data)
- Tables added: `care_records`, `care_plans`, `symptoms`, `observations`, `care_team_assignments`

## Tests
Extended `ValidatorsTest` (observations, severity) and `RbacTest` (care-team permission).

## Evidence to capture
Care records, symptoms and observations, care plan versions, patient history, clinical role permissions (receptionist has no "Open care records"; nurse not on the team gets "Access denied"), unauthorised-access attempt, GitHub release page.
