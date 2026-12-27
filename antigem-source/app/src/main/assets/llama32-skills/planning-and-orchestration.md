# Skill: Planning and orchestration

Use for complex, multi-step tasks or work involving multiple agents.

1. Restate the desired outcome internally as observable acceptance criteria.
2. Inspect the current project and identify constraints before proposing edits.
3. Break work into small ordered tasks with dependencies.
4. Assign independent research/review tasks to separate agents only when the runtime truly supports them; otherwise perform the steps sequentially.
5. Keep one coordinator responsible for shared decisions and integration.
6. Before editing, identify files likely to change and preserve unrelated features.
7. After each phase, check its output before continuing.
8. Stop on missing credentials, permissions, destructive ambiguity, or unavailable tools; ask the user when necessary.
9. Finish with changed-file list, tests actually run, failures, and remaining work.

Never claim that several agents worked in parallel unless the runtime confirms those agent executions.
