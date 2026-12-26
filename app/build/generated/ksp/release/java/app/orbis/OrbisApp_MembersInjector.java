package app.orbis;

import androidx.hilt.work.HiltWorkerFactory;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class OrbisApp_MembersInjector implements MembersInjector<OrbisApp> {
  private final Provider<HiltWorkerFactory> workerFactoryProvider;

  private OrbisApp_MembersInjector(Provider<HiltWorkerFactory> workerFactoryProvider) {
    this.workerFactoryProvider = workerFactoryProvider;
  }

  @Override
  public void injectMembers(OrbisApp instance) {
    injectWorkerFactory(instance, workerFactoryProvider.get());
  }

  public static MembersInjector<OrbisApp> create(
      Provider<HiltWorkerFactory> workerFactoryProvider) {
    return new OrbisApp_MembersInjector(workerFactoryProvider);
  }

  @InjectedFieldSignature("app.orbis.OrbisApp.workerFactory")
  public static void injectWorkerFactory(OrbisApp instance, HiltWorkerFactory workerFactory) {
    instance.workerFactory = workerFactory;
  }
}
