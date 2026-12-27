# AntiGem skills - runtime source of truth

The installable, runtime skill library is maintained in **`antigem-source/AGENT_SKILLS/skills/`**. It contains 19 AgentSkills folders, each with a `SKILL.md`.

The Android app's `SharedAgentSkillsInstaller` installs that pack into every chat agent's native skills directory when the bridge comes online:
- Antigravity
- Claude Code
- OpenCode (all configured providers/models)
- Codex
- DeepSeek Harness
- OpenHands
- Local on-device models (task-matched skill bodies are injected into the Local system prompt)

This top-level folder contains earlier integration notes and design drafts only. It is **not** the install source. Do not point the app installer at this folder.

Skills are runtime instructions, not model-weight training. They do not grant tools, permissions, network access or capabilities absent from the host.
