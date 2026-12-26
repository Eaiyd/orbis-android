# Orbis — Multi-Model AI Studio for Android

<p align="center">
  <img src="assets/orbis-logo.png" width="120" alt="Orbis Logo" />
</p>

**Orbis** is a calm, rounded, Gemini-style Android app that connects to any HTTPS AI API using your own **Base URL** and **API key**. Auto-detects **OpenAI-compatible**, **Google Gemini**, and **Anthropic** formats, encrypts your key with **Android Keystore**, and lets you chat, generate images, and synthesize speech from one app.

- **Repository name:** `orbis-android`
- **App name:** `Orbis` (`app.orbis`)
- **Min Android:** 8.0 (API 26) • **Target:** API 36 • **Compile:** API 37

---

## How to Build & Install the APK Using Only Your Phone (Chrome)

1. **Create a new GitHub repository**
   - Open [github.com](https://github.com) in Chrome on your phone and tap **+** → **New repository**.
   - Name it **`orbis-android`** (Public or Private — no API keys are stored in the repo).
   - Tap **Create repository**.

2. **Upload this project**
   - Unzip `orbis-android.zip` on your phone.
   - In GitHub (switch Chrome to **Desktop site** if needed), upload all files and folders (including `.github/workflows/android-ci.yml`).
   - *(Optional for persistent app updates without losing data)*: Under **Settings → Secrets and variables → Actions**, add:
     - `SIGNING_KEYSTORE_BASE64`
     - `KEYSTORE_PASSWORD`
     - `KEY_ALIAS`
     - `KEY_PASSWORD`
     If omitted, GitHub Actions still builds an installable debug-signed release APK.

3. **Wait for GitHub Actions to build your APK**
   - Open the **Actions** tab in your repo.
   - Tap the latest **Build Orbis APK** run (or run it manually via **Run workflow**).
   - Wait for the green checkmark (tests + Android Lint + APK build).

4. **Download & install on your phone**
   - Scroll to the bottom of the workflow run page under **Artifacts**.
   - Tap **`Orbis-APK-build-<number>`** to download the zip in Chrome.
   - Unzip it and tap the `.apk` file to install (allow **Install unknown apps** for Chrome/Files when prompted).
   - Open **Orbis**, go to **Menu → Provider Setup**, paste your **Base URL** and **API key**, and tap **Connect & Fetch Models**.
