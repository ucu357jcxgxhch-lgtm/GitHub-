# Meta Llama 3.2 1B Instruct GGUF in AntiGem Local Chat

This adds **Llama 3.2 1B Instruct** as a selectable model in the same **Local Chat → model picker** as Qwen. It uses llama.cpp in Termux, not Ollama and not the LiteRT-LM model downloader.

## Recommended file for a 4 GB Android phone

- Repository: [bartowski/Llama-3.2-1B-Instruct-GGUF](https://huggingface.co/bartowski/Llama-3.2-1B-Instruct-GGUF)
- File: `Llama-3.2-1B-Instruct-Q4_K_M.gguf`
- Download size: about 808 MB.
- Original model: [meta-llama/Llama-3.2-1B-Instruct](https://huggingface.co/meta-llama/Llama-3.2-1B-Instruct)

Download the GGUF file into `~/llama.cpp/models`. Example in Termux:

```bash
mkdir -p ~/llama.cpp/models
curl -L --fail --retry 3 \
  -o ~/llama.cpp/models/Llama-3.2-1B-Instruct-Q4_K_M.gguf \
  https://huggingface.co/bartowski/Llama-3.2-1B-Instruct-GGUF/resolve/main/Llama-3.2-1B-Instruct-Q4_K_M.gguf
```

## Start Llama

From the repository checkout in Termux:

```bash
bash scripts/run-llama32-1b-gguf.sh
```

Or pass an exact model path:

```bash
MODEL_PATH="$HOME/path/to/Llama-3.2-1B-Instruct-Q4_K_M.gguf" bash scripts/run-llama32-1b-gguf.sh
```

The launcher uses CPU by default, binds only to `127.0.0.1:8080`, and sets a conservative 2048-token context. Optional overrides: `GPU_LAYERS`, `CTX_SIZE`, and `LLAMA_SERVER`.

## Use it in the app

1. Stop any running Qwen `llama-server` with Ctrl+C.
2. Start the Llama launcher above.
3. Open **Local Chat → model selector**.
4. Select **Llama 3.2 1B Instruct (GGUF · llama.cpp)** and chat.

To return to Qwen, stop Llama and run `bash scripts/run-qwen25-0.5b-gguf.sh`, then select Qwen in the same picker.

## Important device limitation

Both model entries remain visible in the same picker, but a single llama.cpp server loads one GGUF at a time. Do not run both models simultaneously on a 4 GB phone; switch the Termux server when switching models. The app does not bundle or automatically download either GGUF. Keep at least 1 GB of free storage for the Llama file plus temporary download space. CPU speed depends on the phone and context length.


## Main agent switcher

The main chat agent switcher also exposes both `Qwen2.5-0.5B` and `Llama 3.2 1B` as separate choices under the On-device agent. Selecting either choice opens an On-device chat with that model selected. Only one llama.cpp GGUF server/model can be active on port 8080 at a time.
