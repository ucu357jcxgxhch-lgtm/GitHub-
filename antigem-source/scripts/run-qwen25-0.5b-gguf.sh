#!/data/data/com.termux/files/usr/bin/bash
# Start the user's Qwen2.5-0.5B-Instruct Q3_K_M GGUF through llama.cpp.
# Override MODEL_PATH or LLAMA_SERVER if your files are in another location.

set -euo pipefail

MODEL_PATH="${MODEL_PATH:-}"
LLAMA_SERVER="${LLAMA_SERVER:-}"

if [[ -z "$LLAMA_SERVER" ]]; then
  if command -v llama-server >/dev/null 2>&1; then
    LLAMA_SERVER="$(command -v llama-server)"
  elif [[ -x "$HOME/llama.cpp/build/bin/llama-server" ]]; then
    LLAMA_SERVER="$HOME/llama.cpp/build/bin/llama-server"
  else
    echo "ERROR: llama-server not found. Build llama.cpp or set LLAMA_SERVER=/path/to/llama-server" >&2
    exit 1
  fi
fi

if [[ -z "$MODEL_PATH" ]]; then
  MODEL_PATH="$(find "$HOME/llama.cpp/models" -type f \
    -iname '*Qwen2.5-0.5B*Q3_K_M*.gguf' -print -quit 2>/dev/null || true)"
fi

if [[ -z "$MODEL_PATH" || ! -f "$MODEL_PATH" ]]; then
  echo "ERROR: Qwen GGUF not found." >&2
  echo "Set it explicitly: MODEL_PATH=/full/path/to/model.gguf $0" >&2
  exit 1
fi

echo "Model: $MODEL_PATH"
echo "Server: $LLAMA_SERVER"
echo "OpenAI-compatible endpoint: http://127.0.0.1:8080/v1"
echo "Press Ctrl+C to stop."

exec "$LLAMA_SERVER" \
  --model "$MODEL_PATH" \
  --alias "Qwen/Qwen2.5-0.5B-Instruct-GGUF:Q3_K_M" \
  --host 127.0.0.1 \
  --port 8080 \
  --ctx-size "${CTX_SIZE:-2048}" \
  --n-gpu-layers "${GPU_LAYERS:-0}"
