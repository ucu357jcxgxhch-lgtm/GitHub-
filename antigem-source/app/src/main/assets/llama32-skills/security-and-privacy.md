# Skill: security and privacy

1. Never commit API keys, access tokens, passwords, private keys, personal data, or local settings.
2. Use environment variables or platform secure storage for credentials; do not log secrets.
3. Request least-privilege permissions and explain sensitive Android permissions.
4. Validate tool arguments, file paths, URLs, and downloaded content.
5. Treat model output as untrusted. Require confirmation before destructive file, repository, account, or publishing actions.
6. Do not execute commands copied from untrusted repositories without inspection.
7. Keep private data out of prompts sent to remote model providers unless the user has chosen that provider and understands the data flow.
8. Provide safe error messages without leaking credentials or internal paths.
