# Qwen2.5-0.5B-Instruct GGUF (Q3_K_M) on Android

This repository already includes OpenCode custom OpenAI-compatible providers. The Qwen GGUF file is **not** a LiteRT-LM model, so it must run through `llama.cpp`; do not add it to the LiteRT-LM `/api/localllm/models/custom` list.

## Start the local model

In Termux, make sure `llama-server` is built and the Qwen2.5-0.5B-Instruct Q3_K_M GGUF file is on the phone. Then run:

```bash
bash scripts/run-qwen25-0.5b-gguf.sh
```

The script looks for a matching file under `~/llama.cpp/models`. If the file is elsewhere, pass its exact path:

```bash
MODEL_PATH="$HOME/path/to/your-Qwen2.5-0.5B-Instruct-Q3_K_M.gguf" bash scripts/run-qwen25-0.5b-gguf.sh
```

The default is CPU-only (`GPU_LAYERS=0`) because many Android Termux llama.cpp builds do not include a usable GPU backend. Optional overrides: `GPU_LAYERS`, `CTX_SIZE`, and `LLAMA_SERVER`.

## Connect it in AntiGem

1. Keep the Termux `llama-server` process running.
2. In AntiGem open **Settings → OpenCode → Providers** and add a custom OpenAI-compatible provider.
3. Use:
   - Name: `Qwen Local (llama.cpp)`
   - Provider ID: `qwen-local`
   - API type: `OpenAI Chat Completions`
   - Base URL: `http://127.0.0.1:8080/v1`
   - API key: leave empty (the bridge supplies a placeholder for local servers)
   - Model ID: `Qwen/Qwen2.5-0.5B-Instruct-GGUF:Q3_K_M`
   - Model name: `Qwen2.5 0.5B Instruct Q3_K_M (Local)`
   - Context length: `2048`
   - Max output: `1024`
4. Save the provider, refresh OpenCode models, and select the Qwen model in chat.

The model is served locally on the phone; requests use loopback and do not need a cloud API key. Keep the server running while chatting. Stop it with Ctrl+C in Termux.

## Important

- The app does not download or bundle the GGUF; the user-provided model file remains in Termux storage.
- The exact model filename may differ, so the launcher accepts `MODEL_PATH`.
- CPU inference may be slow on entry-level phones. A 0.5B Q3 model is small, but available RAM and storage still matter.
- This is a text-only model; do not enable image input for it.


## Local host presets and external APIs

The OpenCode Providers screen also offers seven local OpenAI-compatible endpoint presets. These are connection profiles, not bundled inference engines; install/start the matching server separately and use **Fetch Models** in the provider editor.

| Preset | Default base URL |
|---|---|
| llama.cpp | `http://127.0.0.1:8080/v1` |
| MLC LLM | `http://127.0.0.1:8000/v1` |
| Ollama (OpenAI compatibility) | `http://127.0.0.1:11434/v1` |
| LM Studio | `http://127.0.0.1:1234/v1` |
| LocalAI | `http://127.0.0.1:8081/v1` |
| Jan | `http://127.0.0.1:1337/v1` |
| KoboldCpp | `http://127.0.0.1:5001/v1` |

The same screen provides external API templates for OpenAI, Google Gemini (OpenAI-compatible endpoint), Anthropic, OpenRouter, Groq, DeepSeek, Mistral, and Together AI. Enter your own provider API key and select/fetch the model. Provider usage may be billed by the provider.

**PocketPal AI and ChatterUI note:** these are mobile chat apps/frontends rather than standalone OpenAI-compatible localhost server endpoints in this integration. They are not falsely presented as embedded AntiGem engines. If either app exposes a compatible server endpoint in a future version, it can be added as a connection preset after verifying its API contract.

**Android networking:** `127.0.0.1` means the same Android device. For a server running on another device on the same Wi-Fi, replace it with that device's LAN IP and ensure the server listens on the LAN interface and the firewall allows the port. Do not expose unauthenticated model servers to the public internet.


## Four separate reference-project profiles

Open **Settings → OpenCode → Providers → Four Reference Projects**. The app now presents four separate profiles:

- **MLC LLM Runtime** — `http://127.0.0.1:8000/v1`; start MLC LLM's REST/OpenAI-compatible server first.
- **llama.cpp Runtime** — `http://127.0.0.1:8080/v1`; start `llama-server` first.
- **ChatterUI Connector** — URL is intentionally blank. ChatterUI is a frontend and this integration requires a separately exposed compatible API endpoint; no default localhost port is assumed.
- **PocketPal AI Connector** — URL is intentionally blank. PocketPal runs models inside its own app; no verified compatible localhost API server is assumed. Only configure this profile if the installed version/setup actually exposes one.

These are separate connection profiles, not four bundled model weights or embedded runtime engines. For the two blank profiles, save a real compatible endpoint before using Fetch Models. This avoids displaying fake connectivity or silently routing requests to a made-up port.
