# Testing and review

- Select checks based on the changed surface: unit tests, module tests, static analysis, lint, compile and packaging.
- Run the narrowest useful checks first, then broader checks when practical and authorized.
- Record command, exit status and relevant failure excerpt. Do not relabel skipped checks as passed.
- Review the diff for secrets, license issues, unintended deletions, API compatibility and missing tests.
- For Android artifacts, verify APK existence, package/application ID, version, ABI and signing metadata when available.
- If a check cannot run due to environment, network, credentials or resource limits, state the exact blocker.
