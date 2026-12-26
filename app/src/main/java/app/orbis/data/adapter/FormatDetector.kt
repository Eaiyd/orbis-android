package app.orbis.data.adapter

import app.orbis.data.adapter.anthropic.AnthropicCatalogAdapter
import app.orbis.data.adapter.gemini.GeminiCatalogAdapter
import app.orbis.data.adapter.openai.OpenAiCatalogAdapter
import app.orbis.domain.model.AiModel
import app.orbis.domain.model.ApiFormat
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FormatDetector @Inject constructor(
    private val openAiCatalog: OpenAiCatalogAdapter,
    private val geminiCatalog: GeminiCatalogAdapter,
    private val anthropicCatalog: AnthropicCatalogAdapter,
) {
    /** Auto-detects OpenAI-compatible -> Google Gemini -> Anthropic until one succeeds. */
    suspend fun detectAndFetch(
        baseUrl: String,
        apiKey: String,
        profileId: String,
        forcedFormat: ApiFormat? = null,
    ): Result<Pair<ApiFormat, List<AiModel>>> {
        val candidates = if (forcedFormat != null) {
            listOf(forcedFormat)
        } else {
            listOf(ApiFormat.OPENAI_COMPAT, ApiFormat.GEMINI, ApiFormat.ANTHROPIC)
        }
        val errors = mutableListOf<String>()
        for (format in candidates) {
            val catalog = when (format) {
                ApiFormat.OPENAI_COMPAT -> openAiCatalog
                ApiFormat.GEMINI -> geminiCatalog
                ApiFormat.ANTHROPIC -> anthropicCatalog
            }
            val result = catalog.listModels(baseUrl, apiKey, profileId)
            if (result.isSuccess) {
                return Result.success(format to result.getOrThrow())
            } else {
                errors.add("${format.displayName}: ${result.exceptionOrNull()?.message}")
            }
        }
        return Result.failure(
            IllegalStateException("Could not detect API format.\n" + errors.joinToString("\n"))
        )
    }
}
