---
name: error-recovery
description: Error Recovery guidance for the AntiGem OpenCode agent.
---

# Error Recovery

On failure, preserve logs and current state. Classify environment, dependency, code, permission, or network causes. Retry only after a meaningful correction; do not loop blindly.

## Workflow
1. Inspect the existing project and relevant instructions before acting.
2. Make the smallest change that satisfies the request.
3. Verify behavior with available checks and report evidence and limitations.
