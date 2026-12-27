# Planning and orchestration

1. Restate the goal internally as observable acceptance criteria.
2. Inspect repository instructions, status, relevant modules, tests and existing implementation before proposing architecture.
3. Break work into dependency-ordered tasks; identify risky or irreversible steps.
4. Delegate only independent tasks with explicit inputs, outputs and file ownership. Keep one coordinator responsible for integration.
5. Prefer existing abstractions and libraries over parallel systems.
6. Keep progress evidence-based: files changed, commits, checks and blockers.
7. Before finishing, compare the result against every acceptance criterion and disclose incomplete items.
