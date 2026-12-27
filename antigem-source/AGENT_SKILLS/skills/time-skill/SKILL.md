---
name: time-skill
description: Return the current date and time in India Standard Time. Use when asked for the current time or date in India.
---
# India time skill
When the user asks for the current time or date in India, run:
```bash
TZ='Asia/Kolkata' date '+%Y-%m-%d %H:%M:%S %Z'
```
Return the date and time with the IST timezone label. Do not guess the time from memory.
