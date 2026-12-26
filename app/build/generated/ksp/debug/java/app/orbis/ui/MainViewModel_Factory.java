package app.orbis.ui;

import app.orbis.data.adapter.FormatDetector;
import app.orbis.data.adapter.anthropic.AnthropicChatAdapter;
import app.orbis.data.adapter.gemini.GeminiChatAdapter;
import app.orbis.data.adapter.openai.OpenAiChatAdapter;
import app.orbis.data.adapter.openai.OpenAiImageAdapter;
import app.orbis.data.adapter.openai.OpenAiSpeechAdapter;
import app.orbis.data.prefs.SettingsStore;
import app.orbis.data.security.ApiKeyCrypto;
import app.orbis.data.storage.LocalHistoryStore;
import app.orbis.data.storage.MediaStoreExporter;
import app.orbis.data.update.UpdateChecker;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class MainViewModel_Factory implements Factory<MainViewModel> {
  private final Provider<ApiKeyCrypto> keyCryptoProvider;

  private final Provider<FormatDetector> formatDetectorProvider;

  private final Provider<OpenAiChatAdapter> openAiChatProvider;

  private final Provider<GeminiChatAdapter> geminiChatProvider;

  private final Provider<AnthropicChatAdapter> anthropicChatProvider;

  private final Provider<OpenAiImageAdapter> openAiImageProvider;

  private final Provider<OpenAiSpeechAdapter> openAiSpeechProvider;

  private final Provider<SettingsStore> settingsStoreProvider;

  private final Provider<LocalHistoryStore> historyStoreProvider;

  private final Provider<UpdateChecker> updateCheckerProvider;

  private final Provider<MediaStoreExporter> mediaExporterProvider;

  private MainViewModel_Factory(Provider<ApiKeyCrypto> keyCryptoProvider,
      Provider<FormatDetector> formatDetectorProvider,
      Provider<OpenAiChatAdapter> openAiChatProvider,
      Provider<GeminiChatAdapter> geminiChatProvider,
      Provider<AnthropicChatAdapter> anthropicChatProvider,
      Provider<OpenAiImageAdapter> openAiImageProvider,
      Provider<OpenAiSpeechAdapter> openAiSpeechProvider,
      Provider<SettingsStore> settingsStoreProvider,
      Provider<LocalHistoryStore> historyStoreProvider,
      Provider<UpdateChecker> updateCheckerProvider,
      Provider<MediaStoreExporter> mediaExporterProvider) {
    this.keyCryptoProvider = keyCryptoProvider;
    this.formatDetectorProvider = formatDetectorProvider;
    this.openAiChatProvider = openAiChatProvider;
    this.geminiChatProvider = geminiChatProvider;
    this.anthropicChatProvider = anthropicChatProvider;
    this.openAiImageProvider = openAiImageProvider;
    this.openAiSpeechProvider = openAiSpeechProvider;
    this.settingsStoreProvider = settingsStoreProvider;
    this.historyStoreProvider = historyStoreProvider;
    this.updateCheckerProvider = updateCheckerProvider;
    this.mediaExporterProvider = mediaExporterProvider;
  }

  @Override
  public MainViewModel get() {
    return newInstance(keyCryptoProvider.get(), formatDetectorProvider.get(), openAiChatProvider.get(), geminiChatProvider.get(), anthropicChatProvider.get(), openAiImageProvider.get(), openAiSpeechProvider.get(), settingsStoreProvider.get(), historyStoreProvider.get(), updateCheckerProvider.get(), mediaExporterProvider.get());
  }

  public static MainViewModel_Factory create(Provider<ApiKeyCrypto> keyCryptoProvider,
      Provider<FormatDetector> formatDetectorProvider,
      Provider<OpenAiChatAdapter> openAiChatProvider,
      Provider<GeminiChatAdapter> geminiChatProvider,
      Provider<AnthropicChatAdapter> anthropicChatProvider,
      Provider<OpenAiImageAdapter> openAiImageProvider,
      Provider<OpenAiSpeechAdapter> openAiSpeechProvider,
      Provider<SettingsStore> settingsStoreProvider,
      Provider<LocalHistoryStore> historyStoreProvider,
      Provider<UpdateChecker> updateCheckerProvider,
      Provider<MediaStoreExporter> mediaExporterProvider) {
    return new MainViewModel_Factory(keyCryptoProvider, formatDetectorProvider, openAiChatProvider, geminiChatProvider, anthropicChatProvider, openAiImageProvider, openAiSpeechProvider, settingsStoreProvider, historyStoreProvider, updateCheckerProvider, mediaExporterProvider);
  }

  public static MainViewModel newInstance(ApiKeyCrypto keyCrypto, FormatDetector formatDetector,
      OpenAiChatAdapter openAiChat, GeminiChatAdapter geminiChat,
      AnthropicChatAdapter anthropicChat, OpenAiImageAdapter openAiImage,
      OpenAiSpeechAdapter openAiSpeech, SettingsStore settingsStore, LocalHistoryStore historyStore,
      UpdateChecker updateChecker, MediaStoreExporter mediaExporter) {
    return new MainViewModel(keyCrypto, formatDetector, openAiChat, geminiChat, anthropicChat, openAiImage, openAiSpeech, settingsStore, historyStore, updateChecker, mediaExporter);
  }
}
