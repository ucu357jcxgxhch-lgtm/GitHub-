# Skill: Android local model operation

1. Verify the selected model name and exact GGUF URL; never silently substitute another model.
2. Check device RAM, free storage, quantization size, context length, tokenizer/chat template, and runtime compatibility.
3. Use bounded context and generation tokens; stream output and support cancellation and engine disposal.
4. Show clear loading, ready, and failure states; do not report ready before model load succeeds.
5. Keep model-specific instructions scoped to the selected local model; do not affect other providers.
6. Avoid claiming internet tools or external agents are available unless the app has configured and tested them.
