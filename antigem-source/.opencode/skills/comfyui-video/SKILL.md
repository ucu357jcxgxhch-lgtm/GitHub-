---
name: comfyui-video
description: Connect to a real ComfyUI server, inspect installed video models and nodes, validate an API workflow, render a video, and verify the output. Use for video creation requests.
---

# ComfyUI Video Generation (OpenCode)

ComfyUI is the rendering backend. OpenCode is the orchestrator; neither this skill nor an LLM model is itself a video generator.

## 1. Configure COMFYUI_URL (required)

Read `COMFYUI_URL` from the OpenCode process environment. It must be the base HTTP(S) URL of the machine running ComfyUI, without a trailing slash, for example:

```sh
export COMFYUI_URL="http://192.168.1.25:8188"
```

For a persistent shell setup, add that export to the shell profile used to launch OpenCode, then restart OpenCode. For a managed/remote ComfyUI server, use its reachable HTTPS URL. Never put API keys or private tokens in a committed skill file, workflow JSON, chat transcript, or source code; use the server's approved secret/environment mechanism.

If `COMFYUI_URL` is unset, use `http://127.0.0.1:8188` only when OpenCode and ComfyUI share the same host and network namespace. On Android, phone localhost is the phone itself: use the PC's reachable LAN address or a secure tunnel URL. Do not guess an address. Validate that the URL uses HTTP or HTTPS and reject embedded credentials.

## 2. Test connection and discover real models

Make bounded-time requests (connect timeout 5 seconds, total timeout 15 seconds):

- `GET {COMFYUI_URL}/system_stats` — confirm server and device information.
- `GET {COMFYUI_URL}/object_info` — discover actual installed node classes and input schemas.
- Query model-list endpoints when supported: `/models/checkpoints`, `/models/loras`, `/models/unet`, `/models/diffusion_models`, `/models/vae`, `/models/text_encoders`, and `/models/clip_vision`. A 404 on an optional endpoint is not proof that ComfyUI is offline.

Report the exact connection result, device/VRAM information if returned, and actual model filenames. Never label a model as installed based only on a repository README, a model name in a prompt, or an example workflow. Do not download multi-gigabyte weights automatically.

## 3. Select and validate a video workflow

Use a ComfyUI **API-format workflow JSON** whose node IDs, class types, required inputs and model filenames match the live `/object_info` response and installed files. Prefer a workflow already supplied by the user or present in the configured workflow directory.

Before submission:
- Parse the workflow JSON and verify every node class exists in `/object_info`.
- Verify all referenced checkpoint, diffusion model, text encoder, VAE, LoRA and custom-node dependencies are present.
- Check required input values against each node's live schema.
- Confirm the graph has a valid output/save node and video container/codec settings.
- If anything is missing, report the exact missing node/model and stop. Do not invent node IDs, model filenames, or a pretend compatible workflow.

For video generation, inspect installed nodes and workflow templates for supported families such as Wan, LTX-Video, HunyuanVideo or other models. These are examples only, not a claim that any is installed or supported by the current server.

## 4. Render through the ComfyUI API

1. Use sensible defaults only when the user has not specified them: 5 seconds, 24 fps, 16:9, one shot, no audio.
2. Change only workflow inputs that have been verified: prompt, image, seed, frame count, dimensions, FPS and model selection.
3. Submit with `POST {COMFYUI_URL}/prompt` and JSON body `{"prompt": <workflow>, "client_id": <session-id>}`. Record the returned `prompt_id`. A queued prompt is not a completed render.
4. Track progress with `GET {COMFYUI_URL}/history/{prompt_id}`; use `/ws?clientId=...` when available. Apply a finite timeout and stop on execution errors.
5. Read output metadata from history. Download the actual output using `GET {COMFYUI_URL}/view?filename=...&subfolder=...&type=...`.
6. Verify the downloaded file exists, is non-empty, has a video container/codec, and can be probed/played (for example with ffprobe when available). Report the real output path, duration, dimensions and any warnings.

## 5. Cost, network and privacy safeguards

- Prefer local ComfyUI and open-weight models. ComfyUI software is open source; model weights, hosting, GPU time and model licenses may have separate costs and restrictions.
- Never start a paid cloud GPU, spend credits, or upload private media to a remote service without explicit approval.
- A phone with limited RAM is generally a controller, not a suitable host for heavyweight video diffusion. Use a reachable PC/GPU server or a user-approved hosted runtime.
- Do not download large checkpoints or custom nodes without approval. Explain disk space, VRAM, model license and compute needs first.
- Do not expose ComfyUI's unauthenticated API to the public internet. Prefer a private LAN or authenticated secure tunnel.

## 6. Honest failure handling

If the URL is missing, ask for the reachable ComfyUI base URL and explain where to set `COMFYUI_URL`. If connection fails, report the HTTP/network error. If no compatible video model/workflow is installed, report the actual missing dependency and the next setup step. Never claim video success based on a prompt, queue ID, preview image, mock output, or successful HTTP enqueue alone.

When the user says “make a video”, route the task here. If the server is reachable and a compatible workflow is ready, execute end to end. Otherwise state the single concrete blocker. Keep this skill scoped to OpenCode; do not silently install or enable it for other agents.
