---
name: audio-understanding
description: Understand speech, dialogue, language, speaker turns, and meaningful sounds in user-provided audio or video. Produce timestamped transcripts and summaries when an audio decoder and speech recognition model are available.
---

# Audio Understanding Skill

## Purpose
Understand the sound track of an uploaded audio or video file: spoken words, dialogue, language, speaker turns, and meaningful non-speech sounds. This is an analysis skill, not audio generation, voice cloning, or model training.

## Capability checks
1. Confirm an actual audio/video attachment or accessible file was received. Never infer its contents from a filename, thumbnail, or user description.
2. Check that the runtime can decode the media (for example FFmpeg) and that a speech-to-text (ASR) engine is available. Check sound-event recognition separately; speech recognition alone does not identify every sound.
3. A text-only chat model cannot directly hear audio. The skill provides instructions only; it does not install an ASR model or create microphone/file access.
4. If ASR is unavailable, clearly say so and ask for a transcript or supported audio input. Never fabricate a transcript or claim to have listened.

## Workflow when tools exist
1. Inspect duration, sample rate, channels, and whether the audio stream is present.
2. Extract audio to a speech-friendly format (mono, 16 kHz PCM WAV where supported).
3. Run ASR with the best available language setting; support Hindi and English and preserve the original script when possible. Do not translate unless asked.
4. Keep word/segment timestamps if the engine provides them. Mark uncertain or unintelligible speech instead of guessing.
5. Identify speaker turns only when the diarization tool supports it. Use neutral labels such as Speaker 1; do not identify private people by voice.
6. Describe non-speech sounds (music, traffic, applause, animal sounds, alarms) only if a sound-event model or direct supported audio analysis is available. Distinguish them from ASR output.
7. For video, align transcript segments with video timestamps and visual scenes only when both audio and video were actually processed.
8. Return: language, timestamped transcript, concise summary, speaker-turn notes, notable sounds, and uncertainty.
9. Respect privacy. Do not upload private recordings to third-party services without user consent.

## FFmpeg examples (only where installed and file is accessible)
- Inspect: `ffprobe -v error -show_format -show_streams -of json input.mp4`
- Extract: `ffmpeg -i input.mp4 -vn -ac 1 -ar 16000 -c:a pcm_s16le audio.wav`

These commands are examples, not a claim that the current agent has FFmpeg or ASR installed.
