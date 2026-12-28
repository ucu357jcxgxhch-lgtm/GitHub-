# AntiGem laptop server setup — keep every agent

This guide configures the existing AntiGem agents on a Linux laptop/desktop and connects the Android app to that machine. It does not remove, rename, or replace any agent or model entry.

## What is included, and what must be provisioned

| Existing app entry | Laptop-side setup | Notes |
|---|---|---|
| Claude Code | Install Claude Code CLI; sign in on the laptop; configure the server binary path in AntiGem | Anthropic account/provider authentication is still required. |
| OpenCode | Install OpenCode CLI; configure providers and model IDs in OpenCode | Supports local Ollama/llama.cpp and OpenAI-compatible endpoints. |
| Codex | Install Codex CLI and authenticate on the laptop | Requires an account/provider that grants Codex access. |
| DeepSeek | Add a DeepSeek-compatible provider in Claude Code or OpenCode | DeepSeek is a provider/model endpoint here, not a separate runnable server shipped by this branch. |
| OpenHands | Deploy the OpenHands server on the laptop; enter its URL and credentials in the OpenHands connection settings | Keep its service private; use localhost/SSH tunnel or a trusted LAN/VPN. |
| On-device | Keep the existing local-agent code | This is phone-local; it is not a laptop server. |
| Qwen2.5-0.5B | Download its GGUF and run the existing llama.cpp launcher | One llama.cpp model at a time on a given port. |
| Llama 3.2 1B | Download its GGUF and run the existing launcher | Stop Qwen before starting Llama if sharing the same port. |
| Video Generation | Deploy the existing Kaggle GPU worker or a compatible ComfyUI video backend | The Android app expects OpenAI-style /v1/videos routes. A KaggleUI tunnel alone is not proof of that API; use/test an adapter before marking it connected. |

**Important:** a source-code entry is not the same as an installed service, authenticated account, loaded model, or successful inference. This setup guide prepares the laptop; it does not contain your private keys or start services automatically.

## 1. Laptop prerequisites

Recommended host: Ubuntu 22.04/24.04 or another supported Linux distribution, 16 GB RAM or more for comfortable multi-agent work, SSD storage, and a reliable network. A GPU is optional for Claude/OpenCode/Codex/DeepSeek/OpenHands; local GGUF inference and video generation benefit from more RAM/VRAM.

Install common tools:

```bash
sudo apt update
sudo apt install -y git curl wget unzip zip build-essential cmake pkg-config   python3 python3-venv python3-pip nodejs npm golang-go tmux openssh-server
sudo systemctl enable --now ssh
```

Use the current official installation instructions for each CLI and install only from its official publisher:
- Claude Code: https://docs.anthropic.com/en/docs/claude-code/overview
- OpenCode: https://opencode.ai/docs/
- Codex CLI: https://developers.openai.com/codex/cli/
- OpenHands: https://docs.openhands.dev/
- llama.cpp: https://github.com/ggml-org/llama.cpp

Do not copy API keys into Git, this guide, screenshots, shell history, or public issues.

## 2. Install and authenticate the agent CLIs

Install Claude Code, OpenCode and Codex on the laptop using their official instructions above. Launch each once in the laptop terminal and complete its own login/provider authentication. Do not assume one agent's login authenticates another.

Check the commands are available:

```bash
command -v claude
command -v opencode
command -v codex
```

In AntiGem, open **Settings → Servers & Connectivity** and select **SSH tunnel**. Enter the laptop's SSH host/IP, port 22, Linux username and SSH key. Under advanced server paths, set the actual paths returned by `command -v` for:
- Claude binary
- OpenCode binary
- AGY binary (only if you installed/configured AGY)
- IDE bridge binary

The app's existing remote-server guide explains how to install the matching `agy_ide_bridge` binary and AGY hub, start/stop them, and verify the Bridge and Hub. Follow `docs/remote-server.md` for the exact bridge release/version and service steps. Start with **SSH tunnel**; do not expose bridge/hub ports publicly.

## 3. DeepSeek provider

DeepSeek is configured as a model provider, not as a separate daemon in this branch.

- In **Settings → OpenCode → Custom providers**, add an OpenAI-compatible DeepSeek endpoint using the current endpoint and model ID from the official DeepSeek API documentation: https://api-docs.deepseek.com/
- In **Settings → Claude Code → Custom providers**, use the DeepSeek Anthropic-compatible preset only if the current DeepSeek documentation confirms the Anthropic Messages API compatibility for the selected model.
- Store the API key only in the app's encrypted provider settings or the laptop's private credential store. Never commit it.

A successful provider test and a real prompt/response are required before showing DeepSeek as connected. The DeepSeek logo alone is not a working integration.

## 4. OpenHands server

Install OpenHands using its official self-hosted deployment guide: https://docs.openhands.dev/openhands/usage/installation

