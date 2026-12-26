package app.orbis.data.adapter.openai

import app.orbis.data.network.ErrorMapper
import app.orbis.data.network.SseParser
import app.orbis.domain.adapter.*
import app.orbis.domain.classifier.ModelClassifier
import app.orbis.domain.model.*
import app.orbis.domain.util.UrlNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.Base64

class OpenAiCatalogAdapter(
    private val client: OkHttpClient,
    private val json: Json,
) : ModelCatalog {
    override suspend fun listModels(baseUrl: String, apiKey: String, profileId: String): Result<List<AiModel>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = UrlNormalizer.joinPath(baseUrl, "/v1/models")
                val req = Request.Builder()
                    .url(url)
                    .header("Authorization", "Bearer $apiKey")
                    .get()
                    .build()
                client.newCall(req).execute().use { res ->
                    val body = res.body.string()
                    if (!res.isSuccessful) {
                        error(ErrorMapper.fromHttp(res.code, body, apiKey).shortMessage)
                    }
                    val root = json.parseToJsonElement(body).jsonObject
                    val data = root["data"]?.jsonArray ?: JsonArray(emptyList())
                    data.mapNotNull { el ->
                        val obj = el.jsonObject
                        val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return@mapNotNull null
                        val group = ModelClassifier.classify(id)
                        AiModel(
                            id = id,
                            profileId = profileId,
                            displayName = id,
                            group = group,
                            capabilities = ModelClassifier.inferCapabilities(id, group),
                        )
                    }
                }
            }
        }
}

class OpenAiChatAdapter(
    private val client: OkHttpClient,
    private val json: Json,
) : ChatAdapter {
    override fun streamChat(baseUrl: String, apiKey: String, request: ChatRequest): Flow<StreamEvent> = flow {
        try {
            val url = UrlNormalizer.joinPath(baseUrl, "/v1/chat/completions")
            val messagesJson = buildJsonArray {
                if (request.systemPrompt.isNotBlank()) {
                    addJsonObject {
                        put("role", "system")
                        put("content", request.systemPrompt)
                    }
                }
                request.messages.forEach { msg ->
                    addJsonObject {
                        put("role", when (msg.role) {
                            MessageRole.SYSTEM -> "system"
                            MessageRole.USER -> "user"
                            MessageRole.ASSISTANT -> "assistant"
                        })
                        put("content", msg.text)
                    }
                }
            }
            val payload = buildJsonObject {
                put("model", request.modelId)
                put("messages", messagesJson)
                put("stream", request.stream)
                request.temperature?.let { put("temperature", it) }
                request.maxTokens?.let { put("max_tokens", it) }
            }.toString()

            val httpReq = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer $apiKey")
                .header("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(httpReq).execute().use { res ->
                if (!res.isSuccessful) {
                    emit(StreamEvent.Failed(ErrorMapper.fromHttp(res.code, res.body.string(), apiKey)))
                    return@flow
                }
                val reader = res.body.charStream().buffered()
                var finishReason: String? = null
                SseParser.readEvents(reader) { data ->
                    if (data == "[DONE]") return@readEvents
                    runCatching {
                        val obj = json.parseToJsonElement(data).jsonObject
                        val choice = obj["choices"]?.jsonArray?.firstOrNull()?.jsonObject
                        choice?.get("finish_reason")?.jsonPrimitive?.contentOrNull?.let { finishReason = it }
                        val delta = choice?.get("delta")?.jsonObject?.get("content")?.jsonPrimitive?.contentOrNull
                        if (!delta.isNullOrEmpty()) {
                            kotlinx.coroutines.runBlocking { emit(StreamEvent.Delta(delta)) }
                        }
                    }
                }
                emit(StreamEvent.Completed(finishReason))
            }
        } catch (e: Throwable) {
            emit(StreamEvent.Failed(ErrorMapper.fromException(e, apiKey)))
        }
    }.flowOn(Dispatchers.IO)
}

