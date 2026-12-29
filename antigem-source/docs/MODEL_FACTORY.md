# JAMNAI AI Model Factory

This folder defines the shared Model Factory workflow for every agent that loads the shared AGENT_SKILLS catalog. The OpenCode copy lives at `.opencode/skills/model-factory/SKILL.md`.

See the upstream Hugging Face skill repository: https://github.com/huggingface/skills

Core upstream skills to install/use on demand:
- `hf-mem` — GPU memory estimation
- `huggingface-datasets` — dataset inspection and validation workflows
- `trl-training` — SFT/DPO/GRPO training with TRL
- `huggingface-trackio` — experiment metrics and progress
- `hf-cli` — Hugging Face Hub authentication and artifact operations

## Important
This integration provides reusable agent instructions and a workflow contract. It does not itself provide a GPU, execute training, or make a model READY. Paid compute must not start without explicit approval. Qwen3-0.6B is the first pilot; see the skill for gates, rough VRAM planning and export requirements.
