# Skill: Fine-tuning and model evaluation

1. First identify the exact base model, architecture, tokenizer, quantization, license, and supported training method.
2. Distinguish prompt-time Skills/RAG from weight training: loading instructions does not fine-tune model weights.
3. Choose LoRA/QLoRA or another supported method only when compatible with the model and available hardware.
4. Keep an untouched baseline and held-out evaluation set; compare before/after on the same prompts.
5. Track hyperparameters, seed, dataset version, checkpoints, loss, and evaluation results.
6. Do not attempt full fine-tuning on a low-memory Android phone unless the required training stack and resources are verified; prepare data on-device only if feasible and train on suitable hardware.
7. Never claim training succeeded without a completed run, saved adapter/checkpoint, and evaluation evidence.
