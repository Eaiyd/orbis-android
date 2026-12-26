# Implementation Plan — Orbis (Android Multi-Model AI App)

**Prepared:** 26 December 2026  
**Original App Name:** **Orbis** (placeholder original name — no Google/Gemini names, logos, icons, or proprietary fonts; easy to rename before Phase 1).

> **Note on Repository Connection:** No GitHub repository is connected in this session. `docs/API_NOTES.md` and `docs/PLAN.md` have been created locally in `docs/` for your review and approval before any Android source code is written.

---

## 1. Verified Technology Stack (Version Catalog — `gradle/libs.versions.toml`)

Versions checked against late-2026 Android release documentation and active project dependency dashboards:

| Area | Library / Tool | Pinned Version | Notes |
| --- | --- | --- | --- |
| Build | AGP | `9.1.x` (built-in Kotlin support) | Required by Compose 1.12 / `compileSdk 37` |
| Build | Gradle | `9.x` | Required by AGP 9 |
| Language | Kotlin | `2.4.20` | With matching Compose Compiler plugin & `kotlinx-serialization` |
| Annotation Processing | KSP | `2.3.x` (KSP2) | Independently versioned from Kotlin |
| SDK Levels | `minSdk` / `targetSdk` / `compileSdk` | `26` / `36` / `37` | Android 8.0+ floor; latest stable API levels |
| UI | Jetpack Compose BOM | `2026.12.00` (Compose 1.12, Material 3 `1.4.0`) | No explicit versions on BOM-managed artifacts |
| Core & Lifecycle | `core-ktx` / `lifecycle-runtime-ktx` | `1.19.1` / `2.11.1` | `collectAsStateWithLifecycle` |
| Navigation | `navigation3-runtime` / `navigation3-ui` | `1.2.2` | Observable back stack; adaptive-ready |
| DI | Hilt | `2.61` | With `hilt-work` for WorkManager injection |
| Database | Room 3 (`androidx.room3`) | `3.0.3` | Kotlin/coroutines-only, KSP required, explicit migrations |
| Preferences | DataStore | `1.3.0` | Settings, theme, active profile ID, auto-save toggle |
| Networking | OkHttp + `kotlinx-serialization-json` | `5.5.0` / `1.11.0` | Streaming SSE parsing with coroutine cancellation |
| Background Jobs | WorkManager | `2.12.0` | Exponential backoff, survives process death & reboot |
| Images | Coil 3 (`coil-compose`, `coil-network-okhttp`, `coil-gif`) | `3.7.0` | Auth header stripped for external media hosts |
| Audio/Video | Media3 | `1.11.x` | ExoPlayer playback for generated video & speech |
| Splash | `core-splashscreen` | `1.2.0` | Clean launch transition |
| Testing | JUnit, Coroutines Test, OkHttp MockWebServer, MockK, Compose UI Test | `mockk 1.14.13` + BOM test APIs | Unit + mock-server integration + UI tests |

*Before Phase 1 starts in Gradle, we will resolve exact patch tags from Maven Central/Google Maven in the build environment so every dependency downloads cleanly without version drift.*

---

## 2. Architecture (3-Layer MVVM + Unidirectional Data Flow)

