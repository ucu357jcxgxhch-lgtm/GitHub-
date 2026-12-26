#!/data/data/com.termux/files/usr/bin/bash
# Start Qwen2.5-1.5B-Instruct GGUF through llama.cpp on Termux.
set -euo pipefail
MODEL_PATH="${MODEL_PATH:-}"
LLAMA_SERVER="${LLAMA_SERVER:-}"
if [[ -z "$LLAMA_SERVER" ]]; then
  if command -v llama-server >/dev/null 2>&1; then LLAMA_SERVER="$(command -v llama-server)"
  elif [[ -x "$HOME/llama.cpp/build/bin/llama-server" ]]; then LLAMA_SERVER="$HOME/llama.cpp/build/bin/llama-server"
  else echo "ERROR: llama-server not found." >&2; exit 1; fi
fi
if [[ -z "$MODEL_PATH" ]]; then
  MODEL_PATH="$(find "$HOME/llama.cpp/models" -type f -iname '*Qwen2.5-1.5B*Q4_K_M*.gguf' -print -quit 2>/dev/null || true)"
fi
if [[ -z "$MODEL_PATH" || ! -f "$MODEL_PATH" ]]; then
  echo "ERROR: Qwen2.5-1.5B Q4_K_M GGUF not found." >&2
  echo "Download it first; or set MODEL_PATH=/full/path/to/model.gguf" >&2
  exit 1
fi
echo "Model: $MODEL_PATH"
echo "OpenAI-compatible endpoint: http://127.0.0.1:8080/v1"
echo "CPU mode; initial context 1024. Press Ctrl+C to stop."
exec "$LLAMA_SERVER" --model "$MODEL_PATH" --alias "Qwen2.5-1.5B-Instruct" \
  --host 127.0.0.1 --port 8080 --ctx-size "${CTX_SIZE:-1024}" \
  --n-gpu-layers "${GPU_LAYERS:-0}"
