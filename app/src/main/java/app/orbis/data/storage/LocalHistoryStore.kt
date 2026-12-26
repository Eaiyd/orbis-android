package app.orbis.data.storage

import android.content.Context
import app.orbis.domain.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class SavedProfile(
    val id: String,
    val name: String,
    val baseUrl: String,
    val detectedFormat: String,
    val encryptedKeyRef: String,
    val balanceText: String = "Not exposed by this provider",
    val createdAt: Long,
    val lastConnectedAt: Long? = null,
)

@Serializable
data class SavedModel(
    val id: String,
    val profileId: String,
    val displayName: String,
    val group: String,
    val capabilities: List<String>,
    val groupOverride: String? = null,
    val isFavourite: Boolean = false,
    val isHidden: Boolean = false,
    val status: String = "UNTESTED",
    val lastUsedAt: Long? = null,
    val inputTokenLimit: Int? = null,
    val outputTokenLimit: Int? = null,
)

@Serializable
data class SavedChat(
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

@Serializable
data class SavedMessage(
    val id: String,
    val chatId: String,
    val role: String,
    val modelUsed: String? = null,
    val text: String,
    val state: String = "DONE",
    val errorShort: String? = null,
    val errorFix: String? = null,
    val errorDetail: String? = null,
    val createdAt: Long,
)

@Serializable
data class SavedMedia(
    val id: String,
    val type: String,
    val localUri: String,
    val mediaStoreUri: String? = null,
    val mimeType: String,
    val prompt: String,
    val modelId: String,
    val createdAt: Long,
)

@Serializable
data class SavedAppState(
    val activeProfileId: String? = null,
    val activeModelId: String? = null,
    val activeChatId: String? = null,
    val profiles: List<SavedProfile> = emptyList(),
    val models: List<SavedModel> = emptyList(),
    val chats: List<SavedChat> = emptyList(),
    val messages: List<SavedMessage> = emptyList(),
    val mediaItems: List<SavedMedia> = emptyList(),
)

@Singleton
class LocalHistoryStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }
    private val stateFile: File get() = File(context.filesDir, "orbis_history.json")
    private val tempFile: File get() = File(context.filesDir, "orbis_history.json.tmp")

    suspend fun load(): SavedAppState = withContext(Dispatchers.IO) {
        runCatching {
            if (!stateFile.exists()) return@runCatching SavedAppState()
            json.decodeFromString<SavedAppState>(stateFile.readText(Charsets.UTF_8))
        }.getOrDefault(SavedAppState())
    }

    suspend fun save(state: SavedAppState) = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = json.encodeToString(state)
            tempFile.writeText(encoded, Charsets.UTF_8)
            if (!tempFile.renameTo(stateFile)) {
                stateFile.writeText(encoded, Charsets.UTF_8)
                tempFile.delete()
            }
        }
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        stateFile.delete()
        tempFile.delete()
    }

    fun toSaved(
        activeProfileId: String?,
        activeModelId: String?,
        activeChatId: String?,
        profiles: List<Profile>,
        models: List<AiModel>,
        chats: List<Chat>,
        messages: List<ChatMessage>,
        mediaItems: List<MediaItem>,
    ): SavedAppState = SavedAppState(
        activeProfileId = activeProfileId,
        activeModelId = activeModelId,
        activeChatId = activeChatId,
        profiles = profiles.map {
            SavedProfile(it.id, it.name, it.baseUrl, it.detectedFormat.name, it.encryptedKeyRef, it.balanceText, it.createdAt, it.lastConnectedAt)
        },
        models = models.map {
            SavedModel(it.id, it.profileId, it.displayName, it.group.name, it.capabilities.map { c -> c.name }, it.groupOverride?.name, it.isFavourite, it.isHidden, it.status.name, it.lastUsedAt, it.inputTokenLimit, it.outputTokenLimit)
        },
        chats = chats.map {
            SavedChat(it.id, it.title, it.isPinned, it.activeProfileId, it.activeModelId, it.systemPrompt, it.temperature, it.maxTokens, it.createdAt, it.updatedAt)
        },
        messages = messages.map {
            SavedMessage(it.id, it.chatId, it.role.name, it.modelUsed, it.text, it.state.name, it.error?.shortMessage, it.error?.suggestedFix, it.error?.technicalDetail, it.createdAt)
        },
        mediaItems = mediaItems.map {
            SavedMedia(it.id, it.type.name, it.localUri, it.mediaStoreUri, it.mimeType, it.prompt, it.modelId, it.createdAt)
        },
    )
}
