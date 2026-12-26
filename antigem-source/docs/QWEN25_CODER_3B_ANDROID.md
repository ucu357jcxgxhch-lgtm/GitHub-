# Qwen2.5-Coder-3B-Instruct GGUF on Android

This adds a coding-focused Qwen model connection for AntiGem's **OpenCode** chat/model picker. It runs through `llama.cpp` in Termux; it is not bundled in the APK and is not a LiteRT-LM model.

## Recommended quantization for a 4 GB Android phone

- Model: [Qwen2.5-Coder-3B-Instruct](https://huggingface.co/Qwen/Qwen2.5-Coder-3B-Instruct)
- GGUF quantization: [bartowski Q3_K_M file](https://huggingface.co/bartowski/Qwen2.5-Coder-3B-Instruct-GGUF)
- Filename: `Qwen2.5-Coder-3B-Instruct-Q3_K_M.gguf`
- Download size: about 1.59 GB.
- Q4_K_M is about 1.93 GB and may leave too little working RAM on a 4 GB phone.

A 3B model can still run slowly or be killed by Android memory pressure on a 4 GB device. Close other heavy apps, keep context at 1024 initially, and do not run another local model at the same time. This is text/code generation; it does not execute code or automatically build a website by itself.

## Download in Termux

```bash
mkdir -p ~/llama.cpp/models
curl -L --fail --retry 3 \
  -o ~/llama.cpp/models/Qwen2.5-Coder-3B-Instruct-Q3_K_M.gguf \
  https://huggingface.co/bartowski/Qwen2.5-Coder-3B-Instruct-GGUF/resolve/main/Qwen2.5-Coder-3B-Instruct-Q3_K_M.gguf
```

Check free storage before downloading; keep at least 2 GB free for the model and temporary files.

## Start the model

From the repository checkout:

```bash
bash scripts/run-qwen25-coder-3b-gguf.sh
```

The script binds only to `127.0.0.1:8080`, uses CPU by default, and sets a conservative 1024-token context. Optional overrides: `MODEL_PATH`, `LLAMA_SERVER`, `CTX_SIZE`, and `GPU_LAYERS`. Only use GPU layers if your llama.cpp build actually supports a working Android GPU backend.

## Add it to AntiGem's OpenCode model picker

1. Stop any other llama.cpp model server using port 8080 (Qwen 0.5B or Llama 3.2 1B).
2. Start this model and leave Termux running.
3. In AntiGem open **Settings → OpenCode → Providers**.
4. Add a custom OpenAI-compatible provider:
   - Name: `Qwen Coder Local (llama.cpp)`
   - Provider ID: `qwen-coder-local`
   - API type: `OpenAI Chat Completions`
   - Base URL: `http://127.0.0.1:8080/v1`
   - API key: blank (local bridge supplies a placeholder)
   - Model ID: `Qwen2.5-Coder-3B-Instruct`
   - Model name: `Qwen2.5 Coder 3B Instruct (Local)`
   - Context length: `1024`
   - Max output: `512`
5. Save, use **Fetch Models** / refresh, enable the provider/model if hidden, then select it in the OpenCode chat model picker.

The model is local and needs no cloud API key. It can assist with JavaScript/Python code, website source, and debugging prompts, subject to its limited context and available RAM. OpenCode tools such as file editing or terminal execution are separate app capabilities and must be enabled/approved independently.

## Important

- This is a local model connection, not a new cloud-hosted GPU service.
- The GGUF is downloaded separately; it is not included in the APK.
- A single llama.cpp server on port 8080 serves one GGUF at a time. Stop it before switching to Qwen 0.5B or Llama 3.2 1B.
