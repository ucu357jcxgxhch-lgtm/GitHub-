# Coding and debugging

- Reproduce the issue or define a failing test before changing code when practical.
- Trace root cause; do not hide errors with broad catches, fake success states or arbitrary delays.
- Make the smallest complete change, follow local style and maintain backward compatibility.
- Handle cancellation, timeouts, retries, offline states and malformed inputs explicitly.
- Keep UI state lifecycle-safe; avoid blocking the main thread.
- Add tests for regressions and edge cases. Review the complete diff for accidental deletions and generated-file churn.
- Report exact files changed and checks run.
