package app.orbis.data.adapter.anthropic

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

private const val ANTHROPIC_VERSION = "2026-10-21"

class AnthropicCatalogAdapter(
    private val client: OkHttpClient,
    private val json: Json,
) : ModelCatalog {
    override suspend fun listModels(baseUrl: String, apiKey: String, profileId: String): Result<List<AiModel>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val results = mutableListOf<AiModel>()
                var afterId: String? = null
                var hasMore: Boolean
                do {
                    val base = UrlNormalizer.joinPath(baseUrl, "/v1/models")
                    val url = if (afterId != null) "$base?after_id=$afterId" else base
                    val req = Request.Builder()
                        .url(url)
                        .header("Authorization", "Bearer $apiKey")
                        .header("anthropic-version", ANTHROPIC_VERSION)
                        .get()
                        .build()
                    client.newCall(req).execute().use { res ->
                        val body = res.body.string()
                        if (!res.isSuccessful) error(ErrorMapper.fromHttp(res.code, body, apiKey).shortMessage)
                        val root = json.parseToJsonElement(body).jsonObject
                        val data = root["data"]?.jsonArray ?: JsonArray(emptyList())
                        data.forEach { el ->
                            val obj = el.jsonObject
                            val id = obj["id"]?.jsonPrimitive?.contentOrNull ?: return@forEach
                            val display = obj["display_name"]?.jsonPrimitive?.contentOrNull ?: id
                            val group = ModelClassifier.classify(id)
                            results.add(
                                AiModel(
                                    id = id,
                                    profileId = profileId,
                                    displayName = display,
                                    group = group,
                                    capabilities = ModelClassifier.inferCapabilities(id, group),
                                )
                            )
                        }
                        hasMore = root["has_more"]?.jsonPrimitive?.booleanOrNull ?: false
                        afterId = root["last_id"]?.jsonPrimitive?.contentOrNull
                    }
                } while (hasMore && !afterId.isNullOrBlank())
                results
            }
        }
}

class AnthropicChatAdapter(
    private val client: OkHttpClient,
    private val json: Json,
) : ChatAdapter {
    override fun streamChat(baseUrl: String, apiKey: String, request: ChatRequest): Flow<StreamEvent> = flow {
        try {
            val url = UrlNormalizer.joinPath(baseUrl, "/v1/messages")
            val payload = buildJsonObject {
                put("model", request.modelId)
                put("max_tokens", request.maxTokens ?: 1024)
                put("stream", true)
                if (request.systemPrompt.isNotBlank()) put("system", request.systemPrompt)
                putJsonArray("messages") {
                    request.messages
                        .filter { it.role != MessageRole.SYSTEM }
                        .forEach { msg ->
                            addJsonObject {
                                put("role", if (msg.role == MessageRole.ASSISTANT) "assistant" else "user")
                                put("content", msg.text)
                            }
                        }
                }
            }.toString()
            val req = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer $apiKey")
                .header("anthropic-version", ANTHROPIC_VERSION)
                .header("content-type", "application/json")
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
                        val type = obj["type"]?.jsonPrimitive?.contentOrNull
                        if (type == "content_block_delta") {
                            val text = obj["delta"]?.jsonObject?.get("text")?.jsonPrimitive?.contentOrNull
                            if (!text.isNullOrEmpty()) {
                                kotlinx.coroutines.runBlocking { emit(StreamEvent.Delta(text)) }
                            }
                        } else if (type == "message_delta") {
                            finishReason = obj["delta"]?.jsonObject?.get("stop_reason")?.jsonPrimitive?.contentOrNull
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
