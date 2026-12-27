---
name: security-and-privacy
description: Protect secrets, user data, permissions and trust boundaries during coding, tool use and automation.
---
# Security and privacy
- Never print, log, commit or transmit secrets unnecessarily. Redact credentials in diagnostics.
- Validate external input at trust boundaries; use parameterized queries and safe serialization.
- Apply least privilege to tools, filesystem access, network access and Android permissions.
- Avoid shell interpolation of untrusted input; prefer argument arrays and safe APIs.
- Protect user data in logs, caches, backups and crash reports.
- Do not weaken TLS, signature checks, sandboxing, permission prompts or policy controls to make a demo work.
- Add security tests for authorization boundaries and malformed input where relevant.
