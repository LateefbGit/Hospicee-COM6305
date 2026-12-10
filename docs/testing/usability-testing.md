# Usability Testing

Task-based walk-through by the project author on a physical phone, 10 December 2026. Tasks were not stopwatch-timed; the tester reported that all were completed easily. Results are as reported by the tester.

| Task | Role | Target | Time (s) | Errors | Observations / improvements |
|---|---|---|---|---|---|
| Sign in | Any | < 15 s | Not timed | None | Completed without difficulty |
| Register a patient | Receptionist | < 90 s | Not timed | None | Completed without difficulty after fix: the keyboard covered fields before BUG-02 was fixed |
| Find a patient by surname | Receptionist | < 20 s | Not timed | None | Completed without difficulty |
| Book an appointment | Receptionist | < 90 s | Not timed | None | Completed without difficulty after fix: the keyboard covered fields before BUG-02 was fixed |
| Record a visit | Nurse | < 90 s | Not timed | None | Completed without difficulty after fix: the keyboard covered fields before BUG-02 was fixed |
| Add a care note | Nurse | < 60 s | Not timed | None | Completed without difficulty after fix: the keyboard covered fields before BUG-02 was fixed |
| Record an observation | Healthcare Assistant | < 30 s | Not timed | None | Completed without difficulty |
| Review the audit log | Administrator | < 30 s | Not timed | None | Completed without difficulty |

## Heuristic checklist
- [ ] Every screen has a title and a Back control
- [ ] Empty, loading and error states are shown (list screens, care records)
- [ ] Error messages say what to do next and never expose internals
- [ ] Interactive icons have content descriptions (TalkBack check)
- [ ] Text remains readable with large font size; touch targets >= 48dp
- [ ] Date/time entry format is stated in the label (yyyy-MM-dd, HH:mm)

## Known usability limitations (by design)
Dates and times are typed rather than chosen with pickers; dropdowns are simple menus. Candidate improvements for a future version.