class OpenAiImageAdapter(
    private val client: OkHttpClient,
    private val json: Json,
) : ImageAdapter {
    override suspend fun generateImages(baseUrl: String, apiKey: String, request: ImageRequest): Result<List<ByteArray>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = UrlNormalizer.joinPath(baseUrl, "/v1/images/generations")
                val payload = buildJsonObject {
                    put("model", request.modelId)
                    put("prompt", request.prompt)
                    put("n", request.count)
                    request.size?.let { put("size", it) }
                    put("response_format", "b64_json")
                }.toString()
                val req = Request.Builder()
                    .url(url)
                    .header("Authorization", "Bearer $apiKey")
                    .header("Content-Type", "application/json")
                    .post(payload.toRequestBody("application/json".toMediaType()))
                    .build()
                client.newCall(req).execute().use { res ->
                    val body = res.body.string()
                    if (!res.isSuccessful) error(ErrorMapper.fromHttp(res.code, body, apiKey).shortMessage)
                    val arr = json.parseToJsonElement(body).jsonObject["data"]?.jsonArray ?: JsonArray(emptyList())
                    arr.mapNotNull { item ->
                        val b64 = item.jsonObject["b64_json"]?.jsonPrimitive?.contentOrNull
                        b64?.let { Base64.getDecoder().decode(it) }
                    }
                }
            }
        }
}

class OpenAiSpeechAdapter(
    private val client: OkHttpClient,
) : SpeechAdapter {
    override suspend fun synthesize(baseUrl: String, apiKey: String, request: SpeechRequest): Result<Pair<ByteArray, String>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = UrlNormalizer.joinPath(baseUrl, "/v1/audio/speech")
                val payload = buildJsonObject {
                    put("model", request.modelId)
                    put("input", request.text)
                    request.voice?.let { put("voice", it) }
                    request.speed?.let { put("speed", it) }
                    request.responseFormat?.let { put("response_format", it) }
                }.toString()
                val req = Request.Builder()
                    .url(url)
                    .header("Authorization", "Bearer $apiKey")
                    .header("Content-Type", "application/json")
                    .post(payload.toRequestBody("application/json".toMediaType()))
                    .build()
                client.newCall(req).execute().use { res ->
                    if (!res.isSuccessful) error(ErrorMapper.fromHttp(res.code, res.body.string(), apiKey).shortMessage)
                    val mime = res.header("Content-Type") ?: "audio/mpeg"
                    res.body.bytes() to mime
                }
            }
        }
}

class OpenAiTranscriptionAdapter(
    private val client: OkHttpClient,
    private val json: Json,
) : TranscriptionAdapter {
    override suspend fun transcribe(baseUrl: String, apiKey: String, request: TranscriptionRequest): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val url = UrlNormalizer.joinPath(baseUrl, "/v1/audio/transcriptions")
                val body = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("model", request.modelId)
                    .addFormDataPart(
                        "file",
                        request.fileName,
                        request.audioBytes.toRequestBody(request.mimeType.toMediaType())
                    )
                    .apply { request.language?.let { addFormDataPart("language", it) } }
                    .build()
                val req = Request.Builder()
                    .url(url)
                    .header("Authorization", "Bearer $apiKey")
                    .post(body)
                    .build()
                client.newCall(req).execute().use { res ->
                    val text = res.body.string()
                    if (!res.isSuccessful) error(ErrorMapper.fromHttp(res.code, text, apiKey).shortMessage)
                    json.parseToJsonElement(text).jsonObject["text"]?.jsonPrimitive?.contentOrNull ?: text
                }
            }
        }
}

class UnsupportedVideoAdapter(
    override val unsupportedReason: String =
        "No universal video generation endpoint is defined in the verified OpenAI-compatible, Gemini API-key, or Anthropic API specs."
) : VideoAdapter {
    override val isSupported: Boolean = false
    override suspend fun submitJob(baseUrl: String, apiKey: String, request: VideoRequest): Result<String> =
        Result.failure(UnsupportedOperationException(unsupportedReason))
    override suspend fun pollJob(baseUrl: String, apiKey: String, providerJobId: String): Result<Pair<JobStatus, String?>> =
        Result.failure(UnsupportedOperationException(unsupportedReason))
}
