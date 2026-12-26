package app.orbis.di;

import app.orbis.data.adapter.gemini.GeminiChatAdapter;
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
public final class AppModule_ProvideGeminiChatFactory implements Factory<GeminiChatAdapter> {
  private final Provider<OkHttpClient> cProvider;

  private final Provider<Json> jProvider;

  private AppModule_ProvideGeminiChatFactory(Provider<OkHttpClient> cProvider,
      Provider<Json> jProvider) {
    this.cProvider = cProvider;
    this.jProvider = jProvider;
  }

  @Override
  public GeminiChatAdapter get() {
    return provideGeminiChat(cProvider.get(), jProvider.get());
  }

  public static AppModule_ProvideGeminiChatFactory create(Provider<OkHttpClient> cProvider,
      Provider<Json> jProvider) {
    return new AppModule_ProvideGeminiChatFactory(cProvider, jProvider);
  }

  public static GeminiChatAdapter provideGeminiChat(OkHttpClient c, Json j) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideGeminiChat(c, j));
  }
}
