---
name: comfyui-image
description: Generate and edit images through a real local ComfyUI server. Use for text-to-image, image-to-image, image variations, inpainting and image output verification.
---

# Local Image Generation (OpenCode)

OpenCode and its selected LLM (including cloud models such as MiMo) are the orchestrator, not the image generator. ComfyUI is the rendering engine; actual image generation requires a reachable ComfyUI server, compatible installed nodes, workflows and model weights. This skill does not turn the chat model itself into a diffusion model.

## 1. Configure the local ComfyUI server

Read `COMFYUI_URL` from the OpenCode process environment. It must be the base HTTP(S) URL without a trailing slash.

- Use `http://127.0.0.1:8188` only when OpenCode and ComfyUI run on the same device and network namespace.
- If OpenCode runs on Android but ComfyUI runs on a PC, use the PC's reachable LAN address or an authenticated secure tunnel URL. Android localhost is the phone itself.
- Validate HTTP(S), reject embedded credentials, and never guess a host address.
- Do not expose ComfyUI's unauthenticated API to the public internet.

If the URL is missing, ask the user to configure it and stop. Never claim that the image engine is installed merely because this skill exists.

## 2. Discover the real image-generation environment

Use bounded-time requests (connect timeout 5 seconds, total timeout 15 seconds):

- `GET {COMFYUI_URL}/system_stats` — confirm the server and device information.
- `GET {COMFYUI_URL}/object_info` — discover installed node classes and their live input schemas.
- Query supported model endpoints when available: `/models/checkpoints`, `/models/loras`, `/models/unet`, `/models/diffusion_models`, `/models/vae`, `/models/text_encoders`, and `/models/clip_vision`.

Report actual model filenames and device/VRAM information when returned. Optional endpoint 404s do not prove that ComfyUI is offline. Never describe an example model as installed. Do not download large checkpoints, custom nodes or model weights without the user's approval.

## 3. Text-to-image

1. Find a user-supplied or installed API-format workflow that matches the live `/object_info` response.
2. Verify every node class, required input, checkpoint/model filename, VAE, text encoder, sampler and save/output node. Stop and report missing dependencies; do not invent node IDs or model names.
3. Set the user's prompt and requested image dimensions/format. Use a safe default only when unspecified (for example, 512x512, one image).
4. Submit the verified workflow to `POST {COMFYUI_URL}/prompt` with JSON body containing `prompt` and a generated `client_id`.
5. A queue response is not a completed image. Poll `GET {COMFYUI_URL}/history/{prompt_id}` or use the server WebSocket until execution completes or fails.
6. Read the actual saved-image metadata from history and retrieve the image through `GET {COMFYUI_URL}/view?filename=...&subfolder=...&type=...`.
7. Verify the returned image is non-empty and can be decoded before presenting it in chat. Report the actual output path or attachment.

## 4. Image-to-image and editing

1. Ask the user to attach/select the source image if one is not already available.
2. Upload the actual image bytes with ComfyUI's `POST /upload/image`; use the returned filename in the verified workflow's image-loader node.
3. Validate that the installed workflow includes the required image input and compatible model/nodes. For inpainting, also validate the mask input and inpainting nodes.
4. Set the user's edit instruction and a conservative denoise/strength value appropriate to the requested degree of change. Do not silently replace the source image.
5. Submit, monitor, retrieve and verify the output using the same completion checks as text-to-image.
6. Keep the original image unchanged; return the generated result separately.

## 5. User experience and safety

- Understand Hindi and English image prompts. Preserve the user's subject, style, aspect ratio and requested details.
- Offer common styles such as realistic, 3D, cartoon, anime and illustration only when the installed workflow/model can support them.
- Never present prompt text, a queue ID, a placeholder, or a preview as a finished generated image.
- Never claim GPU/NPU acceleration unless the live server/device response confirms it. If GPU execution fails, report the error; use CPU only if a compatible CPU workflow/runtime is actually available.
- Prefer local open-weight models, but explain that ComfyUI software being free does not make every model weight, GPU host or cloud runtime free. Model licenses may differ.
- Never start a paid cloud GPU, spend credits, upload private images to a remote host, or download multi-gigabyte weights without explicit approval.
- A phone with 4 GB RAM is generally not a practical ComfyUI host for diffusion generation. It may act as the OpenCode client/controller for a reachable local PC server. Do not promise fast on-device generation.
- Do not store API keys or private tokens in this skill, workflow JSON, chat transcript or committed source.

## 6. Honest failure handling

If ComfyUI is unreachable, report the exact connection error. If no image workflow or compatible model is installed, identify the missing workflow/node/model and stop. If generation fails, report the server's actual error. A successful enqueue is not success.

When the user asks to make or edit an image, route the task here and complete the render only when the configured server and verified workflow are available. Keep this skill scoped to OpenCode; do not silently enable it for other agents.
