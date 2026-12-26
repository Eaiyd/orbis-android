package app.orbis.di;

import app.orbis.data.adapter.openai.OpenAiSpeechAdapter;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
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
public final class AppModule_ProvideOpenAiSpeechFactory implements Factory<OpenAiSpeechAdapter> {
  private final Provider<OkHttpClient> cProvider;

  private AppModule_ProvideOpenAiSpeechFactory(Provider<OkHttpClient> cProvider) {
    this.cProvider = cProvider;
  }

  @Override
  public OpenAiSpeechAdapter get() {
    return provideOpenAiSpeech(cProvider.get());
  }

  public static AppModule_ProvideOpenAiSpeechFactory create(Provider<OkHttpClient> cProvider) {
    return new AppModule_ProvideOpenAiSpeechFactory(cProvider);
  }

  public static OpenAiSpeechAdapter provideOpenAiSpeech(OkHttpClient c) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideOpenAiSpeech(c));
  }
}
