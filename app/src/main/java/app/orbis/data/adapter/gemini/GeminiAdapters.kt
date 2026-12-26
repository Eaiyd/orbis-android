package app.orbis.data.adapter.gemini

import app.orbis.data.network.ErrorMapper
import app.orbis.data.network.SseParser
import app.orbis.domain.adapter.ChatAdapter
import app.orbis.domain.adapter.ModelCatalog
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
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class GeminiCatalogAdapter(
    private val client: OkHttpClient,
    private val json: Json,
) : ModelCatalog {
    override suspend fun listModels(baseUrl: String, apiKey: String, profileId: String): Result<List<AiModel>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val results = mutableListOf<AiModel>()
                var pageToken: String? = null
                do {
                    val base = UrlNormalizer.joinPath(baseUrl, "/v1beta/models?pageSize=200")
                    val url = if (pageToken != null) "$base&pageToken=$pageToken" else base
                    val req = Request.Builder()
                        .url(url)
                        .header("x-goog-api-key", apiKey)
                        .get()
                        .build()
                    client.newCall(req).execute().use { res ->
                        val body = res.body.string()
                        if (!res.isSuccessful) error(ErrorMapper.fromHttp(res.code, body, apiKey).shortMessage)
                        val root = json.parseToJsonElement(body).jsonObject
                        val models = root["models"]?.jsonArray ?: JsonArray(emptyList())
                        models.forEach { el ->
                            val obj = el.jsonObject
                            val rawName = obj["name"]?.jsonPrimitive?.contentOrNull ?: return@forEach
                            val id = rawName.removePrefix("models/")
                            val display = obj["displayName"]?.jsonPrimitive?.contentOrNull ?: id
                            val group = ModelClassifier.classify(id)
                            results.add(
                                AiModel(
                                    id = id,
                                    profileId = profileId,
                                    displayName = display,
                                    group = group,
                                    capabilities = ModelClassifier.inferCapabilities(id, group),
                                    inputTokenLimit = obj["inputTokenLimit"]?.jsonPrimitive?.intOrNull,
                                    outputTokenLimit = obj["outputTokenLimit"]?.jsonPrimitive?.intOrNull,
                                )
                            )
                        }
                        pageToken = root["nextPageToken"]?.jsonPrimitive?.contentOrNull
                    }
                } while (!pageToken.isNullOrBlank())
                results
            }
        }
}

class GeminiChatAdapter(
    private val client: OkHttpClient,
    private val json: Json,
) : ChatAdapter {
    override fun streamChat(baseUrl: String, apiKey: String, request: ChatRequest): Flow<StreamEvent> = flow {
        try {
            val path = "/v1beta/models/${request.modelId}:streamGenerateContent?alt=sse"
            val url = UrlNormalizer.joinPath(baseUrl, path)
            val payload = buildJsonObject {
                if (request.systemPrompt.isNotBlank()) {
                    putJsonObject("systemInstruction") {
                        putJsonArray("parts") { addJsonObject { put("text", request.systemPrompt) } }
                    }
                }
                putJsonArray("contents") {
                    request.messages.forEach { msg ->
                        addJsonObject {
                            put("role", if (msg.role == MessageRole.ASSISTANT) "model" else "user")
                            putJsonArray("parts") { addJsonObject { put("text", msg.text) } }
                        }
                    }
                }
                putJsonObject("generationConfig") {
                    request.temperature?.let { put("temperature", it) }
                    request.maxTokens?.let { put("maxOutputTokens", it) }
                }
            }.toString()
            val req = Request.Builder()
                .url(url)
                .header("x-goog-api-key", apiKey)
                .header("Content-Type", "application/json")
                .post(payload.toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(req).execute().use { res ->
                if (!res.isSuccessful) {
                    emit(StreamEvent.Failed(ErrorMapper.fromHttp(res.code, res.body.string(), apiKey)))
                    return@flow
                }
                val reader = res.body.charStream().buffered()
                var finishReason: String? = null
                SseParser.readEvents(reader) { data ->
                    runCatching {
                        val obj = json.parseToJsonElement(data).jsonObject
                        val cand = obj["candidates"]?.jsonArray?.firstOrNull()?.jsonObject
                        cand?.get("finishReason")?.jsonPrimitive?.contentOrNull?.let { finishReason = it }
                        val parts = cand?.get("content")?.jsonObject?.get("parts")?.jsonArray
                        val text = parts?.mapNotNull { it.jsonObject["text"]?.jsonPrimitive?.contentOrNull }
                            ?.joinToString("") ?: ""
                        if (text.isNotEmpty()) {
                            kotlinx.coroutines.runBlocking { emit(StreamEvent.Delta(text)) }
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
