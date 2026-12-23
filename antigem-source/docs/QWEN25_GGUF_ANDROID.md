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
