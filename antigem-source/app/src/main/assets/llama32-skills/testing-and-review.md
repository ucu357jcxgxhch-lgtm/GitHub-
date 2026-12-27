# Skill: testing and review

1. Define acceptance criteria before implementation.
2. Add unit tests for deterministic logic and widget/integration tests for user-visible flows where practical.
3. Test success, failure, empty input, malformed output, cancellation, and permission-denied paths.
4. Run the narrowest relevant test first, then broader analysis/build checks.
5. Review changed files and inspect the diff; look for regressions and unrelated edits.
6. For CI, inspect the workflow run and logs. A workflow file existing is not proof that a build passed.
7. Report each check as PASS, FAIL, or NOT RUN with evidence.
8. Never invent test counts, APK sizes, workflow status, or device verification.