```text
app/src/main/java/app/orbis/
├── ui/                          # Compose screens, Material 3 theme, ViewModels (immutable UiState + Events)
│   ├── theme/                   # Light, Dark, System, optional Dynamic Color (original tokens & font)
│   ├── home/                    # Greeting, suggestion chips per model type, floating input bar
│   ├── chat/                    # Streaming Markdown/code chat, edit/resend, regenerate, switch model
│   ├── setup/                   # Profiles list, Base URL + masked API key, auto-detect, Connect
│   ├── models/                  # Model selector bottom sheet (search, Favourites, Recent, group tabs)
│   ├── media/                   # Image generator, Speech TTS, Transcription STT, Video jobs, Gallery
│   ├── jobs/                    # Background job queue & status viewer
│   └── settings/                # Theme, auto-save toggle, delete all app data
├── domain/                      # Pure Kotlin (ZERO Android framework imports)
│   ├── model/                   # Profile, AiModel, ModelGroup, ModelStatus, Chat, Message, Job, MediaItem
│   ├── adapter/                 # ModelCatalog, ChatAdapter, ImageAdapter, VideoAdapter, SpeechAdapter, TranscriptionAdapter
│   ├── repository/              # ProfileRepository, ModelRepository, ChatRepository, JobRepository, MediaRepository, SettingsRepository
│   ├── classifier/              # ModelClassifier + editable name-rule table (unit-tested)
│   └── usecase/                 # DetectFormatUseCase, NormalizeUrlUseCase, ConnectProfileUseCase, SwitchModelInChatUseCase, etc.
└── data/                        # Android & network implementations
    ├── security/                # Android Keystore AES-GCM key encryption (excluded from backups)
    ├── network/                 # OkHttp client (strict host-scoped auth interceptor, redirect guard, SSE reader)
    ├── adapter/
    │   ├── openai/              # OpenAI-compatible adapters (Catalog, Chat, Image, Speech, Transcription)
    │   ├── gemini/              # Gemini adapters (Catalog, Chat, multimodal hooks verified per phase)
    │   └── anthropic/           # Anthropic adapters (Catalog, Chat; non-text marked unsupported)
    ├── db/                      # Room 3 database, DAOs, entities, explicit Migration objects
    ├── prefs/                   # DataStore Preferences for non-secret settings
    ├── storage/                 # App-private cache + MediaStore exporter (Pictures/Movies/Music/Orbis)
    └── work/                    # HiltWorker classes for polling long-running jobs & immediate media download
```

---

## 3. Data Model (Room 3 + DataStore)

- **`profiles` table:** `id`, `name`, `baseUrl`, `detectedFormat`, `encryptedKeyRef`, `createdAt`, `lastConnectedAt`, `balanceStatus` (text or `NOT_EXPOSED`).
- **`models` table:** `id`, `profileId` (FK), `displayName`, `capabilitiesJson` (multi-capability set), `groupOverride` (nullable), `isFavourite`, `isHidden`, `status` (`UNTESTED`, `WORKING`, `FAILED`), `lastUsedAt`, `inputTokenLimit`, `outputTokenLimit`.
- **`chats` table:** `id`, `title`, `isPinned`, `activeModelId`, `activeProfileId`, `systemPrompt`, `temperature`, `maxTokens`, `createdAt`, `updatedAt`.
- **`messages` table:** `id`, `chatId` (FK), `role`, `modelUsed`, `text`, `attachmentsJson`, `state` (`SENDING`, `STREAMING`, `DONE`, `STOPPED`, `ERROR`), `errorJson`, `createdAt`.
- **`jobs` table:** `id`, `providerJobId`, `profileId`, `type`, `modelId`, `prompt`, `status`, `errorMessage`, `resultMediaId`, `createdAt`, `updatedAt`.
- **`media` table:** `id`, `chatId` (nullable), `messageId` (nullable), `type` (`IMAGE`, `VIDEO`, `AUDIO`), `localUri`, `mediaStoreUri` (nullable), `mimeType`, `prompt`, `modelId`, `createdAt`.
- **Migrations:** Export Room schemas (`room.schemaLocation`) and write explicit `Migration` tests so updates never wipe user history.
- **Backup exclusion:** Configure `android:fullBackupContent` and `android:dataExtractionRules` to exclude Keystore-encrypted API key files and preferences.

---

## 4. Security, Privacy & Error Taxonomy

- **API Key Safety:** Encrypted via Android Keystore (`AES/GCM/NoPadding`). Never logged, never committed, redacted from all expandable technical error details.
- **Host-Scoped Auth Interceptor:** Compares request `host` strictly against the profile's normalized Base URL `host`. Automatically drops `Authorization` / `x-goog-api-key` / `x-api-key` on redirects to other hosts or external media downloads.
- **Minimal Permissions:** `INTERNET`, `RECORD_AUDIO` (requested only when tapping mic to record), `POST_NOTIFICATIONS` (Android 13+, requested only when starting the first background job), `WRITE_EXTERNAL_STORAGE` (`maxSdkVersion="28"` only for MediaStore compatibility on Android 8–9).
- **Zero telemetry:** No analytics, crash trackers, or ads.
- **Delete All Data:** Single Settings action wiping Room DB, DataStore, Keystore keys, and app-private media cache (downloaded MediaStore files remain on device).
- **Structured Error Model:** Short plain message + suggested fix + expandable redacted technical detail covering: invalid URL, no internet, `401` wrong key, `403` no access, `404` wrong endpoint/model, `429`/quota exhausted, `5xx` server errors, timeouts, unexpected response schema, interrupted streams, and full storage. Always preserves the user's prompt.

