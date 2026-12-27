---
name: coding-and-debugging
description: Implement features and diagnose bugs with minimal scoped changes, root-cause analysis and regression coverage.
---
# Coding and debugging
- Reproduce the issue or define a failing test before changing code when practical.
- Trace root cause; do not hide errors with broad catches, fake success states or arbitrary delays.
- Make the smallest complete change, follow local style and preserve backward compatibility.
- Handle cancellation, timeouts, retries, offline states and malformed inputs explicitly.
- Keep UI state lifecycle-safe and avoid blocking the main thread.
- Add regression tests for the bug and relevant edge cases.
- Review the complete diff for accidental deletions and generated-file churn.
