package app.orbis.data.update;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import kotlinx.serialization.json.Json;
import okhttp3.OkHttpClient;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class UpdateChecker_Factory implements Factory<UpdateChecker> {
  private final Provider<Context> contextProvider;

  private final Provider<OkHttpClient> clientProvider;

  private final Provider<Json> jsonProvider;

  private UpdateChecker_Factory(Provider<Context> contextProvider,
      Provider<OkHttpClient> clientProvider, Provider<Json> jsonProvider) {
    this.contextProvider = contextProvider;
    this.clientProvider = clientProvider;
    this.jsonProvider = jsonProvider;
  }

  @Override
  public UpdateChecker get() {
    return newInstance(contextProvider.get(), clientProvider.get(), jsonProvider.get());
  }

  public static UpdateChecker_Factory create(Provider<Context> contextProvider,
      Provider<OkHttpClient> clientProvider, Provider<Json> jsonProvider) {
    return new UpdateChecker_Factory(contextProvider, clientProvider, jsonProvider);
  }

  public static UpdateChecker newInstance(Context context, OkHttpClient client, Json json) {
    return new UpdateChecker(context, client, json);
  }
}
