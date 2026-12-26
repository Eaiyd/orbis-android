# API Notes — Multi-Model AI Android App (Orbis)

**Prepared:** 26 December 2026  
**Scope:** Verified REST endpoints, authentication headers, request/response schemas, pagination, streaming, limits, and explicitly unsupported/disabled features for the three adapter families required by the specification:
1. **OpenAI-compatible format**
2. **Google Gemini format**
3. **Anthropic format**

> **Strict Grounding Rule:** Every endpoint and parameter below comes from official documentation or retrieved API references verified on 26 December 2026. Features not covered by a format's documented API are explicitly marked **Disabled / Unsupported** rather than guessed.

---

## 0. Base URL Normalization & Auto-Detection Rules

- **HTTPS only:** Reject `http://`, missing schemes, or malformed URLs before sending any request.
- **Path normalization:** Trim trailing slashes and strip an optional trailing `/v1` or `/v1beta` only when constructing versioned paths, ensuring path segments are never duplicated (e.g., never `/v1/v1/models`).
- **Auto-detection order (per pasted Base URL + API key):**
  1. **OpenAI-compatible** (`GET {base}/v1/models` with `Authorization: Bearer <key>`)
  2. **Google Gemini** (`GET {base}/v1beta/models` — trying `Authorization: Bearer <key>` first per the app's default-to-Bearer rule, then `x-goog-api-key: <key>` as documented by Google AI Studio)
  3. **Anthropic** (`GET {base}/v1/models` with `Authorization: Bearer <key>` and `anthropic-version: 2026-10-21`)
- **Persistence:** Store the detected format ID (`OPENAI_COMPAT`, `GEMINI`, `ANTHROPIC`) on the connection profile so auto-detection is not repeated.
- **Credential scoping:** Attach the API key **only** to requests matching the profile's Base URL host. Strip auth headers on cross-host redirects and media downloads.

---

## 1. OpenAI-Compatible Format

Primary references:
- [OpenAI API Reference Overview](https://developers.openai.com/api/reference/overview/)
- [Chat Completions Overview](https://developers.openai.com/api/reference/chat-completions/overview/)
- [OpenAI All Models](https://developers.openai.com/api/docs/models/all)
- [OpenAI File Transcription](https://developers.openai.com/api/docs/guides/speech-to-text) & [Create Transcription Reference](https://developers.openai.com/api/reference/resources/audio/subresources/transcriptions/methods/create/)
- [OpenAI Audio & Voice Guide](https://developers.openai.com/api/docs/guides/audio)
- [OpenRouter API Reference](https://openrouter.ai/docs/api_reference/overview) (example OpenAI-compatible gateway)

### 1.1 Authentication
- `Authorization: Bearer <API_KEY>`
- `Content-Type: application/json` (or `multipart/form-data` for audio transcription uploads)

### 1.2 Model Catalog (`ModelCatalog`)
- **Endpoint:** `GET /v1/models`
- **Pagination:** Standard OpenAI returns a single response without cursor pagination (`data` array). Each item includes `id`, `created`, and `owned_by`. OpenAI-compatible gateways such as [OpenRouter](https://openrouter.ai/docs/api_reference/overview) may accept optional query parameters (e.g., `?output_modalities=all`); adapter should support generic single-page responses cleanly and expose manual model ID entry as a fallback.

### 1.3 Text Chat (`ChatAdapter`)
- **Endpoint:** `POST /v1/chat/completions`
- **Note:** OpenAI marks the newer [Responses API](https://developers.openai.com/api/reference/chat-completions/overview/) as recommended for new OpenAI-only projects, while `POST /v1/chat/completions` remains the universal cross-provider OpenAI-compatible format used by DeepSeek, OpenRouter, Together AI, local gateways, etc.
- **Request fields:** `model` (required), `messages` (array of `{role, content}` — `system`, `user`, `assistant`; `content` can be string or multimodal array where supported), `stream` (boolean), `temperature`, `max_tokens` (optional).
- **Streaming:** Server-Sent Events (`text/event-stream`) when `stream: true`. Ignore SSE comment lines (`:` prefix) as noted by compatible gateways like OpenRouter.

### 1.4 Image Generation (`ImageAdapter`)
- **Endpoint:** `POST /v1/images/generations`
- **Request fields:** `model` (required), `prompt` (required), optional fields supported by compatible servers (`size`, `n`, `response_format`).
- **Editing / Variations (conditional):** Reference lists `Create image` / `Edit an Image` / `Create image variation` under Platform APIs; multipart image editing varies widely across third-party OpenAI-compatible providers and will be gated behind verified adapter/model capability flags.

### 1.5 Speech / TTS (`SpeechAdapter`)
- **Endpoint:** `POST /v1/audio/speech`
- **Request fields:** `model` (required), `input` (text), `voice` (string), `response_format` (string, optional), `speed` (number, optional).
- **Response:** Raw audio byte stream saved locally to app storage before playback / MediaStore export.

### 1.6 Transcription / STT (`TranscriptionAdapter`)
- **Endpoint:** `POST /v1/audio/transcriptions` (`multipart/form-data`)
- **Verified parameters from [OpenAI Create Transcription Reference](https://developers.openai.com/api/reference/resources/audio/subresources/transcriptions/methods/create/):**
  - `file` (required): extension-bearing audio file in `flac`, `mp3`, `mp4`, `mpeg`, `mpga`, `m4a`, `ogg`, `wav`, or `webm`.
  - `model` (required)
  - `language` (ISO-639-1 single hint; **do not** send together with `languages`) or `languages` (array of ISO-639-1 codes, supported by `gpt-transcribe`)
  - `prompt` (optional; unsupported on `gpt-4o-transcribe-diarize`)
  - `stream` (optional boolean, default `false`; ignored on `whisper-1`)
  - `temperature` (optional number `0`–`1`, default `0`)
  - `keywords` (optional array of strings, supported by `gpt-transcribe`)
  - `include` (optional, e.g., logprobs when `response_format=json`; not supported with diarization)

### 1.7 Video Generation (`VideoAdapter`) & Balance/Quota
- **Video Generation:** **Disabled by default for generic OpenAI-compatible endpoints.** No unified `/v1/videos` endpoint appeared in the verified OpenAI API Overview list; do not invent one. Providers that document a specific video REST contract can be added later as a dedicated adapter.
- **Remaining balance / credit / token quota:** **Not exposed by a standard OpenAI-compatible endpoint.** Show `"Not exposed by this provider"` unless a specific provider adapter documents an official balance endpoint (e.g., proprietary gateway endpoints like `GET /v1/account/balance` are *not* universal and will not be probed blindly on arbitrary hosts).

---

## 2. Google Gemini Format

Primary references:
- [Gemini API Reference — Google AI Studio](https://aistudio.google.com/api-reference)
- [All REST Methods — Gemini API](https://aistudio.google.com/api-reference/all-methods)
- [Generating Content — Gemini API](https://ai.google.dev/api/generate-content)
- [Gemini Models](https://aistudio.google.com/docs/models)
- [Vertex/Enterprise Agent Platform `predict` & `predictLongRunning`](https://docs.cloud.google.com/gemini-enterprise-agent-platform/reference/rest/v1beta1/projects.locations.endpoints/predictLongRunning)

### 2.1 Base URL & Authentication
- Default official base URL: `https://generativelanguage.googleapis.com`
- Versions: `v1` (default in latest SDKs) and `v1beta` (required for newer features such as Live API and speech generation).
- Header: `x-goog-api-key: <API_KEY>` (auto-detection also tries `Authorization: Bearer <key>` first per Section 0, then `x-goog-api-key`).
- Content type: `application/json`

### 2.2 Model Catalog (`ModelCatalog`)
- **List endpoint:** `GET /v1beta/models`
  - **Pagination:** `pageSize` (default `50`, max `1000`); pass `nextPageToken` from the response back as `pageToken` to fetch subsequent pages.
  - **Fields:** `name` (prefixed with `models/`, which the adapter strips to match generation paths), `displayName`, `inputTokenLimit`, `outputTokenLimit`, `supportedGenerationMethods`.
- **Detail endpoint:** `GET /v1beta/models/{model}`

### 2.3 Text Chat (`ChatAdapter`)
- **Unary endpoint:** `POST /v1beta/models/{model}:generateContent`
- **Streaming endpoint:** `POST /v1beta/models/{model}:streamGenerateContent`
- **Note:** Google AI Studio also lists `POST /v1beta/interactions` as a newer unified endpoint; the adapter will use the widely supported `generateContent` / `streamGenerateContent` endpoints first because they are documented directly on both `ai.google.dev/api` and `aistudio.google.com/api-reference`.
- **Finish reasons to handle gracefully:** `STOP`, `MAX_TOKENS`, `SAFETY`, `RECITATION`, `LANGUAGE`, `BLOCKLIST`, `PROHIBITED_CONTENT`, `SPII`, `IMAGE_SAFETY`, `IMAGE_PROHIBITED_CONTENT`, `NO_IMAGE`, `MALFORMED_RESPONSE`, `CONTINUATION`, `PUP_LIMITED_DISABLED`, `OTHER`.
- **Token counting (optional helper):** `POST /v1beta/models/{model}:countTokens`

### 2.4 Image, Speech, Transcription, Video & Balance
- **Image Generation:** Documented Gemini models include native image generation models (e.g., Nano Banana family) via `generateContent` / `predict`. **Note:** `imagen-4.0-generate` is marked shut down in the December 2026 [Gemini Models page](https://aistudio.google.com/docs/models). Adapter will only enable image controls for models that advertise image generation capability or are explicitly grouped as Image.
- **Speech (TTS) & Voices:** `v1beta` exposes Gemini TTS models (e.g., `gemini-3.8-flash-tts`, `gemini-3.8-flash-lite-tts`) and Voices API (`POST /v1beta/voices`, `GET /v1beta/voices`). Exact binary TTS output format/mime handling will be verified against the TTS guide before Phase 5 implementation.
- **Transcription (STT):** Dedicated `gemini-transcribe-1` model exists; audio understanding is also supported via `generateContent` multimodal inputs. Exact standalone STT REST schema will be verified before Phase 5 implementation.
- **Video Generation (`predictLongRunning`):** The retrieved `predictLongRunning` documentation covers `projects/{project}/locations/{location}/publishers/google/models/{model}:predictLongRunning` (Google Cloud / IAM OAuth auth), not a simple API-key-only REST schema on `generativelanguage.googleapis.com`. **Action:** Keep Google Cloud IAM `predictLongRunning` disabled until a verified `generativelanguage.googleapis.com` API-key contract is confirmed, and never fabricate parameters.
- **Remaining balance / credit / token quota:** **Not exposed by the Gemini API.** Show `"Not exposed by this provider"`.
- **Live two-way voice (WebSocket `BidiGenerateContent` / `gemini-live-1`):** Explicitly out of scope for v1.

---

## 3. Anthropic Format

Primary references:
- [Claude Platform API Overview](https://platform.claude.com/docs/en/api/overview)
- [Create a Message — Claude API Reference](https://platform.claude.com/docs/en/api/messages/create)

### 3.1 Base URL & Authentication
- Default official base URL: `https://api.anthropic.com`
- Required headers:
  - `Authorization: Bearer <token>` (preferred) **or** `x-api-key: <API_KEY>` (legacy fallback for Developer API keys)
  - `anthropic-version: 2026-10-21` (required)
  - `content-type: application/json` (required)
  - `anthropic-workspace-id: <wrkspc_id>` (optional; required only if the key is scoped to the organization and needs workspace selection)
- Useful response headers for technical error details: `request-id`, `anthropic-organization-id`, `anthropic-workspace-id`.

### 3.2 Request Size Limits
- First-party Claude API: **128 MB** for Messages & Token Counting (`413 request_too_large` if exceeded).
- Partner platforms differ (Bedrock: 20 MB; Google-managed: 30 MB; Foundry / Anthropic-managed GCP / Claude Platform on AWS: 32 MB).

### 3.3 Model Catalog (`ModelCatalog`)
- **Endpoint:** `GET /v1/models`
- **Pagination:** Uses `after_id` and `before_id` query parameters (NOT `page`). Responses return `data`, `has_more`, `first_id`, and `last_id`.

### 3.4 Text Chat (`ChatAdapter`)
- **Endpoint:** `POST /v1/messages`
- **Request fields (verified from [Create a Message](https://platform.claude.com/docs/en/api/messages/create)):**
  - `model` (required)
  - `max_tokens` (required; integer `>= 0`; max varies by model)
  - `messages` (required; alternating `user` / `assistant` turns, up to `100,000` messages; `content` is either a string or an array of content blocks such as `{"type": "text", "text": "..."}` or image blocks)
  - `system` (optional; top-level string or array of text blocks — do not put `system` inside `messages` for strict Anthropic compatibility)
  - `stream` (optional boolean; returns SSE `text/event-stream`)
  - `stop_sequences` (optional array of strings)
  - `output_config` (optional `effort`: `low`/`medium`/`high`/`xhigh`/`max`, or JSON schema format)
  - `metadata.user_id` (optional opaque ID; no PII)
  - **Note on `temperature`:** Some newer Claude models/gateways deprecate sampling parameters (`temperature`, `top_p`, `top_k`); expose `temperature` only when enabled/supported and surface 400 errors clearly without silent retries.
  - **Note on assistant prefill:** Ending `messages` with a partial `assistant` turn returns HTTP 400 on models that do not support prefill.
- **Response `stop_reason`:** Includes `"end_turn"`, `"stop_sequence"`, etc.
- **Token counting (optional helper):** `POST /v1/messages/count_tokens`

### 3.5 Image, Video, Speech, Transcription & Balance
- **Image Generation:** **Disabled / Unsupported** — not provided by the Claude Messages API.
- **Video Generation:** **Disabled / Unsupported** — not provided by the Claude Messages API.
- **Speech (TTS):** **Disabled / Unsupported** — not provided by the Claude Messages API.
- **Transcription (STT):** **Disabled / Unsupported** — not provided by the Claude Messages API.
- **Remaining balance / credit / token quota:** **Not exposed on the standard developer key inference API** (Admin API Usage/Spend Limits require Admin keys). Show `"Not exposed by this provider"`.
