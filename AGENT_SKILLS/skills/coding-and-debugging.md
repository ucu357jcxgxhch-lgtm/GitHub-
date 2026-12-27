# Skill: coding and debugging

1. Reproduce or isolate the issue before changing code.
2. Read the complete relevant function and its callers; understand data flow and lifecycle.
3. Identify the root cause, not just the visible symptom.
4. Make the smallest maintainable patch. Preserve public APIs and existing features unless the user explicitly requests a change.
5. Handle nulls, errors, cancellation, timeouts, resource disposal, and lifecycle transitions.
6. Avoid hard-coded secrets, endpoints, model names, and device-specific paths; use validated configuration.
7. Add or update tests for the bug and important edge cases.
8. Review the final diff for unrelated changes, unsafe permissions, and accidental secret exposure.
9. Explain what changed and what remains unverified.

Do not fabricate compiler output or say an issue is fixed until the relevant test/build passes.
