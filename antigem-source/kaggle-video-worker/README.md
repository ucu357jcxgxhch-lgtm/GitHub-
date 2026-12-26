# AntiGem Kaggle GPU video worker

This adds a real API worker for the existing Android screen. It uses **Kaggle GPU + THUDM/CogVideoX-2b** through Diffusers and implements the exact routes expected by `KaggleVideoScreen.kt`:

- `POST /v1/videos`
- `GET /v1/videos/{id}`
- `GET /v1/videos/{id}/content`

## Kaggle setup (manual, free tier subject to quota)

1. Open https://www.kaggle.com/code and create a notebook.
2. Select a GPU accelerator (T4; availability and quota are controlled by Kaggle). Enable Internet.
3. Add the repository as notebook input or clone it, then run:

```bash
!git clone --depth 1 --branch antigem-import https://github.com/ucu357jcxgxhch-lgtm/GitHub-.git
%cd GitHub-/antigem-source/kaggle-video-worker
!pip install -r requirements.txt
```

4. Set a private API key in the notebook session (do not commit it):
```python
import getpass, os
os.environ["VIDEO_API_KEY"] = getpass.getpass("Create a long random API key: ")
```
5. Start the API in a notebook cell:
```bash
!uvicorn server:app --host 0.0.0.0 --port 8000
```
6. In a second cell, create a temporary Cloudflare quick tunnel (no Cloudflare account required):

```bash
!wget -q https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64 -O /kaggle/working/cloudflared
!chmod +x /kaggle/working/cloudflared
!/kaggle/working/cloudflared tunnel --url http://127.0.0.1:8000 --no-autoupdate
```

Copy the generated HTTPS trycloudflare.com address into the app's Server URL. Keep this cell and the API cell running. The quick-tunnel address changes when restarted. The endpoint is internet-reachable, so protect it with the long random Bearer key and never share the URL or key publicly.

## Android app settings

- Server URL: the worker's HTTPS tunnel URL (no trailing slash).
- API key: the value entered as `VIDEO_API_KEY` in the notebook.
- Model: `THUDM/CogVideoX-2b`.

The worker returns MP4 at the exact download route used by the app. It loads the model on first request and uses Diffusers CPU offload to reduce VRAM pressure. Generation may be slow and can fail on a limited accelerator; the 2B model is not guaranteed to fit or run within Kaggle's session/quota limits. The current worker is a single-job prototype, not an always-on service or guaranteed daily scheduler. Keep prompts short and start with 5 seconds.

## Security and limitations

Never put Kaggle credentials, tunnel URLs, or API keys in GitHub source or screenshots. Kaggle GPU is temporary and quota-limited; this does not promise one video every day. The first generation downloads model weights and can take substantial time and disk space. Verify `/health` and run a short test before relying on it.
