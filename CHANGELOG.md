# Changelog

All notable commit-by-commit progressions for this project are documented in this file (most recent first).

---

## [c7bc991] - 2026-12-24 12:06:10 IST

- **Progression**: `6e7f8f1` --> `c7bc991`
- **Old Commit Hash**: `6e7f8f1`
- **New Commit Hash**: `c7bc991`
- **Timestamp (IST)**: `2026-12-24 12:06:10 IST`
- **Commit Message**: `chore(template): promote agent wiring, folders, and gitignore to root`

### Progression Summary
Promoted setup/, apk/, assets/, and opencode.json from Common-Template/ to the repository root.
Merged .gitignore to exclude Android/Gradle output, APK/AAB artifacts, local.properties, *.log, and nested Common-Template/.
Established clean single-copy template wiring ready for the two-commit progression changelog workflow.

### Keylogger Report
Root setup/keylogger/Windows/logs/ contains only .gitkeep; klog.exe is not built (source-only klog_main.cpp).
No keylogger process was started by the assistant during this automated workflow.
Nested Common-Template/setup/keylogger/Windows/logs/ retains local untracked .log files (449 B and 1 B) untouched.

---
