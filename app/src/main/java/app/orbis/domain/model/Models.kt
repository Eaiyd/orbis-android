package app.orbis.domain.model

enum class ApiFormat(val displayName: String) {
    OPENAI_COMPAT("OpenAI-compatible"),
    GEMINI("Google Gemini"),
    ANTHROPIC("Anthropic"),
}

enum class ModelGroup(val label: String) {
    TEXT("Text"),
    IMAGE("Image"),
    VIDEO("Video"),
    SPEECH("Speech"),
    TRANSCRIPTION("Transcription"),
    OTHER("Other"),
}

enum class ModelCapability {
    TEXT_INPUT,
    TEXT_OUTPUT,
    IMAGE_INPUT,
    IMAGE_OUTPUT,
    VIDEO_OUTPUT,
    AUDIO_INPUT,
    AUDIO_OUTPUT,
    FILE_INPUT,
    STREAMING,
}

enum class ModelStatus {
    UNTESTED,
    WORKING,
    FAILED,
}

enum class MessageRole { SYSTEM, USER, ASSISTANT }

enum class MessageState { SENDING, STREAMING, DONE, STOPPED, ERROR }

enum class JobStatus { QUEUED, RUNNING, SUCCEEDED, FAILED, AMBIGUOUS }

enum class MediaType { IMAGE, VIDEO, AUDIO }

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Profile(
    val id: String,
    val name: String,
    val baseUrl: String,
    val detectedFormat: ApiFormat,
    val encryptedKeyRef: String,
    val balanceText: String = "Not exposed by this provider",
    val createdAt: Long,
    val lastConnectedAt: Long? = null,
)

data class AiModel(
    val id: String,
    val profileId: String,
    val displayName: String,
    val group: ModelGroup,
    val capabilities: Set<ModelCapability>,
    val groupOverride: ModelGroup? = null,
    val isFavourite: Boolean = false,
    val isHidden: Boolean = false,
    val status: ModelStatus = ModelStatus.UNTESTED,
    val lastUsedAt: Long? = null,
    val inputTokenLimit: Int? = null,
    val outputTokenLimit: Int? = null,
) {
    val effectiveGroup: ModelGroup get() = groupOverride ?: group
}

data class Attachment(
    val uri: String,
    val mimeType: String,
    val displayName: String,
    val type: MediaType,
)

data class Chat(
    val id: String,
    val title: String,
    val isPinned: Boolean = false,
    val activeProfileId: String? = null,
    val activeModelId: String? = null,
    val systemPrompt: String = "",
    val temperature: Float? = null,
    val maxTokens: Int? = null,
    val createdAt: Long,
    val updatedAt: Long,
)

data class ChatMessage(
    val id: String,
    val chatId: String,
    val role: MessageRole,
    val modelUsed: String? = null,
    val text: String,
    val attachments: List<Attachment> = emptyList(),
    val state: MessageState = MessageState.DONE,
    val error: AppError? = null,
    val createdAt: Long,
)

data class GenerationJob(
    val id: String,
    val providerJobId: String,
    val profileId: String,
    val type: MediaType,
    val modelId: String,
    val prompt: String,
    val status: JobStatus,
    val errorMessage: String? = null,
    val resultMediaId: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
)

data class MediaItem(
    val id: String,
    val chatId: String? = null,
    val messageId: String? = null,
    val type: MediaType,
    val localUri: String,
    val mediaStoreUri: String? = null,
    val mimeType: String,
    val prompt: String,
    val modelId: String,
    val createdAt: Long,
)

data class AppError(
    val shortMessage: String,
    val suggestedFix: String,
    val technicalDetail: String,
)

sealed interface StreamEvent {
    data class Delta(val text: String) : StreamEvent
    data class Completed(val finishReason: String? = null) : StreamEvent
    data class Failed(val error: AppError) : StreamEvent
}

data class ChatRequest(
    val modelId: String,
    val messages: List<ChatMessage>,
    val systemPrompt: String = "",
    val temperature: Float? = null,
    val maxTokens: Int? = null,
    val stream: Boolean = true,
)

data class ImageRequest(
    val modelId: String,
    val prompt: String,
    val size: String? = null,
    val count: Int = 1,
)

data class SpeechRequest(
    val modelId: String,
    val text: String,
    val voice: String? = null,
    val speed: Float? = null,
    val responseFormat: String? = null,
)

data class TranscriptionRequest(
    val modelId: String,
    val audioBytes: ByteArray,
    val fileName: String,
    val mimeType: String,
    val language: String? = null,
)

data class VideoRequest(
    val modelId: String,
    val prompt: String,
    val durationSeconds: Int? = null,
    val aspectRatio: String? = null,
    val resolution: String? = null,
)
