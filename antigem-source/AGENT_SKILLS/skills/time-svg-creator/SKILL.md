---
name: time-svg-creator
description: Creates an SVG time card showing the current time for India. Writes the SVG to artifacts/time/india-time.svg and updates artifacts/time/output.md.
allowed-tools: Write, Read
---

# Time SVG Creator Skill

Creates a visual SVG time card for India, UAE and writes the output files.

## Task

You will receive three fields from the calling context: `time`, `timezone`, and `formatted`. Create an SVG time card and write both the SVG and a markdown summary.

## Instructions

1. **Create SVG** — Use the SVG template from [reference.md](reference.md), replacing placeholders with actual values
2. **Write SVG file** — Write to `artifacts/time/india-time.svg`
3. **Write summary** — Write to `artifacts/time/output.md` using the markdown template from [reference.md](reference.md)

## Rules

- Use the EXACT time values provided — NEVER re-fetch or recalculate
- The SVG must be self-contained and valid
- Both output files go in the `artifacts/time/` directory

## Additional resources

- For SVG template, output template, and design specs, see [reference.md](reference.md)
- For example input/output pairs, see [examples.md](examples.md)
