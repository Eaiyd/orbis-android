package app.orbis.di;

import app.orbis.data.adapter.openai.OpenAiTranscriptionAdapter;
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
public final class AppModule_ProvideOpenAiTranscriptionFactory implements Factory<OpenAiTranscriptionAdapter> {
  private final Provider<OkHttpClient> cProvider;

  private final Provider<Json> jProvider;

  private AppModule_ProvideOpenAiTranscriptionFactory(Provider<OkHttpClient> cProvider,
      Provider<Json> jProvider) {
    this.cProvider = cProvider;
    this.jProvider = jProvider;
  }

  @Override
  public OpenAiTranscriptionAdapter get() {
    return provideOpenAiTranscription(cProvider.get(), jProvider.get());
  }

  public static AppModule_ProvideOpenAiTranscriptionFactory create(Provider<OkHttpClient> cProvider,
      Provider<Json> jProvider) {
    return new AppModule_ProvideOpenAiTranscriptionFactory(cProvider, jProvider);
  }

  public static OpenAiTranscriptionAdapter provideOpenAiTranscription(OkHttpClient c, Json j) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideOpenAiTranscription(c, j));
  }
}
