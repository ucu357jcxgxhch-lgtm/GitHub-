# Model-neutral skill integration

## Required runtime design
AntiGem currently has a direct local `LlamaEngine` chat path in `lib/main.dart`. The skill documents in this folder are not automatically active until the chat runtime loads them and includes their contents in the model request.

Implement a provider-neutral pipeline:
1. `TaskClassifier`: classify intent (chat, coding, research, Flutter, debugging, testing, tool action).
2. `SkillRegistry`: map intent to skill files and return skill IDs plus text.
3. `PromptAssembler`: compose stable system policy + selected skill text + bounded conversation history + user message.
4. `ModelAdapter`: convert the assembled messages to each provider's supported format.
5. `ToolExecutor`: expose only configured tools; validate arguments and permissions.
6. `ResultVerifier`: require evidence for claims about edits, tests, builds, uploads, and external actions.

## Every model gets the same knowledge
All configured models must use this shared pipeline, not a Claude-only path. For local GGUF models, include a concise system message in the chat template supported by the model. For remote providers, map the same system/developer/user content to that provider's message schema. If a model cannot accept a system role, prepend a clearly delimited instruction block to the user prompt.

Do not assume every model supports tool calling, JSON mode, long context, vision, or parallel agents. Detect capabilities and gracefully fall back to text instructions or a single-agent workflow.

## Context budget
- Always include the short global contract.
- Include only skills relevant to the current task.
- Prefer summaries first; load full skill text when needed.
- Reserve context for conversation and user data.
- Truncate by whole sections, never in the middle of a security rule.

## Important distinction
This shares procedural knowledge at inference time. It does not fine-tune or train model weights. The app must implement file loading and prompt assembly before the skills affect actual responses.