Run it bound to localhost or a private interface only. Do not publish its admin/API port directly to the internet. If the deployment exposes an authenticated HTTP API, copy its exact base URL and token into **OpenHands connection settings** in AntiGem. The app's OpenHands backend must be tested against the deployed version; do not assume any arbitrary OpenHands web UI URL is the API endpoint.

Verification checklist:
1. OpenHands service reports healthy on the laptop.
2. The laptop can reach its API endpoint locally.
3. AntiGem's OpenHands connection test succeeds.
4. Send a harmless test prompt and confirm a real response.

## 5. Qwen2.5-0.5B and Llama 3.2 1B with llama.cpp

Build/install llama.cpp on the laptop using its official guide. Download the GGUF files from trusted model repositories and comply with each model's license.

The existing launchers in this repository are:
- `scripts/run-qwen25-0.5b-gguf.sh`
- `scripts/run-llama32-1b-gguf.sh`

Run the selected launcher from the AntiGem source checkout. The current launchers default to localhost port 8080. If the same laptop also runs the IDE bridge on port 8080, **change the llama-server port to a free port (for example 8081)** using the launcher's supported environment/configuration, then enter that exact endpoint in the OpenCode custom provider. Do not bind an unauthenticated model server to 0.0.0.0 or the public internet.

For a shared laptop server, configure one model at a time. To switch models, stop the current llama-server, start the other launcher, and select its model in the app. The app does not bundle the GGUF weights; download them separately.

The existing phone-local On-device entry remains separate. Keep it; do not replace it with the laptop-hosted Qwen/Llama endpoint.

## 6. Video Generation backend

The repository includes `kaggle-video-worker/server.py`, its requirements, and `docs/KAGGLE_GPU_VIDEO_SETUP.md`. The Kaggle worker is an optional GPU worker, not an always-on laptop daemon. Follow that guide to launch the worker and deploy a compatible video model.

The Android video client expects:
- `POST /v1/videos`
- `GET /v1/videos/{id}`
- `GET /v1/videos/{id}/content`

Before connecting it, verify that the deployed worker implements all three routes, authentication, job status and downloadable output. If not, run a tested adapter (for example a ComfyUI workflow adapter) that implements this exact contract. Save the private endpoint and key in the app's video settings only. A panel URL or Cloudflare tunnel URL by itself is not enough.

## 7. Connect the Android app to the laptop

1. Keep laptop and phone on the same trusted network for initial setup, or use a secure VPN.
2. Enable SSH on the laptop and verify `ssh username@laptop-ip` from another device.
3. In AntiGem, open **Settings → Servers & Connectivity → SSH tunnel**.
4. Add laptop host, SSH port, username and private key; save and tap **Test SSH**.
5. Configure the actual binary paths and bridge/hub ports from the laptop setup.
6. Start the server from the app's Server control card; wait for Bridge and Hub status.
7. Test Bridge and Hub. Then separately test Claude Code, OpenCode, Codex, DeepSeek provider, OpenHands, local Qwen/Llama, and Video Generation.
8. Keep the laptop awake and connected while jobs run.

## 8. Acceptance test — do not mark a model connected until it passes

| Component | Required proof |
|---|---|
| Claude Code | CLI authenticated; app can start a session and receive a reply |
| OpenCode | Provider fetch succeeds; selected model returns a reply |
| Codex | CLI authenticated; app starts a task and receives a reply |
| DeepSeek | Provider connectivity test succeeds; selected model returns a reply |
| OpenHands | Server healthy; app API connection and prompt both succeed |
| On-device | Phone-local runtime/model reports ready and answers |
| Qwen2.5-0.5B | GGUF loaded; local endpoint health and prompt succeed |
| Llama 3.2 1B | GGUF loaded; local endpoint health and prompt succeed |
| Video Generation | Create job, poll status, download generated video successfully |

Do not mark an entry green based only on its logo, source files, server process, or HTTP health page. Record the tested endpoint (without secrets), model ID, timestamp and result.

## 9. Security and operations

- Prefer SSH tunnel or a private VPN. Do not expose bridge, hub, OpenHands, llama.cpp, or admin ports publicly.
- Use a dedicated non-root laptop account.
- Keep API keys and SSH private keys out of Git and logs.
- Use firewall rules and strong SSH key authentication.
- Back up model weights separately; they are not stored in the APK.
- Stop GPU/model services when not in use.
- Do not run Qwen and Llama on the same llama.cpp port simultaneously.

## Existing project guides

- `docs/remote-server.md` — full SSH/server deployment and security details.
- `docs/KAGGLE_GPU_VIDEO_SETUP.md` — Kaggle GPU worker setup and video API caveats.
- `docs/QWEN25_LOCAL_MODELS_ANDROID.md` — Qwen local model setup.
- `docs/LLAMA32_1B_GGUF_ANDROID.md` — Llama local model setup.
- `user_docs/03-agents-and-models.md` — agent/provider configuration in the app.

This document is additive. Keep all existing model, agent, launcher, provider and UI source files.
