# Vision Tool + Android Agent integration notes

This document records the safe integration boundary for the AntiGem Android app.

## Vision Tool (OpenCode MCP)

The `.opencode/skills/vision-tool/SKILL.md` skill guides OpenCode to use the upstream `farhanic017/vision-tool` MCP server for image and video understanding. The server exposes `analyze_image` and `analyze_video`; it is a separate Python process launched over stdio, not an Android service and not a bundled APK dependency.

The vision server needs Python 3.8+, Pillow (declared in upstream requirements), and FFmpeg for video keyframe extraction. It also needs at least one configured supported vision backend. A text-only GGUF model does not become a vision model merely because MCP is configured. Local VLMs are preferred when installed and supported; cloud backends must be explicitly configured by the user.

## OpenRing feature reference

OpenRing is the primary reference for a future phone-native agent layer:
- Android AccessibilityService with structured view-tree extraction and sensitive-field filtering.
- Gesture/action execution (tap, swipe, long-press, back/home and app launch).
- QuickJS sandboxed skills with explicit permissions.
- Optional on-device GGUF inference and model catalog.
- Permission onboarding and human confirmation for consequential actions.

These are feature references, not a claim that OpenRing source has already been merged into AntiGem. Integrating another complete Android application wholesale would conflict with AntiGem's existing app lifecycle, UI, permissions, model backends and dependency graph. Port features incrementally into the existing app modules and preserve current agents/providers.

## OMNIX reference

OMNIX is a secondary reference for accessibility-driven mobile execution and skill orchestration. Its repository description and project structure indicate multiple backend/runtime components; do not import its daemon/backend as a required phone-local service. Prefer Android-native AccessibilityService and the existing AntiGem agent/skills interfaces.

## Model routing rule

Keep the existing model/provider catalog intact. Expose vision-tool through OpenCode MCP to OpenCode sessions that support tool calling. Other AntiGem agent backends need their own explicit MCP/tool bridge before they can call these tools; do not claim that a single OpenCode config automatically enables vision for every in-app agent. For local text-only GGUF models, route vision requests to a configured VLM backend only with user consent and report which backend actually handled the request.

## Validation checklist

- OpenCode lists both `analyze_image` and `analyze_video` MCP tools.
- A sample image analysis returns a filename and meaningful text.
- A short sample video analysis completes through FFmpeg keyframe extraction.
- No API keys are committed or printed.
- Existing AntiGem unit/build tasks still pass.
- APK build success does not substitute for on-device Accessibility permission and runtime testing.
