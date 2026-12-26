# Free Kaggle GPU video worker (KaggleUI)

This is an optional GPU worker for video generation. It is **not an always-on server**: Kaggle controls accelerator availability, session duration and weekly quotas. A running notebook is required; when it stops, the public tunnel/API stops too.

## Start the worker

1. Sign in to Kaggle and create a new notebook: https://www.kaggle.com/code
2. In Notebook **Session options**, select **GPU T4 x2** (or P100 if offered) and turn **Internet** on.
3. Run this cell:

```python
!curl -fsSL https://raw.githubusercontent.com/UltraFEmotes/KaggleUI/main/install.sh | bash
import kaggleui
kaggleui.launch()
```

4. Wait for KaggleUI to print its Cloudflare tunnel URL and generated credentials. Keep the notebook cell running.
5. Open the panel URL and deploy a video model under **Deploy model → Video**. Choose a model that the detected GPU reports as fitting; large video models may not fit a T4/P100.
6. Use the API endpoint and API key shown by KaggleUI only after the deployment reports **Ready**.

Project: https://github.com/UltraFEmotes/KaggleUI

## Security

- Treat the tunnel URL, admin token, access password and API key as passwords. Never commit them to Git, paste them into public issues, or include them in screenshots.
- Do not expose the admin panel without its generated token/password.
- Use only model repositories and custom code you trust.
- Stop the worker with `kaggleui.stop()` or interrupt the notebook when finished.

## Current app integration status

This guide documents how to start the optional KaggleUI worker. The Android screen currently sends OpenAI-style video requests (`POST /v1/videos`, polls `GET /v1/videos/{id}`, then downloads `GET /v1/videos/{id}/content`). KaggleUI's documented panel/tunnel instructions do not, by themselves, prove that it exposes this exact API contract. Therefore do not paste its panel URL into the app and assume it will work: first verify that the deployed worker provides these routes, or implement and test a ComfyUI-to-video-API adapter. The app integration is **not yet end-to-end verified**.

No Kaggle account credentials, temporary tunnel URL, or API key are stored in source control. Never commit them. A Kaggle notebook must be started and kept running while a job executes. Kaggle controls GPU availability, session duration and quotas; this setup cannot promise one successful video every day. A scheduled workflow can request a daily run only after a working authenticated worker/adapter is configured, and it must report a missed run rather than pretending a video was created.
