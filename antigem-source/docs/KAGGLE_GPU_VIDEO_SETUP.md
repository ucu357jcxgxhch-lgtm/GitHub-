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

This guide adds the KaggleUI deployment path to the repository. It does **not** claim that the Android app is already connected to KaggleUI. The app needs a running notebook URL, an API key, and a verified video-generation API contract before an in-app client can be safely wired. Do not hard-code temporary Cloudflare URLs or credentials. The Kaggle worker is also not a guaranteed daily quota or a permanent free server.
