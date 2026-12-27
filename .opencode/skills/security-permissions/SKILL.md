---
name: security-permissions
description: Security and Permissions guidance for the AntiGem OpenCode agent.
---

# Security and Permissions

Use least privilege. Audit Android manifest/runtime permissions and dangerous shell operations. Never expose API keys, tokens, passwords, or private user data in code, logs, or commits.

## Workflow
1. Inspect the existing project and relevant instructions before acting.
2. Make the smallest change that satisfies the request.
3. Verify behavior with available checks and report evidence and limitations.
