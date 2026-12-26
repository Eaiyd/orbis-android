package app.orbis.di

import app.orbis.data.adapter.anthropic.AnthropicCatalogAdapter
import app.orbis.data.adapter.anthropic.AnthropicChatAdapter
import app.orbis.data.adapter.gemini.GeminiCatalogAdapter
import app.orbis.data.adapter.gemini.GeminiChatAdapter
import app.orbis.data.adapter.openai.*
import app.orbis.data.network.HttpClients
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = false
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = HttpClients.create()

    @Provides @Singleton fun provideOpenAiCatalog(c: OkHttpClient, j: Json) = OpenAiCatalogAdapter(c, j)
    @Provides @Singleton fun provideOpenAiChat(c: OkHttpClient, j: Json) = OpenAiChatAdapter(c, j)
    @Provides @Singleton fun provideOpenAiImage(c: OkHttpClient, j: Json) = OpenAiImageAdapter(c, j)
    @Provides @Singleton fun provideOpenAiSpeech(c: OkHttpClient) = OpenAiSpeechAdapter(c)
    @Provides @Singleton fun provideOpenAiTranscription(c: OkHttpClient, j: Json) = OpenAiTranscriptionAdapter(c, j)

    @Provides @Singleton fun provideGeminiCatalog(c: OkHttpClient, j: Json) = GeminiCatalogAdapter(c, j)
    @Provides @Singleton fun provideGeminiChat(c: OkHttpClient, j: Json) = GeminiChatAdapter(c, j)

    @Provides @Singleton fun provideAnthropicCatalog(c: OkHttpClient, j: Json) = AnthropicCatalogAdapter(c, j)
    @Provides @Singleton fun provideAnthropicChat(c: OkHttpClient, j: Json) = AnthropicChatAdapter(c, j)
}
