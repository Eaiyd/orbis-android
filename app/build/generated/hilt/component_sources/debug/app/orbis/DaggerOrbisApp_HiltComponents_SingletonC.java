package app.orbis;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.hilt.work.HiltWorkerFactory;
import androidx.hilt.work.WorkerAssistedFactory;
import androidx.hilt.work.WorkerFactoryModule_ProvideFactoryFactory;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import androidx.work.ListenableWorker;
import app.orbis.data.adapter.FormatDetector;
import app.orbis.data.adapter.anthropic.AnthropicCatalogAdapter;
import app.orbis.data.adapter.anthropic.AnthropicChatAdapter;
import app.orbis.data.adapter.gemini.GeminiCatalogAdapter;
import app.orbis.data.adapter.gemini.GeminiChatAdapter;
import app.orbis.data.adapter.openai.OpenAiCatalogAdapter;
import app.orbis.data.adapter.openai.OpenAiChatAdapter;
import app.orbis.data.adapter.openai.OpenAiImageAdapter;
import app.orbis.data.adapter.openai.OpenAiSpeechAdapter;
import app.orbis.data.prefs.SettingsStore;
import app.orbis.data.security.ApiKeyCrypto;
import app.orbis.data.storage.LocalHistoryStore;
import app.orbis.data.storage.MediaStoreExporter;
import app.orbis.data.update.UpdateChecker;
import app.orbis.di.AppModule_ProvideAnthropicCatalogFactory;
import app.orbis.di.AppModule_ProvideAnthropicChatFactory;
import app.orbis.di.AppModule_ProvideGeminiCatalogFactory;
import app.orbis.di.AppModule_ProvideGeminiChatFactory;
import app.orbis.di.AppModule_ProvideJsonFactory;
import app.orbis.di.AppModule_ProvideOkHttpClientFactory;
import app.orbis.di.AppModule_ProvideOpenAiCatalogFactory;
import app.orbis.di.AppModule_ProvideOpenAiChatFactory;
import app.orbis.di.AppModule_ProvideOpenAiImageFactory;
import app.orbis.di.AppModule_ProvideOpenAiSpeechFactory;
import app.orbis.ui.MainViewModel;
import app.orbis.ui.MainViewModel_HiltModules;
import app.orbis.ui.MainViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import app.orbis.ui.MainViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import kotlinx.serialization.json.Json;
import okhttp3.OkHttpClient;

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
public final class DaggerOrbisApp_HiltComponents_SingletonC {
  private DaggerOrbisApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public OrbisApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new ComponentImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements OrbisApp_HiltComponents.ActivityRetainedC.Builder {
    private final ComponentImpl componentImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(ComponentImpl componentImpl) {
      this.componentImpl = componentImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public OrbisApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(componentImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements OrbisApp_HiltComponents.ActivityC.Builder {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(ComponentImpl componentImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public OrbisApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(componentImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements OrbisApp_HiltComponents.FragmentC.Builder {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(ComponentImpl componentImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public OrbisApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(componentImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements OrbisApp_HiltComponents.ViewWithFragmentC.Builder {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(ComponentImpl componentImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public OrbisApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(componentImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements OrbisApp_HiltComponents.ViewC.Builder {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public OrbisApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(componentImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements OrbisApp_HiltComponents.ViewModelC.Builder {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(ComponentImpl componentImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public OrbisApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(componentImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements OrbisApp_HiltComponents.ServiceC.Builder {
    private final ComponentImpl componentImpl;

    private Service service;

    private ServiceCBuilder(ComponentImpl componentImpl) {
      this.componentImpl = componentImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public OrbisApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(componentImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends OrbisApp_HiltComponents.ViewWithFragmentC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    ViewWithFragmentCImpl(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, FragmentCImpl fragmentCImpl, View viewParam) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends OrbisApp_HiltComponents.FragmentC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    FragmentCImpl(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, Fragment fragmentParam) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(componentImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends OrbisApp_HiltComponents.ViewC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    ViewCImpl(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends OrbisApp_HiltComponents.ActivityC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    ActivityCImpl(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        Activity activityParam) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity arg0) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(componentImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(ImmutableMap.<String, Boolean>of(MainViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, MainViewModel_HiltModules.KeyModule.provide()));
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(componentImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(componentImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(componentImpl, activityRetainedCImpl, activityCImpl);
    }
  }

  private static final class ViewModelCImpl extends OrbisApp_HiltComponents.ViewModelC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    Provider<MainViewModel> mainViewModelProvider;

    ViewModelCImpl(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
        SavedStateHandle savedStateHandleParam, ViewModelLifecycle viewModelLifecycleParam) {
      this.componentImpl = componentImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.mainViewModelProvider = new SwitchingProvider<>(componentImpl, activityRetainedCImpl, viewModelCImpl, 0);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(ImmutableMap.<String, javax.inject.Provider<ViewModel>>of(MainViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) (mainViewModelProvider))));
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return ImmutableMap.<Class<?>, Object>of();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final ComponentImpl componentImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.componentImpl = componentImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // app.orbis.ui.MainViewModel
          return (T) new MainViewModel(componentImpl.apiKeyCryptoProvider.get(), componentImpl.formatDetectorProvider.get(), componentImpl.provideOpenAiChatProvider.get(), componentImpl.provideGeminiChatProvider.get(), componentImpl.provideAnthropicChatProvider.get(), componentImpl.provideOpenAiImageProvider.get(), componentImpl.provideOpenAiSpeechProvider.get(), componentImpl.settingsStoreProvider.get(), componentImpl.localHistoryStoreProvider.get(), componentImpl.updateCheckerProvider.get(), componentImpl.mediaStoreExporterProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends OrbisApp_HiltComponents.ActivityRetainedC {
    private final ComponentImpl componentImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    ActivityRetainedCImpl(ComponentImpl componentImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.componentImpl = componentImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(componentImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(componentImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final ComponentImpl componentImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(ComponentImpl componentImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.componentImpl = componentImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends OrbisApp_HiltComponents.ServiceC {
    private final ComponentImpl componentImpl;

    private final ServiceCImpl serviceCImpl = this;

    ServiceCImpl(ComponentImpl componentImpl, Service serviceParam) {
      this.componentImpl = componentImpl;


    }
  }

  private static final class ComponentImpl extends OrbisApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final ComponentImpl componentImpl = this;

    Provider<ApiKeyCrypto> apiKeyCryptoProvider;

    Provider<OkHttpClient> provideOkHttpClientProvider;

    Provider<Json> provideJsonProvider;

    Provider<OpenAiCatalogAdapter> provideOpenAiCatalogProvider;

    Provider<GeminiCatalogAdapter> provideGeminiCatalogProvider;

    Provider<AnthropicCatalogAdapter> provideAnthropicCatalogProvider;

    Provider<FormatDetector> formatDetectorProvider;

    Provider<OpenAiChatAdapter> provideOpenAiChatProvider;

    Provider<GeminiChatAdapter> provideGeminiChatProvider;

    Provider<AnthropicChatAdapter> provideAnthropicChatProvider;

    Provider<OpenAiImageAdapter> provideOpenAiImageProvider;

    Provider<OpenAiSpeechAdapter> provideOpenAiSpeechProvider;

    Provider<SettingsStore> settingsStoreProvider;

    Provider<LocalHistoryStore> localHistoryStoreProvider;

    Provider<UpdateChecker> updateCheckerProvider;

    Provider<MediaStoreExporter> mediaStoreExporterProvider;

    ComponentImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    HiltWorkerFactory hiltWorkerFactory() {
      return WorkerFactoryModule_ProvideFactoryFactory.provideFactory(ImmutableMap.<String, javax.inject.Provider<WorkerAssistedFactory<? extends ListenableWorker>>>of());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.apiKeyCryptoProvider = DoubleCheck.provider(new SwitchingProvider<ApiKeyCrypto>(componentImpl, 0));
      this.provideOkHttpClientProvider = DoubleCheck.provider(new SwitchingProvider<OkHttpClient>(componentImpl, 3));
      this.provideJsonProvider = DoubleCheck.provider(new SwitchingProvider<Json>(componentImpl, 4));
      this.provideOpenAiCatalogProvider = DoubleCheck.provider(new SwitchingProvider<OpenAiCatalogAdapter>(componentImpl, 2));
      this.provideGeminiCatalogProvider = DoubleCheck.provider(new SwitchingProvider<GeminiCatalogAdapter>(componentImpl, 5));
      this.provideAnthropicCatalogProvider = DoubleCheck.provider(new SwitchingProvider<AnthropicCatalogAdapter>(componentImpl, 6));
      this.formatDetectorProvider = DoubleCheck.provider(new SwitchingProvider<FormatDetector>(componentImpl, 1));
      this.provideOpenAiChatProvider = DoubleCheck.provider(new SwitchingProvider<OpenAiChatAdapter>(componentImpl, 7));
      this.provideGeminiChatProvider = DoubleCheck.provider(new SwitchingProvider<GeminiChatAdapter>(componentImpl, 8));
      this.provideAnthropicChatProvider = DoubleCheck.provider(new SwitchingProvider<AnthropicChatAdapter>(componentImpl, 9));
      this.provideOpenAiImageProvider = DoubleCheck.provider(new SwitchingProvider<OpenAiImageAdapter>(componentImpl, 10));
      this.provideOpenAiSpeechProvider = DoubleCheck.provider(new SwitchingProvider<OpenAiSpeechAdapter>(componentImpl, 11));
      this.settingsStoreProvider = DoubleCheck.provider(new SwitchingProvider<SettingsStore>(componentImpl, 12));
      this.localHistoryStoreProvider = DoubleCheck.provider(new SwitchingProvider<LocalHistoryStore>(componentImpl, 13));
      this.updateCheckerProvider = DoubleCheck.provider(new SwitchingProvider<UpdateChecker>(componentImpl, 14));
      this.mediaStoreExporterProvider = DoubleCheck.provider(new SwitchingProvider<MediaStoreExporter>(componentImpl, 15));
    }

    @Override
    public void injectOrbisApp(OrbisApp arg0) {
      injectOrbisApp2(arg0);
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return ImmutableSet.<Boolean>of();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(componentImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(componentImpl);
    }

    private OrbisApp injectOrbisApp2(OrbisApp instance) {
      OrbisApp_MembersInjector.injectWorkerFactory(instance, hiltWorkerFactory());
      return instance;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final ComponentImpl componentImpl;

      private final int id;

      SwitchingProvider(ComponentImpl componentImpl, int id) {
        this.componentImpl = componentImpl;
        this.id = id;
      }

      @Override
      @SuppressWarnings("unchecked")
      public T get() {
        switch (id) {
          case 0: // app.orbis.data.security.ApiKeyCrypto
          return (T) new ApiKeyCrypto(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule));

          case 1: // app.orbis.data.adapter.FormatDetector
          return (T) new FormatDetector(componentImpl.provideOpenAiCatalogProvider.get(), componentImpl.provideGeminiCatalogProvider.get(), componentImpl.provideAnthropicCatalogProvider.get());

          case 2: // app.orbis.data.adapter.openai.OpenAiCatalogAdapter
          return (T) AppModule_ProvideOpenAiCatalogFactory.provideOpenAiCatalog(componentImpl.provideOkHttpClientProvider.get(), componentImpl.provideJsonProvider.get());

          case 3: // okhttp3.OkHttpClient
          return (T) AppModule_ProvideOkHttpClientFactory.provideOkHttpClient();

          case 4: // kotlinx.serialization.json.Json
          return (T) AppModule_ProvideJsonFactory.provideJson();

          case 5: // app.orbis.data.adapter.gemini.GeminiCatalogAdapter
          return (T) AppModule_ProvideGeminiCatalogFactory.provideGeminiCatalog(componentImpl.provideOkHttpClientProvider.get(), componentImpl.provideJsonProvider.get());

          case 6: // app.orbis.data.adapter.anthropic.AnthropicCatalogAdapter
          return (T) AppModule_ProvideAnthropicCatalogFactory.provideAnthropicCatalog(componentImpl.provideOkHttpClientProvider.get(), componentImpl.provideJsonProvider.get());

          case 7: // app.orbis.data.adapter.openai.OpenAiChatAdapter
          return (T) AppModule_ProvideOpenAiChatFactory.provideOpenAiChat(componentImpl.provideOkHttpClientProvider.get(), componentImpl.provideJsonProvider.get());

          case 8: // app.orbis.data.adapter.gemini.GeminiChatAdapter
          return (T) AppModule_ProvideGeminiChatFactory.provideGeminiChat(componentImpl.provideOkHttpClientProvider.get(), componentImpl.provideJsonProvider.get());

          case 9: // app.orbis.data.adapter.anthropic.AnthropicChatAdapter
          return (T) AppModule_ProvideAnthropicChatFactory.provideAnthropicChat(componentImpl.provideOkHttpClientProvider.get(), componentImpl.provideJsonProvider.get());

          case 10: // app.orbis.data.adapter.openai.OpenAiImageAdapter
          return (T) AppModule_ProvideOpenAiImageFactory.provideOpenAiImage(componentImpl.provideOkHttpClientProvider.get(), componentImpl.provideJsonProvider.get());

          case 11: // app.orbis.data.adapter.openai.OpenAiSpeechAdapter
          return (T) AppModule_ProvideOpenAiSpeechFactory.provideOpenAiSpeech(componentImpl.provideOkHttpClientProvider.get());

          case 12: // app.orbis.data.prefs.SettingsStore
          return (T) new SettingsStore(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule));

          case 13: // app.orbis.data.storage.LocalHistoryStore
          return (T) new LocalHistoryStore(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule));

          case 14: // app.orbis.data.update.UpdateChecker
          return (T) new UpdateChecker(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule), componentImpl.provideOkHttpClientProvider.get(), componentImpl.provideJsonProvider.get());

          case 15: // app.orbis.data.storage.MediaStoreExporter
          return (T) new MediaStoreExporter(ApplicationContextModule_ProvideContextFactory.provideContext(componentImpl.applicationContextModule));

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
