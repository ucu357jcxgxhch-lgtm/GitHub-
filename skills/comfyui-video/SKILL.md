---
name: comfyui-video
description: Generate videos through a connected ComfyUI server. Use when the user asks OpenCode to create, animate, render, or export a video. This is a tool skill, not a model or provider.
---

# ComfyUI Video Generation (OpenCode)

Use ComfyUI as the video-rendering engine for this OpenCode session. Do not claim that OpenCode itself is a video model.

## Connection and preflight

1. Read the configured ComfyUI base URL from `COMFYUI_URL`. If it is not set, use `http://127.0.0.1:8188` only when OpenCode and ComfyUI run in the same host/network namespace. On Android, a PC/server or Colab runtime needs its reachable LAN/tunnel URL; do not assume the phone's localhost reaches another device.
2. Check `GET {COMFYUI_URL}/system_stats` and `GET {COMFYUI_URL}/object_info`. If either fails, stop and report that ComfyUI is offline or unreachable. Never fabricate a successful render.
3. Inspect installed node types and available checkpoints/LoRAs from `/object_info` and the ComfyUI model-list endpoints. Select only a workflow whose required nodes and model files are actually present.
4. If no compatible video workflow is installed, ask the user to import a compatible ComfyUI API-format workflow (for example an image-to-video workflow using an installed Wan, LTX-Video, or other compatible video model). Do not invent workflow node IDs or assume a model is downloaded.

## Render procedure

1. Clarify only essential video details; otherwise use sensible defaults: 5 seconds, 24 fps, 16:9, one shot, no audio unless requested.
2. Load an API-format workflow JSON from the configured workflow directory or a user-provided file. Replace only documented prompt, image, seed, frame, width, height and model inputs. Preserve the workflow's node IDs and class types.
3. Submit with `POST {COMFYUI_URL}/prompt` using JSON `{"prompt": <workflow>, "client_id": <stable-session-id>}`. Capture the returned `prompt_id`; a successful HTTP response means queued, not completed.
4. Poll `GET {COMFYUI_URL}/history/{prompt_id}` until the prompt has completed or failed. For live progress, use `/ws?clientId=...` when available. Respect server errors and do not loop indefinitely.
5. On completion, read the output image/video metadata from history. Retrieve each output using `GET {COMFYUI_URL}/view?filename=...&subfolder=...&type=...`. Save the actual returned file to the requested output location.
6. Verify the file exists, has non-zero size, and is a playable video before telling the user it is ready. Report the exact output path and any warnings.

## Safety, cost and honesty

- Prefer local ComfyUI and open-weight models. ComfyUI software is open source; model weights, hosting, GPU time and cloud services may have separate costs and licenses.
- Never start a paid cloud GPU, spend credits, or upload private media to a remote service without explicit user approval.
- A phone with limited RAM is generally a controller, not a suitable host for heavyweight video diffusion. Use a reachable PC/GPU server or a user-approved hosted runtime when needed.
- Do not download multi-gigabyte checkpoints automatically without asking. Explain required disk space, VRAM, model license and estimated compute before installation or remote execution.
- If connection, workflow, model, GPU or output verification fails, report the exact blocker. Never present a prompt, queue ID, preview image or mock output as a finished video.

## User-facing behavior

When the user says “make a video”, route the task here. If ComfyUI is reachable and a compatible workflow is ready, execute it end to end. Otherwise give the one concrete setup step needed to unblock generation. Keep this skill scoped to OpenCode; do not silently install or enable it for Claude Code, Codex, Antigravity, OpenHands or other agents.
