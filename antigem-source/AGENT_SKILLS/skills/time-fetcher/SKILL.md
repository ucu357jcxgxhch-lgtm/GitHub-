---
name: time-fetcher
description: Fetch the current date and time in India Standard Time. Use when a task needs exact current India time or date.
---
# India time fetcher

Run the command:
```bash
TZ='Asia/Kolkata' date '+%Y-%m-%d %H:%M:%S %Z'
```

Return these fields:
- `time`: the time portion (HH:MM:SS)
- `timezone`: IST (UTC+5:30)
- `formatted`: the full command output

Use the actual command result. Never guess or reuse a stale timestamp.
