package app.orbis.data.adapter;

import app.orbis.data.adapter.anthropic.AnthropicCatalogAdapter;
import app.orbis.data.adapter.gemini.GeminiCatalogAdapter;
import app.orbis.data.adapter.openai.OpenAiCatalogAdapter;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class FormatDetector_Factory implements Factory<FormatDetector> {
  private final Provider<OpenAiCatalogAdapter> openAiCatalogProvider;

  private final Provider<GeminiCatalogAdapter> geminiCatalogProvider;

  private final Provider<AnthropicCatalogAdapter> anthropicCatalogProvider;

  private FormatDetector_Factory(Provider<OpenAiCatalogAdapter> openAiCatalogProvider,
      Provider<GeminiCatalogAdapter> geminiCatalogProvider,
      Provider<AnthropicCatalogAdapter> anthropicCatalogProvider) {
    this.openAiCatalogProvider = openAiCatalogProvider;
    this.geminiCatalogProvider = geminiCatalogProvider;
    this.anthropicCatalogProvider = anthropicCatalogProvider;
  }

  @Override
  public FormatDetector get() {
    return newInstance(openAiCatalogProvider.get(), geminiCatalogProvider.get(), anthropicCatalogProvider.get());
  }

  public static FormatDetector_Factory create(Provider<OpenAiCatalogAdapter> openAiCatalogProvider,
      Provider<GeminiCatalogAdapter> geminiCatalogProvider,
      Provider<AnthropicCatalogAdapter> anthropicCatalogProvider) {
    return new FormatDetector_Factory(openAiCatalogProvider, geminiCatalogProvider, anthropicCatalogProvider);
  }

  public static FormatDetector newInstance(OpenAiCatalogAdapter openAiCatalog,
      GeminiCatalogAdapter geminiCatalog, AnthropicCatalogAdapter anthropicCatalog) {
    return new FormatDetector(openAiCatalog, geminiCatalog, anthropicCatalog);
  }
}
