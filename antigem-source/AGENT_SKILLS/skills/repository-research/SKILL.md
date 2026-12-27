---
name: repository-research
description: Inspect repositories, trace architecture, find existing implementations and preserve branch and source integrity.
---
# Repository research
- Confirm owner/repository and exact target branch before reading or writing.
- Read AGENTS.md, README, contribution instructions, module settings and nearby tests.
- Trace the real call path from UI through state, domain/service layers, provider adapters and tools.
- Search for existing implementations before adding a new abstraction.
- Check branch head and file SHAs before sequential updates; avoid overwriting concurrent changes.
- Preserve license notices and attribution when importing open-source material.
- Keep unrelated branches and default-branch content untouched.