---

## 5. Phased Build & Verification Roadmap

Each phase must **compile, pass tests + Android Lint, and produce an installable APK** via GitHub Actions before the next begins:

1. **Phase 1 — Foundation, CI & Design Shell**
   - Gradle project with version catalog, Hilt, Navigation 3, Compose Material 3 theme (light/dark/system + optional dynamic color), edge-to-edge layout, side drawer shell, top bar, home screen with greeting & suggestion chips, floating input bar.
   - GitHub Actions workflow (`.github/workflows/android-ci.yml`): runs unit tests, Lint, builds signed APK (signing keystore stored only in GitHub Secrets), increments `versionCode` per build, uploads APK artifact.
   - Phone-friendly `README.md` with step-by-step instructions to download and install the APK from GitHub Actions.
   - *Done when:* APK installs and opens cleanly.

2. **Phase 2 — Connection Profiles, Encrypted Key & Model Catalog**
   - Setup screen (multiple profiles, masked key with show/paste, HTTPS enforcement, URL normalization, format auto-detection: OpenAI → Gemini → Anthropic, manual format override).
   - Fetch + paginate models, cache in Room, pull-to-refresh, manual model ID entry, balance/quota display (`"Not exposed by this provider"` when unavailable).
   - Model classification (manual override → API capability → editable rule file → Other), long-press menu (group, favourite, hide), searchable bottom sheet with Favourites, Recent & group tabs, manual Test action with cost warning.
   - Unit + MockWebServer tests for URL handling, auto-detection, pagination, and classification.
   - *Done when:* Models load, group, and search smoothly.

3. **Phase 3 — Text Chat with Streaming & History**
   - Streaming replies via OkHttp SSE (OpenAI, Gemini, Anthropic adapters), stop, regenerate, edit & resend, copy, share, Markdown + code blocks with copy button, system prompt, temperature, max length, supported image/file attachments.
   - In-chat model switching preserving history (drops unsupported content with clear notice).
   - Side drawer chat history (search, rename, pin, delete).
   - Unit + MockWebServer streaming tests + UI tests for setup, model selection, and sending a message.

4. **Phase 4 — Image Generation, Gallery & MediaStore Downloads**
   - Image prompt, reference image (where supported), size/aspect ratio, count, full-screen zoom viewer, save & share.
   - Gallery screen with multi-select batch download, MediaStore export (`Pictures/Orbis`), progress, Open button, error retry, optional Save automatically toggle (off by default).

5. **Phase 5 — Speech (TTS) & Transcription (STT)**
   - Speech: text input, voice/speed/format controls (only where supported), Media3 play/pause/seek, save to `Music/Orbis`, share.
   - Transcription: record (`RECORD_AUDIO` on demand) or upload audio, edit/copy transcript, or insert directly into a chat.
   - Verify exact Gemini TTS/STT REST schemas before enabling Gemini audio adapters.

6. **Phase 6 — Video Generation & Background Jobs**
   - Submit job → save provider `jobId` immediately to Room → WorkManager exponential backoff polling across process death & reboot → notify on success/failure (`POST_NOTIFICATIONS` on demand) → immediate local download before link expiry.
   - Never auto-resubmit failed/ambiguous submissions (prevent double charges).
   - Media3 playback, save to `Movies/Orbis`, share.
   - Enabled only for formats with a verified API-key-compatible video REST contract.

7. **Phase 7 — Hardening, Accessibility, Performance & Final Report**
   - Complete error-state sweep, screen reader labels, 48 dp touch targets, scalable text, rotation/process-death/offline resilience checks.
   - Final status matrix marking every feature as **Working**, **Untested with a real key**, or **Unsupported by the provider**.

---

## Approval Request

Please review `docs/API_NOTES.md` and `docs/PLAN.md` and confirm:
1. Are you happy with the app name **Orbis** (or would you like a different name)?
2. Should we keep `POST /v1/chat/completions` as the primary OpenAI-compatible chat endpoint and `generateContent` / `streamGenerateContent` as the primary Gemini endpoints (since they are universally compatible across gateways and API-key setups)?
3. Once approved, would you like to connect/provide a GitHub repository, or should I scaffold Phase 1 directly in this workspace?
