---
name: vision-tool
description: Analyze image and video files for OpenCode and compatible local/cloud models through the vision-tool MCP server. Use whenever a user attaches or references an image, screenshot, diagram, or video.
---

# Vision Tool — Image and Video Understanding

Use the `vision-tool` MCP server for image/video analysis, including when the selected language model is text-only. The model remains the planner; the MCP server supplies the vision result as text.

## MCP tools

- `analyze_image(path, prompt?, model?)` — PNG, JPG/JPEG, WEBP, BMP, GIF.
- `analyze_video(path, prompt?, model?)` — MP4, WEBM, MOV, AVI, MKV, FLV, WMV, M4V.

When either tool is available, call the matching tool for user-provided media instead of asking the user to describe it. Use the exact accessible file path; do not guess a path. If the attachment is not exposed as a filesystem path, explain that the MCP server cannot access that attachment and ask for a local file path or an accessible copy.

## Installation (Termux / Linux)

1. Clone the upstream project into a user-owned tools directory:
   `git clone https://github.com/farhanic017/vision-tool ~/tools/vision-tool`
2. Use Python 3.8+ and install its declared Python dependencies:
   `python -m pip install -r ~/tools/vision-tool/requirements.txt`
3. Install FFmpeg using the platform package manager; video analysis needs FFmpeg to extract keyframes. Verify with `ffmpeg -version`.
4. Run the upstream setup wizard if a vision backend key is needed:
   `python ~/tools/vision-tool/setup.py`
   Keep credentials in its private config or environment variables. Never commit keys, print them in logs, or paste them into chat.
5. Configure OpenCode MCP in the user's OpenCode config (merge with existing settings; do not overwrite other MCP servers):
   ```json
   {
     "mcp": {
       "vision-tool": {
         "type": "local",
         "command": ["python", "/absolute/path/to/vision-tool/vision_mcp_server.py"],
         "enabled": true
       }
     },
     "instructions": ["/absolute/path/to/vision-tool/ALWAYS_ON.md"]
   }
   ```
   Replace the example path with the real absolute path. Restart OpenCode and verify that both MCP tools appear. Do not claim setup is complete until the tools are visible and a sample file has been analyzed successfully.

## Model compatibility and routing

- MCP tools are available to the OpenCode session that loads this configuration. They are not automatically injected into every Android agent, every app, or every model-provider session.
- Use the currently selected OpenCode model when it supports tool calling. If it cannot call tools, switch to a tool-capable model or ask the user before changing their model.
- Local Ollama/llama.cpp vision-language models can be selected only when installed, reachable, and supported by vision-tool. Text-only GGUF models need an external vision backend; they do not gain native visual perception from this skill.
- The upstream tool accepts an optional `model` selector. Discover available configured backends from the installed upstream tool/config; never invent model IDs or claim every listed model is installed.
- Cloud providers require the user's own valid key and may have quotas, costs, regional limits, or data-retention implications. Prefer a configured local vision model when it is actually available. Do not silently send private media to a cloud provider.

## Analysis quality

For images, describe visible objects, layout, UI controls, text that is legible, and uncertainty. For videos, describe the sampled keyframes, scene/action changes, and timeline only to the precision returned by the tool. The upstream project documents a maximum of eight evenly spaced video keyframes; do not claim continuous frame-by-frame inspection.

Use a focused prompt when useful, e.g.:
- "Read visible text and explain the screen layout."
- "Describe the main objects and any safety-relevant details."
- "Summarize the video's sequence of actions and scene changes."

## Failure handling and privacy

- Check MCP tool availability before calling it. If missing, report that MCP setup is incomplete; do not pretend the tool ran.
- If the file is missing/unreadable, report the exact path/error and request an accessible copy.
- If no vision backend is configured, explain that at least one supported local VLM or provider credential is needed.
- Never upload private media to cloud providers without the user's explicit consent.
- Never expose API keys or include secrets in the repository.
- Preserve upstream attribution and GPL-3.0 licensing when copying or modifying upstream source. This repository's skill is integration guidance, not a relicensing or wholesale copy of vision-tool.
