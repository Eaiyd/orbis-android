package app.orbis.domain.adapter

import app.orbis.domain.model.*
import kotlinx.coroutines.flow.Flow

interface ModelCatalog {
    suspend fun listModels(baseUrl: String, apiKey: String, profileId: String): Result<List<AiModel>>
    suspend fun fetchBalance(baseUrl: String, apiKey: String): String = "Not exposed by this provider"
}

interface ChatAdapter {
    fun streamChat(baseUrl: String, apiKey: String, request: ChatRequest): Flow<StreamEvent>
}

interface ImageAdapter {
    suspend fun generateImages(baseUrl: String, apiKey: String, request: ImageRequest): Result<List<ByteArray>>
}

interface SpeechAdapter {
    suspend fun synthesize(baseUrl: String, apiKey: String, request: SpeechRequest): Result<Pair<ByteArray, String>>
}

interface TranscriptionAdapter {
    suspend fun transcribe(baseUrl: String, apiKey: String, request: TranscriptionRequest): Result<String>
}

interface VideoAdapter {
    val isSupported: Boolean
    val unsupportedReason: String?
    suspend fun submitJob(baseUrl: String, apiKey: String, request: VideoRequest): Result<String>
    suspend fun pollJob(baseUrl: String, apiKey: String, providerJobId: String): Result<Pair<JobStatus, String?>>
}
