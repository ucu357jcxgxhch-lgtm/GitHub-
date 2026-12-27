# Android, Kotlin and Gradle

- Read AGENTS.md and module-specific instructions before editing.
- Preserve module boundaries, version catalogs, namespace, SDK levels, ABI choices, signing rules and generated-code conventions.
- Prefer structured concurrency; tie coroutines to lifecycle/view-model scopes and propagate cancellation.
- Keep disk/network/CPU-heavy work off the main thread.
- Follow existing Compose state, navigation, accessibility, localization and settings-search conventions.
- Do not add permissions without a feature requirement and user-facing explanation.
- For builds, use the repository wrapper and documented tasks. Distinguish configuration, compilation, unit tests, lint, packaging and device installation.
- Never claim an APK exists unless the build artifact is produced and its path/metadata verified.
