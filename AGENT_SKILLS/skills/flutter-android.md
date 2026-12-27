# Skill: Flutter and Android

Use for Flutter, Dart, Android packaging, and device integration.

1. Inspect `pubspec.yaml`, `lib/`, `android/`, Gradle files, AndroidManifest, and CI workflow before editing.
2. Use the repository's existing Flutter/Dart constraints and dependency versions. Do not upgrade toolchains without a reason.
3. Keep UI, state, model/provider adapters, and tool execution separated.
4. For local GGUF inference, check model format, tokenizer/chat template, context size, memory use, cancellation, and engine disposal.
5. Do not assume a model that downloads successfully can run within the device's RAM or storage.
6. Request Android permissions only when a feature needs them; explain why and handle denial.
7. Run `dart format`, `flutter analyze`, and relevant `flutter test` commands where the environment permits.
8. Run the actual Android build (`flutter build apk --debug`) when possible; report the exact result and artifact path.
9. If no Android SDK/device/build runner is available, state that the build was not run.

For low-memory phones, use bounded context, conservative token limits, streaming, cancellation, and explicit model unload/disposal.
