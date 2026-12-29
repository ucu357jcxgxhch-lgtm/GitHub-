---
name: model-factory
description: Plan, prepare, train, evaluate, package and deploy language models with Hugging Face tooling. Use for dataset generation/validation, SFT, DPO, GRPO, LoRA/QLoRA, checkpoint resume, benchmarking, GGUF quantization and Ollama deployment.
---

# JAMNAI AI — Autonomous Model Factory

## Safety and READY contract

- Never start a paid GPU, Hugging Face Job, cloud notebook, hosted endpoint or other billable compute without explicit user approval of provider, GPU type, estimated cost and maximum runtime.
- Prefer local CPU/GPU and free runtimes. A free tier is not guaranteed capacity; check quota and availability before submitting.
- Treat training as a state machine: DRAFT → DATA_VALIDATED → CONFIGURED → TRAINING → EVALUATING → EXPORTED → READY, or FAILED/CANCELLED.
- READY is allowed only after training completed, the saved checkpoint loads, evaluation and regression checks pass, exported files pass integrity checks, and Ollama smoke test passes when Ollama deployment is requested. Never infer success from a queued job or a produced file alone.
- Keep base model, dataset, code, tokenizer, config, training run, metrics and artifact hashes versioned. Never overwrite the last READY model.
- Store tokens in the OS/app secret store or environment variables; never commit tokens, datasets with private data, or credentials.

## Supported workflows

1. Inspect model card, license, architecture, tokenizer, context length and required hardware. Use `hf-mem` for estimates before download/training.
2. Generate or import datasets; retain provenance and a deterministic seed. Validate schema, empty/duplicate rows, malformed conversations, PII/secrets, unsafe content, train/eval leakage and split balance. Produce a validation report and immutable dataset revision.
3. Choose method:
   - SFT: supervised instruction/chat examples.
   - DPO: prompt + chosen + rejected preference pairs; validate pair consistency.
   - GRPO: prompt/reward setup; require a deterministic, tested reward function and a small dry run.
   - LoRA/QLoRA: default parameter-efficient path; record rank, alpha, dropout, target modules, quantization and trainable parameter count.
4. Pin compatible versions of Python, PyTorch, Transformers, Datasets, TRL, PEFT, Accelerate, bitsandbytes (where supported), Trackio and llama.cpp. Verify platform support before selecting QLoRA; bitsandbytes may not support the target device.
5. Run a tiny smoke test first, then a bounded pilot. Use gradient accumulation, sequence-length limits, mixed precision only when supported, periodic evaluation and checkpoint saving.
6. Save checkpoints and trainer state at configured intervals. Resume only from a verified checkpoint with matching model/tokenizer/config/dataset fingerprints. Keep logs and metrics (loss, eval loss, learning rate, steps/sec, GPU memory, throughput and method-specific reward/preference metrics).
7. Evaluate against a held-out split and a baseline using task-relevant metrics, plus a small manually reviewed sample. Detect regressions, NaNs, empty generations and tokenizer mismatch. Record benchmark commands and results.
8. Export the adapter and/or merged model. For GGUF, use a compatible llama.cpp conversion script, validate tokenizer/model metadata, then quantize (for example Q4_K_M or Q5_K_M) and run a local inference smoke test.
9. Deploy to Ollama only after export validation. Create a versioned Modelfile, import the GGUF, run prompt/response checks and record the Ollama model tag.
10. Mark READY only when every required gate passes. Export a manifest with model/dataset revisions, method, hyperparameters, checkpoint, metrics, benchmark, artifact SHA-256, quantization, Ollama tag and timestamps.

## Initial pilot: Qwen3-0.6B

- Start with the official Qwen3-0.6B model card and license; pin an immutable revision.
- Use a small, clean, legally usable instruction dataset with a held-out evaluation split.
- First run a short LoRA SFT pilot with conservative sequence length and batch size. Do not launch DPO/GRPO until the SFT pipeline, reward/preference data and evaluation gates are verified.
- QLoRA is conditional on supported NVIDIA CUDA + bitsandbytes. Do not assume it works on Android, CPU, ROCm or Apple hardware.
- Compare the fine-tuned model to the untouched base model before export.

## GPU memory planning (rough planning ranges, not guarantees)

Weights-only lower bounds for 16-bit are approximately 2 bytes × parameter count; training also needs activations, gradients, optimizer states, temporary buffers and CUDA overhead. LoRA reduces trainable-state memory but not base weights; QLoRA reduces base-weight storage but still needs activation memory.

| Model size | 4-bit inference weights only | Practical LoRA/QLoRA training planning |
|---|---:|---:|
| 0.6B | ~0.4–0.6 GB | ~4–8 GB VRAM |
| 1.5B | ~0.9–1.2 GB | ~6–10 GB VRAM |
| 3B | ~1.8–2.2 GB | ~8–16 GB VRAM |
| 7B | ~4–5 GB | ~16–24 GB VRAM |
| 14B | ~8–9 GB | ~24–48 GB VRAM |
| 32B | ~18–20 GB | ~48–80+ GB VRAM |
| 70B | ~40–45 GB | ~80–160+ GB VRAM |

Actual needs vary substantially with sequence length, batch size, optimizer, checkpointing, attention implementation and method. Run an estimator and a pilot; do not promise a fit from this table.

## Required UI/report fields

Show model/base revision, method, dataset validation, compute target and estimated cost, approval state, run status, progress/step, loss and metrics, checkpoint/resume path, logs, evaluation gates, export formats, quantization, Ollama tag and READY/FAILED reason. Paid compute must remain disabled until explicit approval is captured.

## Agent behaviour

Use the Hugging Face skills `hf-mem`, `huggingface-datasets`, `huggingface-trackio` and `trl-training` where available. Coordinate dataset, trainer, evaluator and exporter as separate roles, but share one run manifest and one READY gate. Report what actually ran; never fabricate training, evaluation, benchmark or deployment results.
