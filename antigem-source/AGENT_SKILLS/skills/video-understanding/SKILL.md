---
name: video-understanding
description: Analyze user-provided videos across chat agents. Extract representative frames and audio/transcripts when tools are available, then provide timestamped scene descriptions, actions, objects, dialogue, and summaries. Never claim to have watched media that was not actually decoded.
---

# Video Understanding Skill

## Purpose
Help the active chat agent understand an attached or supplied video, not generate a new video. This skill is shared by every agent that installs the repository's portable AgentSkills pack. Skill availability does not make a text-only model multimodal and does not grant media-processing tools.

## Required capability check
1. Confirm that the chat actually received a video attachment or accessible video file/URL. Do not infer video contents from its filename, thumbnail, or the user's description.
2. Check whether this agent has a video decoder/frame-extraction tool (for example FFmpeg) and an image-capable model or vision endpoint. Check audio transcription capability separately.
3. If a capability is missing, say exactly what is unavailable. Do not claim to see the video. Ask for screenshots/key frames or a transcript as a fallback.
4. A text-only model (including Llama 3.2 1B Instruct and Qwen 2.5 0.5B) cannot directly understand video. A skill is instructions, not model training or a vision encoder.

## Analysis workflow when tools exist
1. Inspect metadata: duration, dimensions, frame rate, orientation, codec and audio presence.
2. Sample frames across the full duration (start, middle, end and scene changes); avoid sending every frame. Keep timestamps attached to each frame.
3. If audio is available and permitted, transcribe speech and note meaningful non-speech sounds. Keep audio timestamps.
4. Send sampled frames to a vision-capable model. Combine visual observations with the transcript; do not use transcript alone to invent visual events.
5. Produce: concise overview, timestamped scene-by-scene events, visible people/objects/actions, readable on-screen text, spoken dialogue summary, and uncertainties.
6. For questions about a specific moment, inspect nearby frames and quote the timestamp. Distinguish directly observed facts from inference.
7. Respect privacy. Do not identify unknown private people or infer sensitive traits.

## FFmpeg examples (only where FFmpeg is installed and the file is accessible)
- Metadata: `ffprobe -v error -show_format -show_streams -of json input.mp4`
- Sample one frame every 3 seconds: `ffmpeg -i input.mp4 -vf "fps=1/3,scale=768:-1" frames/%04d.jpg`
- Extract audio for transcription: `ffmpeg -i input.mp4 -vn -ac 1 -ar 16000 audio.wav`

These commands are examples, not a claim that the current agent can execute them. Do not upload private videos to third-party services without the user's consent.
