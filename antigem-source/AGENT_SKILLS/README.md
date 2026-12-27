# Shared AntiGem Agent Skills

This portable AgentSkills library is installed into every chat agent's native user-level skills directory.

## Included skills

Core engineering: agent-contract, planning-and-orchestration, repository-research, coding-and-debugging, android-kotlin-build, testing-and-review, web-research-and-mcp, security-and-privacy, agent-coordination.

Game development: **3d-battle-royale-game-creator** — original third-person battle-royale design, human-like heroes, 3D asset pipeline, animation, weapons/combat, abilities, maps, gameplay, mobile HUD, multiplayer architecture, audio, Android optimization and testing.\n\nLocal assistant: **local-ai-web-research-and-legal-helper** — web research/tool-use guidance, GitHub workflows, source-backed knowledge catalogues, safe India-aware legal information and privacy/security checks. See its official source catalogue; links are not downloaded training data.

Imported and adapted from [shanraisshan/claude-code-best-practice](https://github.com/shanraisshan/claude-code-best-practice) (MIT): agent-browser, presentation-structure, presentation-styling, vibe-to-agentic-framework, time-skill, time-fetcher, time-svg-creator, weather-fetcher and weather-svg-creator. Time and time/weather examples are adapted for general use and India.

## Runtime behavior

The app installs these skill folders for Antigravity, Claude Code, OpenCode, Codex, DeepSeek Harness, OpenHands and Local. All model choices within an agent share that agent's skill directory. Skills are runtime guidance; they do not train model weights or grant tools or permissions.

Local models have no file-reading tool, so the app injects only the core contract plus task-matched skill bodies, with a prompt-size cap. The Local chat prompt matcher selects the battle-royale skill for game, hero, weapon, map, animation and multiplayer requests. CLI agents use their native progressive-disclosure skill loaders.
