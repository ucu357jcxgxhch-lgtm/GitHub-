# AntiGem shared agent skills

This directory is the model-neutral skill library for every agent/model that AntiGem can run. These are runtime instructions and reusable procedures, not model-weight training.

## Required runtime contract
Every model adapter (Claude Code, OpenCode, Codex, DeepSeek Harness, Antigravity and any later provider) must receive the same core safety, repository, verification and tool-use contract. Before each task, the host should classify intent, load the core skill plus the relevant task skills, assemble them within the model's context budget, then pass the result to the selected agent/model. Tool permissions remain host-enforced; prompt text never grants a tool permission.

Recommended pipeline: TaskClassifier -> SkillRegistry -> PromptAssembler -> Agent/Model Adapter -> Tool Executor -> Result Verifier.

## Skill selection
- Always load `core/agent-contract.md`.
- Repository changes: `skills/repository-research.md`, `skills/planning-and-orchestration.md`.
- Code changes: `skills/coding-and-debugging.md`.
- Android/Kotlin/Gradle: `skills/android-kotlin-build.md`.
- Tests/release: `skills/testing-and-review.md`.
- Web/MCP/browser: `skills/web-research-and-mcp.md`.
- Security/secrets: `skills/security-and-privacy.md`.
- Long tasks and multi-agent work: `skills/agent-coordination.md`.

## Integration requirement
A checked-in skill pack alone does not connect skills to models. The AntiGem runtime must load these files and inject selected skill text into every supported agent's system/developer instruction path. Keep this library model-neutral; provider-specific adapters should only translate messages and tool schemas. Verify actual prompt assembly for each adapter before claiming a model is covered.

## Quality rules
Never claim a feature, test, build, upload, or deployment succeeded without evidence. Preserve existing user features. Make minimal scoped changes. Run the relevant checks when the user authorizes them. Report exact branch, commit, test/build status, and known limitations.
