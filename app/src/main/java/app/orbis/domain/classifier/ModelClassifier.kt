package app.orbis.domain.classifier

import app.orbis.domain.model.ModelCapability
import app.orbis.domain.model.ModelGroup

/**
 * Editable, single-source-of-truth classification rules.
 * Priority: manualOverride -> API capability metadata -> name rules -> OTHER.
 */
object ModelClassifier {

    private val speechRules = listOf("tts", "speech", "voice", "kokoro", "eleven")
    private val transcriptionRules = listOf("transcribe", "whisper", "stt", "asr")
    private val videoRules = listOf("veo", "sora", "video", "runway", "kling", "luma-ray")
    private val imageRules = listOf(
        "image", "imagen", "dall-e", "dalle", "flux", "sdxl", "stable-diffusion", "banana", "midjourney"
    )
    private val textRules = listOf(
        "gpt", "claude", "gemini", "deepseek", "llama", "qwen", "mistral", "gemma",
        "o1", "o3", "o4", "sonnet", "opus", "haiku", "fable", "command", "grok"
    )
    private val embeddingExclude = listOf("embed", "moderation", "rerank", "bge-")

    fun classify(
        modelId: String,
        manualOverride: ModelGroup? = null,
        apiCapabilities: Set<ModelCapability> = emptySet(),
    ): ModelGroup {
        if (manualOverride != null) return manualOverride

        if (apiCapabilities.isNotEmpty()) {
            return when {
                ModelCapability.VIDEO_OUTPUT in apiCapabilities -> ModelGroup.VIDEO
                ModelCapability.AUDIO_OUTPUT in apiCapabilities &&
                    ModelCapability.TEXT_OUTPUT !in apiCapabilities -> ModelGroup.SPEECH
                ModelCapability.AUDIO_INPUT in apiCapabilities &&
                    ModelCapability.TEXT_OUTPUT !in apiCapabilities -> ModelGroup.TRANSCRIPTION
                ModelCapability.IMAGE_OUTPUT in apiCapabilities -> ModelGroup.IMAGE
                ModelCapability.TEXT_OUTPUT in apiCapabilities -> ModelGroup.TEXT
                else -> classifyByName(modelId)
            }
        }
        return classifyByName(modelId)
    }

    fun classifyByName(modelId: String): ModelGroup {
        val id = modelId.lowercase()
        if (embeddingExclude.any { id.contains(it) }) return ModelGroup.OTHER
        if (transcriptionRules.any { id.contains(it) }) return ModelGroup.TRANSCRIPTION
        if (speechRules.any { id.contains(it) }) return ModelGroup.SPEECH
        if (videoRules.any { id.contains(it) }) return ModelGroup.VIDEO
        if (imageRules.any { id.contains(it) }) return ModelGroup.IMAGE
        if (textRules.any { id.contains(it) }) return ModelGroup.TEXT
        return ModelGroup.OTHER
    }

    fun inferCapabilities(modelId: String, group: ModelGroup): Set<ModelCapability> {
        val id = modelId.lowercase()
        val caps = mutableSetOf<ModelCapability>()
        when (group) {
            ModelGroup.TEXT -> {
                caps.add(ModelCapability.TEXT_INPUT)
                caps.add(ModelCapability.TEXT_OUTPUT)
                caps.add(ModelCapability.STREAMING)
                if (id.contains("gemini") || id.contains("claude") || id.contains("gpt-4") ||
                    id.contains("gpt-5") || id.contains("gpt-6") || id.contains("vision")
                ) {
                    caps.add(ModelCapability.IMAGE_INPUT)
                }
            }
            ModelGroup.IMAGE -> {
                caps.add(ModelCapability.TEXT_INPUT)
                caps.add(ModelCapability.IMAGE_OUTPUT)
            }
            ModelGroup.VIDEO -> {
                caps.add(ModelCapability.TEXT_INPUT)
                caps.add(ModelCapability.VIDEO_OUTPUT)
            }
            ModelGroup.SPEECH -> {
                caps.add(ModelCapability.TEXT_INPUT)
                caps.add(ModelCapability.AUDIO_OUTPUT)
            }
            ModelGroup.TRANSCRIPTION -> {
                caps.add(ModelCapability.AUDIO_INPUT)
                caps.add(ModelCapability.TEXT_OUTPUT)
            }
            ModelGroup.OTHER -> Unit
        }
        return caps
    }
}
