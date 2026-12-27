---
name: android-apk-builder
description: Android APK Builder guidance for the AntiGem OpenCode agent.
---

# Android APK Builder

For Android work, inspect Gradle modules, SDK/AGP/Kotlin versions, manifests, flavors, and signing setup first. Preserve min/target SDK and existing features unless asked. Build the correct variant and report exact artifact path only if produced.

## Workflow
1. Inspect the existing project and relevant instructions before acting.
2. Make the smallest change that satisfies the request.
3. Verify behavior with available checks and report evidence and limitations.
