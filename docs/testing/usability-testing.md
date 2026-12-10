# Usability Testing

Task-based walk-through. Record time taken, errors and observations per task and tester.

| Task | Role | Target | Time (s) | Errors | Observations / improvements |
|---|---|---|---|---|---|
| Sign in | Any | < 15 s | | | |
| Register a patient | Receptionist | < 90 s | | | |
| Find a patient by surname | Receptionist | < 20 s | | | |
| Book an appointment | Receptionist | < 90 s | | | |
| Record a visit | Nurse | < 90 s | | | |
| Add a care note | Nurse | < 60 s | | | |
| Record an observation | Healthcare Assistant | < 30 s | | | |
| Review the audit log | Administrator | < 30 s | | | |

## Heuristic checklist
- [ ] Every screen has a title and a Back control
- [ ] Empty, loading and error states are shown (list screens, care records)
- [ ] Error messages say what to do next and never expose internals
- [ ] Interactive icons have content descriptions (TalkBack check)
- [ ] Text remains readable with large font size; touch targets >= 48dp
- [ ] Date/time entry format is stated in the label (yyyy-MM-dd, HH:mm)

## Known usability limitations (by design)
Dates and times are typed rather than chosen with pickers; dropdowns are simple menus. Candidate improvements for a future version.
