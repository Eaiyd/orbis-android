package app.orbis.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.orbis.BuildConfig
import app.orbis.data.adapter.FormatDetector
import app.orbis.data.adapter.anthropic.AnthropicChatAdapter
import app.orbis.data.adapter.gemini.GeminiChatAdapter
import app.orbis.data.adapter.openai.OpenAiChatAdapter
import app.orbis.data.adapter.openai.OpenAiImageAdapter
import app.orbis.data.adapter.openai.OpenAiSpeechAdapter
import app.orbis.data.prefs.SettingsStore
import app.orbis.data.security.ApiKeyCrypto
import app.orbis.data.storage.LocalHistoryStore
import app.orbis.data.storage.MediaStoreExporter
import app.orbis.data.update.UpdateChecker
import app.orbis.data.update.UpdateInfo
import app.orbis.domain.classifier.ModelClassifier
import app.orbis.domain.model.*
import app.orbis.domain.util.UrlNormalizer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

enum class AppScreen { HOME, SETUP, GALLERY, JOBS, SETTINGS }

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val autoSaveMedia: Boolean = false,
    val profiles: List<Profile> = emptyList(),
    val activeProfile: Profile? = null,
    val models: List<AiModel> = emptyList(),
    val activeModel: AiModel? = null,
    val chats: List<Chat> = emptyList(),
    val activeChatId: String? = null,
    val allMessages: List<ChatMessage> = emptyList(),
    val mediaItems: List<MediaItem> = emptyList(),
    val jobs: List<GenerationJob> = emptyList(),
    val promptText: String = "",
    val systemPrompt: String = "",
    val temperature: Float = 0.7f,
    val maxTokens: Int = 2048,
    val isGenerating: Boolean = false,
    val isConnecting: Boolean = false,
    val isCheckingUpdate: Boolean = false,
    val isDownloadingUpdate: Boolean = false,
    val updateProgress: Float = 0f,
    val availableUpdate: UpdateInfo? = null,
    val statusBanner: String? = null,
    val lastError: AppError? = null,
    val modelSearchQuery: String = "",
    val chatSearchQuery: String = "",
    val showModelSheet: Boolean = false,
) {
    val messages: List<ChatMessage>
        get() = activeChatId?.let { id -> allMessages.filter { it.chatId == id } } ?: emptyList()
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val keyCrypto: ApiKeyCrypto,
    private val formatDetector: FormatDetector,
    private val openAiChat: OpenAiChatAdapter,
    private val geminiChat: GeminiChatAdapter,
    private val anthropicChat: AnthropicChatAdapter,
    private val openAiImage: OpenAiImageAdapter,
    private val openAiSpeech: OpenAiSpeechAdapter,
    private val settingsStore: SettingsStore,
    private val historyStore: LocalHistoryStore,
    private val updateChecker: UpdateChecker,
    private val mediaExporter: MediaStoreExporter,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var activeGenerationJob: Job? = null

    init {
        viewModelScope.launch {
            val saved = historyStore.load()
            val profiles = saved.profiles.map {
                Profile(it.id, it.name, it.baseUrl, runCatching { ApiFormat.valueOf(it.detectedFormat) }.getOrDefault(ApiFormat.OPENAI_COMPAT), it.encryptedKeyRef, it.balanceText, it.createdAt, it.lastConnectedAt)
            }
            val models = saved.models.map {
                AiModel(
                    id = it.id,
                    profileId = it.profileId,
                    displayName = it.displayName,
                    group = runCatching { ModelGroup.valueOf(it.group) }.getOrDefault(ModelGroup.OTHER),
                    capabilities = it.capabilities.mapNotNull { c -> runCatching { ModelCapability.valueOf(c) }.getOrNull() }.toSet(),
                    groupOverride = it.groupOverride?.let { g -> runCatching { ModelGroup.valueOf(g) }.getOrNull() },
                    isFavourite = it.isFavourite,
                    isHidden = it.isHidden,
                    status = runCatching { ModelStatus.valueOf(it.status) }.getOrDefault(ModelStatus.UNTESTED),
                    lastUsedAt = it.lastUsedAt,
                    inputTokenLimit = it.inputTokenLimit,
                    outputTokenLimit = it.outputTokenLimit,
                )
            }
            val chats = saved.chats.map {
                Chat(it.id, it.title, it.isPinned, it.activeProfileId, it.activeModelId, it.systemPrompt, it.temperature, it.maxTokens, it.createdAt, it.updatedAt)
            }
            val messages = saved.messages.map {
                val err = if (it.errorShort != null) AppError(it.errorShort, it.errorFix ?: "", it.errorDetail ?: "") else null
                ChatMessage(
                    id = it.id,
                    chatId = it.chatId,
                    role = runCatching { MessageRole.valueOf(it.role) }.getOrDefault(MessageRole.USER),
                    modelUsed = it.modelUsed,
                    text = it.text,
                    state = runCatching { MessageState.valueOf(it.state) }.getOrDefault(MessageState.DONE),
                    error = err,
                    createdAt = it.createdAt,
                )
            }
            val media = saved.mediaItems.map {
                MediaItem(it.id, null, null, runCatching { MediaType.valueOf(it.type) }.getOrDefault(MediaType.IMAGE), it.localUri, it.mediaStoreUri, it.mimeType, it.prompt, it.modelId, it.createdAt)
            }
            val activeProfile = profiles.firstOrNull { it.id == saved.activeProfileId } ?: profiles.firstOrNull()
            val activeModel = models.firstOrNull { it.id == saved.activeModelId }
                ?: models.firstOrNull { it.effectiveGroup == ModelGroup.TEXT }
                ?: models.firstOrNull()
            _uiState.update {
                it.copy(
                    profiles = profiles,
                    activeProfile = activeProfile,
                    models = models,
                    activeModel = activeModel,
                    chats = chats,
                    activeChatId = saved.activeChatId ?: chats.firstOrNull()?.id,
                    allMessages = messages,
                    mediaItems = media,
                )
            }
        }
        viewModelScope.launch { settingsStore.themeMode.collect { mode -> _uiState.update { it.copy(themeMode = mode) } } }
        viewModelScope.launch { settingsStore.dynamicColor.collect { enabled -> _uiState.update { it.copy(dynamicColor = enabled) } } }
        viewModelScope.launch { settingsStore.autoSaveMedia.collect { enabled -> _uiState.update { it.copy(autoSaveMedia = enabled) } } }
        checkForUpdates(silent = true)
    }

    private fun persist() {
        val s = _uiState.value
        val snapshot = historyStore.toSaved(
            activeProfileId = s.activeProfile?.id,
            activeModelId = s.activeModel?.id,
            activeChatId = s.activeChatId,
            profiles = s.profiles,
            models = s.models,
            chats = s.chats,
            messages = s.allMessages,
            mediaItems = s.mediaItems,
        )
        viewModelScope.launch { historyStore.save(snapshot) }
    }

    fun navigate(screen: AppScreen) = _uiState.update { it.copy(currentScreen = screen) }
    fun setPrompt(text: String) = _uiState.update { it.copy(promptText = text) }
    fun setModelSheetVisible(visible: Boolean) = _uiState.update { it.copy(showModelSheet = visible) }
    fun setModelSearchQuery(q: String) = _uiState.update { it.copy(modelSearchQuery = q) }
    fun setChatSearchQuery(q: String) = _uiState.update { it.copy(chatSearchQuery = q) }
    fun dismissError() = _uiState.update { it.copy(lastError = null) }
    fun dismissBanner() = _uiState.update { it.copy(statusBanner = null) }
    fun dismissUpdateBanner() = _uiState.update { it.copy(availableUpdate = null) }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsStore.setThemeMode(mode) }
    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch { settingsStore.setDynamicColor(enabled) }
    fun setAutoSaveMedia(enabled: Boolean) = viewModelScope.launch { settingsStore.setAutoSaveMedia(enabled) }

    fun checkForUpdates(silent: Boolean = false) {
        if (!silent) _uiState.update { it.copy(isCheckingUpdate = true) }
        viewModelScope.launch {
            updateChecker.checkForUpdate(BuildConfig.VERSION_CODE).onSuccess { info ->
                _uiState.update {
                    it.copy(
                        isCheckingUpdate = false,
                        availableUpdate = info,
                        statusBanner = if (!silent && info == null) "You are on the latest version (${BuildConfig.VERSION_NAME})." else it.statusBanner,
                    )
                }
            }.onFailure { err ->
                if (!silent) {
                    _uiState.update {
                        it.copy(isCheckingUpdate = false, lastError = AppError("Could not check for updates.", "Check your internet connection.", err.message ?: ""))
                    }
                }
            }
        }
    }

    fun connectProfile(name: String, rawUrl: String, apiKey: String, forcedFormat: ApiFormat? = null) {
        val norm = UrlNormalizer.normalize(rawUrl)
        if (norm is UrlNormalizer.Result.Invalid) {
            _uiState.update { it.copy(lastError = AppError(norm.reason, "Use a valid HTTPS URL.", rawUrl)) }
            return
        }
        val valid = norm as UrlNormalizer.Result.Valid
        if (apiKey.isBlank()) {
            _uiState.update { it.copy(lastError = AppError("API key is required.", "Paste your provider API key.", "")) }
            return
        }
        val profileId = UUID.randomUUID().toString()
        _uiState.update { it.copy(isConnecting = true, lastError = null, statusBanner = null) }
        viewModelScope.launch {
            formatDetector.detectAndFetch(valid.baseUrl, apiKey.trim(), profileId, forcedFormat)
                .onSuccess { (format, models) ->
                    val keyRef = "key_$profileId"
                    keyCrypto.storeKey(keyRef, apiKey.trim())
                    val profile = Profile(profileId, name.ifBlank { valid.host }, valid.baseUrl, format, keyRef, createdAt = System.currentTimeMillis(), lastConnectedAt = System.currentTimeMillis())
                    settingsStore.setActiveProfileId(profileId)
                    _uiState.update { s ->
                        val defaultModel = models.firstOrNull { it.effectiveGroup == ModelGroup.TEXT } ?: models.firstOrNull()
                        s.copy(
                            isConnecting = false,
                            profiles = s.profiles + profile,
                            activeProfile = profile,
                            models = models + s.models.filterNot { m -> m.profileId == profileId },
                            activeModel = defaultModel,
                            statusBanner = "Connected & saved (${format.displayName}): ${models.size} models.",
                            currentScreen = AppScreen.HOME,
                        )
                    }
                    persist()
                }.onFailure { err ->
                    _uiState.update {
                        it.copy(isConnecting = false, lastError = AppError("Could not connect to provider.", "Check the Base URL, API key, or choose the API format manually.", err.message ?: ""))
                    }
                }
        }
    }

    fun addManualModel(modelId: String, group: ModelGroup = ModelGroup.TEXT) {
        val profile = _uiState.value.activeProfile ?: return
        val id = modelId.trim()
        if (id.isEmpty()) return
        val model = AiModel(id, profile.id, id, ModelClassifier.classify(id, manualOverride = group), ModelClassifier.inferCapabilities(id, group), groupOverride = group)
        _uiState.update { it.copy(models = listOf(model) + it.models.filterNot { m -> m.id == id }, activeModel = model, statusBanner = "Added & saved model $id") }
        persist()
    }

    fun selectModel(model: AiModel) {
        _uiState.update {
            it.copy(
                activeModel = model,
                showModelSheet = false,
                statusBanner = if (it.messages.isNotEmpty() && it.activeModel?.id != model.id) "Switched to ${model.displayName}. History preserved." else null,
            )
        }
        persist()
    }

    fun toggleFavourite(modelId: String) {
        _uiState.update { s -> s.copy(models = s.models.map { if (it.id == modelId) it.copy(isFavourite = !it.isFavourite) else it }) }
        persist()
    }

    fun newChat() {
        val chat = Chat(UUID.randomUUID().toString(), "New Chat", false, _uiState.value.activeProfile?.id, _uiState.value.activeModel?.id, createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis())
        _uiState.update { it.copy(chats = listOf(chat) + it.chats, activeChatId = chat.id, currentScreen = AppScreen.HOME) }
        persist()
    }

    fun openChat(chatId: String) {
        _uiState.update { it.copy(activeChatId = chatId, currentScreen = AppScreen.HOME) }
        persist()
    }

    fun togglePinChat(chatId: String) {
        _uiState.update { s -> s.copy(chats = s.chats.map { if (it.id == chatId) it.copy(isPinned = !it.isPinned) else it }.sortedByDescending { it.isPinned }) }
        persist()
    }

    fun deleteChat(chatId: String) {
        _uiState.update { s ->
            val remaining = s.chats.filterNot { it.id == chatId }
            s.copy(
                chats = remaining,
                allMessages = s.allMessages.filterNot { it.chatId == chatId },
                activeChatId = if (s.activeChatId == chatId) remaining.firstOrNull()?.id else s.activeChatId,
            )
        }
        persist()
    }

    fun sendPrompt() {
        val state = _uiState.value
        val prompt = state.promptText.trim()
        if (prompt.isEmpty() || state.isGenerating) return
        val profile = state.activeProfile
        val model = state.activeModel
        if (profile == null || model == null) {
            _uiState.update { it.copy(currentScreen = AppScreen.SETUP, statusBanner = "Connect a provider and API key first.") }
            return
        }
        val apiKey = keyCrypto.readKey(profile.encryptedKeyRef)
        if (apiKey.isNullOrBlank()) {
            _uiState.update { it.copy(lastError = AppError("API key missing.", "Reconnect your profile in Setup.", "")) }
            return
        }
        when (model.effectiveGroup) {
            ModelGroup.TEXT -> sendTextMessage(profile, model, apiKey, prompt)
            ModelGroup.IMAGE -> generateImage(profile, model, apiKey, prompt)
            ModelGroup.SPEECH -> generateSpeech(profile, model, apiKey, prompt)
            ModelGroup.VIDEO -> _uiState.update { it.copy(lastError = AppError("Video generation is not enabled for this format.", "No universal API-key video endpoint is documented.", "Adapter marked unsupported.")) }
            ModelGroup.TRANSCRIPTION -> _uiState.update { it.copy(statusBanner = "Use the microphone button for audio transcription.") }
            ModelGroup.OTHER -> sendTextMessage(profile, model, apiKey, prompt)
        }
    }

    private fun sendTextMessage(profile: Profile, model: AiModel, apiKey: String, prompt: String) {
        val existingChatId = _uiState.value.activeChatId
        val chatId = existingChatId ?: UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val updatedChats = if (existingChatId == null || _uiState.value.chats.none { it.id == chatId }) {
            listOf(Chat(chatId, prompt.take(40), false, profile.id, model.id, createdAt = now, updatedAt = now)) + _uiState.value.chats
        } else {
            _uiState.value.chats.map { c ->
                if (c.id == chatId) c.copy(title = if (c.title == "New Chat") prompt.take(40) else c.title, activeModelId = model.id, updatedAt = now) else c
            }
        }
        val userMsg = ChatMessage(UUID.randomUUID().toString(), chatId, MessageRole.USER, model.id, prompt, createdAt = now)
        val assistantId = UUID.randomUUID().toString()
        val assistantMsg = ChatMessage(assistantId, chatId, MessageRole.ASSISTANT, model.id, "", state = MessageState.STREAMING, createdAt = now + 1)
        val chatHistory = _uiState.value.allMessages.filter { it.chatId == chatId } + userMsg

        _uiState.update {
            it.copy(chats = updatedChats, activeChatId = chatId, promptText = "", allMessages = it.allMessages + userMsg + assistantMsg, isGenerating = true, lastError = null)
        }
        persist()

        val chatAdapter = when (profile.detectedFormat) {
            ApiFormat.OPENAI_COMPAT -> openAiChat
            ApiFormat.GEMINI -> geminiChat
            ApiFormat.ANTHROPIC -> anthropicChat
        }
        val request = ChatRequest(model.id, chatHistory, _uiState.value.systemPrompt, _uiState.value.temperature, _uiState.value.maxTokens, true)

        activeGenerationJob = viewModelScope.launch {
            chatAdapter.streamChat(profile.baseUrl, apiKey, request).collect { event ->
                when (event) {
                    is StreamEvent.Delta -> _uiState.update { s ->
                        s.copy(allMessages = s.allMessages.map { m -> if (m.id == assistantId) m.copy(text = m.text + event.text) else m })
                    }
                    is StreamEvent.Completed -> {
                        _uiState.update { s ->
                            s.copy(
                                isGenerating = false,
                                allMessages = s.allMessages.map { m -> if (m.id == assistantId) m.copy(state = MessageState.DONE) else m },
                                models = s.models.map { if (it.id == model.id) it.copy(status = ModelStatus.WORKING, lastUsedAt = System.currentTimeMillis()) else it }
                            )
                        }
                        persist()
                    }
                    is StreamEvent.Failed -> {
                        _uiState.update { s ->
                            s.copy(
                                isGenerating = false,
                                promptText = if (s.promptText.isBlank()) prompt else s.promptText,
                                lastError = event.error,
                                allMessages = s.allMessages.map { m -> if (m.id == assistantId) m.copy(text = m.text.ifEmpty { event.error.shortMessage }, state = MessageState.ERROR, error = event.error) else m },
                                models = s.models.map { if (it.id == model.id) it.copy(status = ModelStatus.FAILED) else it }
                            )
                        }
                        persist()
                    }
                }
            }
        }
    }

    private fun generateImage(profile: Profile, model: AiModel, apiKey: String, prompt: String) {
        if (profile.detectedFormat != ApiFormat.OPENAI_COMPAT) {
            _uiState.update { it.copy(lastError = AppError("Image generation not enabled for ${profile.detectedFormat.displayName}.", "Switch to an OpenAI-compatible image model.", "")) }
            return
        }
        _uiState.update { it.copy(isGenerating = true, lastError = null) }
        viewModelScope.launch {
            openAiImage.generateImages(profile.baseUrl, apiKey, ImageRequest(model.id, prompt)).onSuccess { list ->
                val newMedia = list.map { bytes ->
                    val file = mediaExporter.savePrivateFile(bytes, "png")
                    if (_uiState.value.autoSaveMedia) mediaExporter.saveToGallery(bytes, MediaType.IMAGE, "image/png", "png")
                    MediaItem(UUID.randomUUID().toString(), null, null, MediaType.IMAGE, file.toURI().toString(), null, "image/png", prompt, model.id, System.currentTimeMillis())
                }
                _uiState.update { it.copy(isGenerating = false, promptText = "", mediaItems = newMedia + it.mediaItems, statusBanner = "Generated ${newMedia.size} image(s). View in Gallery.") }
                persist()
            }.onFailure { err ->
                _uiState.update { it.copy(isGenerating = false, lastError = AppError("Image generation failed.", "Your prompt was kept.", err.message ?: "")) }
            }
        }
    }

    private fun generateSpeech(profile: Profile, model: AiModel, apiKey: String, prompt: String) {
        if (profile.detectedFormat != ApiFormat.OPENAI_COMPAT) {
            _uiState.update { it.copy(lastError = AppError("Speech TTS not enabled for ${profile.detectedFormat.displayName}.", "Switch to an OpenAI-compatible TTS model.", "")) }
            return
        }
        _uiState.update { it.copy(isGenerating = true, lastError = null) }
        viewModelScope.launch {
            openAiSpeech.synthesize(profile.baseUrl, apiKey, SpeechRequest(model.id, prompt, voice = "alloy")).onSuccess { (bytes, mime) ->
                val file = mediaExporter.savePrivateFile(bytes, "mp3")
                if (_uiState.value.autoSaveMedia) mediaExporter.saveToGallery(bytes, MediaType.AUDIO, mime, "mp3")
                val item = MediaItem(UUID.randomUUID().toString(), null, null, MediaType.AUDIO, file.toURI().toString(), null, mime, prompt, model.id, System.currentTimeMillis())
                _uiState.update { it.copy(isGenerating = false, promptText = "", mediaItems = listOf(item) + it.mediaItems, statusBanner = "Audio generated. View in Gallery.") }
                persist()
            }.onFailure { err ->
                _uiState.update { it.copy(isGenerating = false, lastError = AppError("Speech generation failed.", "Your text was kept.", err.message ?: "")) }
            }
        }
    }

    fun stopGeneration() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        _uiState.update { s ->
            s.copy(isGenerating = false, allMessages = s.allMessages.map { m -> if (m.state == MessageState.STREAMING) m.copy(state = MessageState.STOPPED) else m })
        }
        persist()
    }

    fun downloadAndInstallUpdate() {
        val upd = _uiState.value.availableUpdate ?: return
        if (_uiState.value.isDownloadingUpdate) return
        _uiState.update { it.copy(isDownloadingUpdate = true, updateProgress = 0f, lastError = null) }
        viewModelScope.launch {
            updateChecker.downloadApk(upd.downloadUrl) { progress ->
                _uiState.update { it.copy(updateProgress = progress) }
            }.onSuccess { file ->
                _uiState.update { it.copy(isDownloadingUpdate = false, updateProgress = 1f, statusBanner = "Update downloaded. Launching installer...") }
                updateChecker.launchInstaller(file).onFailure { err ->
                    _uiState.update { it.copy(lastError = AppError("Could not launch installer.", "Allow 'Install unknown apps' for Orbis when prompted.", err.message ?: "")) }
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isDownloadingUpdate = false, lastError = AppError("Update download failed.", "Check your connection and try again.", err.message ?: "")) }
            }
        }
    }

    fun clearCacheOnly() {
        updateChecker.clearUpdateCache()
        mediaExporter.clearPrivateCache()
        _uiState.update { it.copy(statusBanner = "Cache cleared. Your API key, models, and chat history are kept safe.") }
    }

    fun deleteAllData() {
        activeGenerationJob?.cancel()
        keyCrypto.clearAll()
        mediaExporter.clearPrivateCache()
        viewModelScope.launch {
            historyStore.clearAll()
            settingsStore.clearAll()
            _uiState.value = MainUiState(statusBanner = "All app data deleted. Downloaded MediaStore files remain on your phone.")
        }
    }
}
