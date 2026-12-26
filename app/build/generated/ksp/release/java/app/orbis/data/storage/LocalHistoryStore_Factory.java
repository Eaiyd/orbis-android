package app.orbis.data.storage;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class LocalHistoryStore_Factory implements Factory<LocalHistoryStore> {
  private final Provider<Context> contextProvider;

  private LocalHistoryStore_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public LocalHistoryStore get() {
    return newInstance(contextProvider.get());
  }

  public static LocalHistoryStore_Factory create(Provider<Context> contextProvider) {
    return new LocalHistoryStore_Factory(contextProvider);
  }

  public static LocalHistoryStore newInstance(Context context) {
    return new LocalHistoryStore(context);
  }
}
