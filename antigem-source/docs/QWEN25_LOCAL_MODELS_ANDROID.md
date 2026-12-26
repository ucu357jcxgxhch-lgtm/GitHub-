# Qwen2.5 local models in AntiGem chat (Termux)

The AntiGem OpenCode Providers settings has an **Add both Qwen models to chat** preset. It registers these model IDs in the same OpenCode model picker:
- `Qwen2.5-1.5B-Instruct`
- `Qwen2.5-Coder-3B-Instruct`

Both use the local OpenAI-compatible endpoint `http://127.0.0.1:8080/v1`. This phone has about 4 GB RAM, so **run only one model server at a time**. Both entries can be visible together, but only the GGUF currently loaded by llama.cpp will answer correctly. Stop the server with Ctrl+C before switching models.

## Qwen2.5 1.5B Instruct (general Hindi/chat)

Use a Q4_K_M GGUF from `bartowski/Qwen2.5-1.5B-Instruct-GGUF`. Example download:

```bash
mkdir -p ~/llama.cpp/models
curl -L --fail --retry 3 -o ~/llama.cpp/models/Qwen2.5-1.5B-Instruct-Q4_K_M.gguf \
  https://huggingface.co/bartowski/Qwen2.5-1.5B-Instruct-GGUF/resolve/main/Qwen2.5-1.5B-Instruct-Q4_K_M.gguf
```

Start:
```bash
bash scripts/run-qwen25-1.5b-gguf.sh
```

## Qwen2.5 Coder 3B (Python/JavaScript/debugging)

Use Q3_K_M (about 1.59 GB) to reduce memory pressure. Download using the instructions in [QWEN25_CODER_3B_ANDROID.md](QWEN25_CODER_3B_ANDROID.md), then start:
```bash
bash scripts/run-qwen25-coder-3b-gguf.sh
```

## Add models to the app picker

1. Ensure OpenCode is installed and running in the app's connected Termux bridge.
2. Open **Settings → OpenCode → Providers**.
3. Tap **Add both Qwen models to chat**.
4. Return to chat and refresh the model list. Both Qwen choices appear under **Qwen Local (llama.cpp)**.
5. Start the matching GGUF launcher in Termux before choosing that model and sending a message.

The APK does not bundle either GGUF. These are local CPU inference models; no cloud API key or GPU service is provided. The 3B model may be slow or be killed by Android memory pressure on a 4 GB device.
