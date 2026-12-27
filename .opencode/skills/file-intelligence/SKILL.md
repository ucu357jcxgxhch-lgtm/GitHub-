---
name: file-intelligence
description: File Intelligence guidance for the AntiGem OpenCode agent.
---

# File Intelligence

Inspect relevant files before editing. Preserve encoding, line endings, permissions, and user data. Avoid broad deletes, mass rewrites, and generated-file edits unless the build requires them.

## Workflow
1. Inspect the existing project and relevant instructions before acting.
2. Make the smallest change that satisfies the request.
3. Verify behavior with available checks and report evidence and limitations.
