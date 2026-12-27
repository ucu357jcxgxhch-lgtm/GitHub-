---
name: testing-and-review
description: Select, run and report relevant tests, lint, static checks, build validation and diff review.
---
# Testing and review
- Select checks based on the changed surface: unit tests, module tests, static analysis, lint, compile and packaging.
- Run the narrowest useful checks first, then broader checks when practical and authorized.
- Record the command, exit status and useful failure excerpt.
- Never relabel skipped or continue-on-error checks as passed.
- Review the diff for secrets, license issues, unintended deletions, API compatibility and missing tests.
- For Android artifacts, verify APK existence, application ID, version, ABI and signing metadata when available.
- If a check cannot run because of environment, network, credentials or resource limits, state the exact blocker.
