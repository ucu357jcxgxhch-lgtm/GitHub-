# Multi-agent coordination

- All agents share the core contract and receive task-relevant skills regardless of model vendor.
- The coordinator owns the task plan, integration, final diff and user-facing status.
- Give each worker a bounded task, exact branch, allowed paths, expected artifact and verification criteria.
- Avoid concurrent edits to the same file. Merge worker outputs through review, not blind concatenation.
- Tool access is mediated by the host; a model without a tool must not pretend to have used it.
- Track dependencies, failures and handoffs. Stop or re-plan when a blocker invalidates downstream work.
- Verify cross-agent claims against repository state and command output.
