import os
import threading
import time
import uuid
from pathlib import Path

import torch
from diffusers import CogVideoXPipeline
from diffusers.utils import export_to_video
from fastapi import FastAPI, Header, HTTPException
from fastapi.responses import FileResponse
from pydantic import BaseModel, Field

MODEL_ID = os.getenv("VIDEO_MODEL", "THUDM/CogVideoX-2b")
API_KEY = os.environ["VIDEO_API_KEY"]
OUTPUT_DIR = Path(os.getenv("VIDEO_OUTPUT_DIR", "/kaggle/working/videos"))
OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

app = FastAPI(title="AntiGem Kaggle GPU Video API")
jobs = {}
lock = threading.Lock()
pipe = None

class VideoRequest(BaseModel):
    model: str = MODEL_ID
    prompt: str = Field(min_length=3, max_length=2000)
    seconds: int = Field(default=5, ge=1, le=8)
    size: str = "720x480"

def authorize(value):
    if not value or value != f"Bearer {API_KEY}":
        raise HTTPException(status_code=401, detail="Invalid API key")

def load_pipeline():
    global pipe
    if pipe is None:
        pipe = CogVideoXPipeline.from_pretrained(
            MODEL_ID, torch_dtype=torch.float16, use_safetensors=True
        )
        pipe.enable_model_cpu_offload()
        pipe.vae.enable_slicing()
        pipe.vae.enable_tiling()
    return pipe

def run_job(job_id, prompt, seconds):
    try:
        with lock:
            jobs[job_id]["status"] = "running"
            jobs[job_id]["message"] = "Loading model and generating video on Kaggle GPU"
        generator = torch.Generator(device="cpu").manual_seed(int(time.time()) % 2**31)
        result = load_pipeline()(
            prompt=prompt,
            num_frames=max(17, min(49, seconds * 8 + 1)),
            num_inference_steps=30,
            guidance_scale=6,
            generator=generator,
        )
        output = OUTPUT_DIR / f"{job_id}.mp4"
        export_to_video(result.frames[0], str(output), fps=8)
        with lock:
            jobs[job_id].update(status="completed", progress=100, message="Video ready", file=str(output))
    except Exception as exc:
        with lock:
            jobs[job_id].update(status="failed", message=f"{type(exc).__name__}: {exc}")

@app.get("/health")
def health():
    return {"status": "ok", "model": MODEL_ID, "cuda": torch.cuda.is_available(),
            "gpu": torch.cuda.get_device_name(0) if torch.cuda.is_available() else None}

@app.post("/v1/videos")
def create_video(body: VideoRequest, authorization: str | None = Header(default=None)):
    authorize(authorization)
    if body.model != MODEL_ID:
        raise HTTPException(status_code=400, detail=f"Use model name: {MODEL_ID}")
    job_id = uuid.uuid4().hex
    with lock:
        jobs[job_id] = {"id": job_id, "status": "queued", "progress": 0, "message": "Queued"}
    thread = threading.Thread(target=run_job, args=(job_id, body.prompt, body.seconds), daemon=True)
    thread.start()
    return {"id": job_id, "status": "queued"}

@app.get("/v1/videos/{job_id}")
def get_video(job_id: str, authorization: str | None = Header(default=None)):
    authorize(authorization)
    with lock:
        job = jobs.get(job_id)
        if not job:
            raise HTTPException(status_code=404, detail="Unknown video job")
        return {k: v for k, v in job.items() if k != "file"}

@app.get("/v1/videos/{job_id}/content")
def download_video(job_id: str, authorization: str | None = Header(default=None)):
    authorize(authorization)
    with lock:
        job = jobs.get(job_id)
    if not job or job.get("status") != "completed" or not Path(job["file"]).is_file():
        raise HTTPException(status_code=409, detail="Video is not ready")
    return FileResponse(job["file"], media_type="video/mp4", filename=f"{job_id}.mp4")
