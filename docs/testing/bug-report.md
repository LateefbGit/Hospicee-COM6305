# Bug Report Log

Defects found while building and testing on a physical phone.

| Bug ID | Found in | Release | Description | Severity | Root cause | Fix (commit) | Retested |
|---|---|---|---|---|---|---|---|
| BUG-01 | Build / compile | 1 | `FormField` calls failed to compile: the keyboard type was passed positionally into the `modifier` parameter | Medium (blocked build) | Argument order mismatch | Pass `keyboard =` by name (`937009b`) | Yes: build and 26 unit tests pass |
| BUG-02 | Manual testing (phone) | 4 | The on-screen keyboard covered form fields instead of pushing the form up | Medium (usability) | App draws edge-to-edge and the screens ignored the keyboard inset | Added `imePadding()` to the shared scaffold and login screen (`9541807`) | Yes |
| BUG-03 | Manual testing (phone) | 4 | Dashboard header was drawn under the status bar; plain styling | Low (usability) | No status-bar inset padding on the dashboard | Redesigned dashboard with a themed header and inset padding (`b4c35a5`) | Yes |
| BUG-04 | Evidence capture | 4 | Screen recording and screenshots were blocked in debug builds | Low (process) | `FLAG_SECURE` was applied to all builds | Applied to release builds only (`df3b18f`); release behaviour unchanged | Yes |
