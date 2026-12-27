---
name: android-kotlin-build
description: Build and maintain Android, Kotlin, Jetpack Compose, Gradle, NDK and APK projects safely.
---
# Android, Kotlin and Gradle
- Read AGENTS.md and module-specific instructions before editing.
- Preserve module boundaries, version catalogs, namespace, SDK levels, ABI choices, signing rules and generated-code conventions.
- Use structured concurrency; tie coroutines to lifecycle/view-model scopes and propagate cancellation.
- Keep disk, network and CPU-heavy work off the main thread.
- Follow existing Compose state, navigation, accessibility, localization and settings-search conventions.
- Do not add Android permissions without a feature requirement and user-facing explanation.
- Use the repository Gradle wrapper and documented build tasks.
- Distinguish configuration, compilation, unit tests, lint, packaging and device installation.
- Claim an APK exists only after verifying the artifact path and metadata.
