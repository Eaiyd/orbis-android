package app.orbis.di;

import app.orbis.data.adapter.anthropic.AnthropicCatalogAdapter;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlinx.serialization.json.Json;
import okhttp3.OkHttpClient;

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
public final class AppModule_ProvideAnthropicCatalogFactory implements Factory<AnthropicCatalogAdapter> {
  private final Provider<OkHttpClient> cProvider;

  private final Provider<Json> jProvider;

  private AppModule_ProvideAnthropicCatalogFactory(Provider<OkHttpClient> cProvider,
      Provider<Json> jProvider) {
    this.cProvider = cProvider;
    this.jProvider = jProvider;
  }

  @Override
  public AnthropicCatalogAdapter get() {
    return provideAnthropicCatalog(cProvider.get(), jProvider.get());
  }

  public static AppModule_ProvideAnthropicCatalogFactory create(Provider<OkHttpClient> cProvider,
      Provider<Json> jProvider) {
    return new AppModule_ProvideAnthropicCatalogFactory(cProvider, jProvider);
  }

  public static AnthropicCatalogAdapter provideAnthropicCatalog(OkHttpClient c, Json j) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideAnthropicCatalog(c, j));
  }
}
