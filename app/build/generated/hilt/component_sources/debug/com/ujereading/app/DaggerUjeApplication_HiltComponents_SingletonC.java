package com.ujereading.app;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.ujereading.app.data.billing.BillingManager;
import com.ujereading.app.data.local.AchievementDao;
import com.ujereading.app.data.local.AppDatabase;
import com.ujereading.app.data.local.BookDao;
import com.ujereading.app.data.local.BookmarkDao;
import com.ujereading.app.data.local.ChapterDao;
import com.ujereading.app.data.local.DraftDao;
import com.ujereading.app.data.local.NotificationDao;
import com.ujereading.app.data.local.QuestDao;
import com.ujereading.app.data.local.ReadingProgressDao;
import com.ujereading.app.data.local.SearchHistoryDao;
import com.ujereading.app.data.local.UserDao;
import com.ujereading.app.data.local.UserPreferences;
import com.ujereading.app.data.network.AuthService;
import com.ujereading.app.data.network.BedahKaryaService;
import com.ujereading.app.data.network.ContentService;
import com.ujereading.app.data.network.ContestService;
import com.ujereading.app.data.network.CreatorService;
import com.ujereading.app.data.network.DiscussionService;
import com.ujereading.app.data.network.NotificationService;
import com.ujereading.app.data.network.PowerUpService;
import com.ujereading.app.data.network.QuestService;
import com.ujereading.app.data.network.QueueService;
import com.ujereading.app.data.network.ReportService;
import com.ujereading.app.data.network.ShopService;
import com.ujereading.app.data.network.SocialService;
import com.ujereading.app.data.network.UserService;
import com.ujereading.app.data.repository.AuthRepository;
import com.ujereading.app.data.repository.BedahKaryaRepository;
import com.ujereading.app.data.repository.BookRepository;
import com.ujereading.app.data.repository.BookmarkRepository;
import com.ujereading.app.data.repository.ContestRepository;
import com.ujereading.app.data.repository.DiscussionRepository;
import com.ujereading.app.data.repository.NotificationRepository;
import com.ujereading.app.data.repository.QuestRepository;
import com.ujereading.app.data.repository.SocialRepository;
import com.ujereading.app.data.repository.UserRepository;
import com.ujereading.app.data.service.RealTimeService;
import com.ujereading.app.di.AppModule_ProvideAchievementDaoFactory;
import com.ujereading.app.di.AppModule_ProvideAppDatabaseFactory;
import com.ujereading.app.di.AppModule_ProvideBookDaoFactory;
import com.ujereading.app.di.AppModule_ProvideBookmarkDaoFactory;
import com.ujereading.app.di.AppModule_ProvideChapterDaoFactory;
import com.ujereading.app.di.AppModule_ProvideDraftDaoFactory;
import com.ujereading.app.di.AppModule_ProvideNotificationDaoFactory;
import com.ujereading.app.di.AppModule_ProvideQuestDaoFactory;
import com.ujereading.app.di.AppModule_ProvideReadingProgressDaoFactory;
import com.ujereading.app.di.AppModule_ProvideSearchHistoryDaoFactory;
import com.ujereading.app.di.AppModule_ProvideUserDaoFactory;
import com.ujereading.app.di.AppModule_ProvideUserPreferencesFactory;
import com.ujereading.app.di.NetworkModule_ProvideAuthInterceptorFactory;
import com.ujereading.app.di.NetworkModule_ProvideAuthServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideBedahKaryaServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideContentServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideContestServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideCreatorServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideDiscussionServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideNotificationServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideOkHttpClientFactory;
import com.ujereading.app.di.NetworkModule_ProvidePowerUpServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideQuestServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideQueueServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideReportServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideRetrofitFactory;
import com.ujereading.app.di.NetworkModule_ProvideShopServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideSocialServiceFactory;
import com.ujereading.app.di.NetworkModule_ProvideTokenAuthenticatorFactory;
import com.ujereading.app.di.NetworkModule_ProvideUserServiceFactory;
import com.ujereading.app.service.MyFirebaseMessagingService;
import com.ujereading.app.service.MyFirebaseMessagingService_MembersInjector;
import com.ujereading.app.ui.viewmodel.AuthViewModel;
import com.ujereading.app.ui.viewmodel.AuthViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.BedahKaryaViewModel;
import com.ujereading.app.ui.viewmodel.BedahKaryaViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.BookDetailViewModel;
import com.ujereading.app.ui.viewmodel.BookDetailViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.ContestViewModel;
import com.ujereading.app.ui.viewmodel.ContestViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.CreatorViewModel;
import com.ujereading.app.ui.viewmodel.CreatorViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.DiscussionViewModel;
import com.ujereading.app.ui.viewmodel.DiscussionViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.EditorViewModel;
import com.ujereading.app.ui.viewmodel.EditorViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.ExploreViewModel;
import com.ujereading.app.ui.viewmodel.ExploreViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.HomeViewModel;
import com.ujereading.app.ui.viewmodel.HomeViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.InventoryViewModel;
import com.ujereading.app.ui.viewmodel.InventoryViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.LibraryViewModel;
import com.ujereading.app.ui.viewmodel.LibraryViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.NotificationsViewModel;
import com.ujereading.app.ui.viewmodel.NotificationsViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.ProfileViewModel;
import com.ujereading.app.ui.viewmodel.ProfileViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.QuestViewModel;
import com.ujereading.app.ui.viewmodel.QuestViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.ReaderViewModel;
import com.ujereading.app.ui.viewmodel.ReaderViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.SearchViewModel;
import com.ujereading.app.ui.viewmodel.SearchViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.ShopViewModel;
import com.ujereading.app.ui.viewmodel.ShopViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.TintaEmasViewModel;
import com.ujereading.app.ui.viewmodel.TintaEmasViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.TopicSelectionViewModel;
import com.ujereading.app.ui.viewmodel.TopicSelectionViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.VerificationViewModel;
import com.ujereading.app.ui.viewmodel.VerificationViewModel_HiltModules;
import com.ujereading.app.ui.viewmodel.WritePartViewModel;
import com.ujereading.app.ui.viewmodel.WritePartViewModel_HiltModules;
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
import dagger.internal.IdentifierNameString;
import dagger.internal.KeepFieldType;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;
import okhttp3.Authenticator;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;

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
    "cast"
})
public final class DaggerUjeApplication_HiltComponents_SingletonC {
  private DaggerUjeApplication_HiltComponents_SingletonC() {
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

    public UjeApplication_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements UjeApplication_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public UjeApplication_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements UjeApplication_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public UjeApplication_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements UjeApplication_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public UjeApplication_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements UjeApplication_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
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
    public UjeApplication_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements UjeApplication_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public UjeApplication_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements UjeApplication_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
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
    public UjeApplication_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements UjeApplication_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public UjeApplication_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends UjeApplication_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends UjeApplication_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends UjeApplication_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends UjeApplication_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
      injectMainActivity2(mainActivity);
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(ImmutableMap.<String, Boolean>builderWithExpectedSize(21).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_AuthViewModel, AuthViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_BedahKaryaViewModel, BedahKaryaViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_BookDetailViewModel, BookDetailViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_ContestViewModel, ContestViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_CreatorViewModel, CreatorViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_DiscussionViewModel, DiscussionViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_EditorViewModel, EditorViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_ExploreViewModel, ExploreViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_HomeViewModel, HomeViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_InventoryViewModel, InventoryViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_LibraryViewModel, LibraryViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_NotificationsViewModel, NotificationsViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_ProfileViewModel, ProfileViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_QuestViewModel, QuestViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_ReaderViewModel, ReaderViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_SearchViewModel, SearchViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_ShopViewModel, ShopViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_TintaEmasViewModel, TintaEmasViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_TopicSelectionViewModel, TopicSelectionViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_VerificationViewModel, VerificationViewModel_HiltModules.KeyModule.provide()).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_WritePartViewModel, WritePartViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @CanIgnoreReturnValue
    private MainActivity injectMainActivity2(MainActivity instance) {
      MainActivity_MembersInjector.injectUserPreferences(instance, singletonCImpl.provideUserPreferencesProvider.get());
      MainActivity_MembersInjector.injectRealTimeService(instance, singletonCImpl.realTimeServiceProvider.get());
      return instance;
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_ujereading_app_ui_viewmodel_AuthViewModel = "com.ujereading.app.ui.viewmodel.AuthViewModel";

      static String com_ujereading_app_ui_viewmodel_SearchViewModel = "com.ujereading.app.ui.viewmodel.SearchViewModel";

      static String com_ujereading_app_ui_viewmodel_QuestViewModel = "com.ujereading.app.ui.viewmodel.QuestViewModel";

      static String com_ujereading_app_ui_viewmodel_ExploreViewModel = "com.ujereading.app.ui.viewmodel.ExploreViewModel";

      static String com_ujereading_app_ui_viewmodel_VerificationViewModel = "com.ujereading.app.ui.viewmodel.VerificationViewModel";

      static String com_ujereading_app_ui_viewmodel_ShopViewModel = "com.ujereading.app.ui.viewmodel.ShopViewModel";

      static String com_ujereading_app_ui_viewmodel_TintaEmasViewModel = "com.ujereading.app.ui.viewmodel.TintaEmasViewModel";

      static String com_ujereading_app_ui_viewmodel_CreatorViewModel = "com.ujereading.app.ui.viewmodel.CreatorViewModel";

      static String com_ujereading_app_ui_viewmodel_DiscussionViewModel = "com.ujereading.app.ui.viewmodel.DiscussionViewModel";

      static String com_ujereading_app_ui_viewmodel_LibraryViewModel = "com.ujereading.app.ui.viewmodel.LibraryViewModel";

      static String com_ujereading_app_ui_viewmodel_ReaderViewModel = "com.ujereading.app.ui.viewmodel.ReaderViewModel";

      static String com_ujereading_app_ui_viewmodel_BedahKaryaViewModel = "com.ujereading.app.ui.viewmodel.BedahKaryaViewModel";

      static String com_ujereading_app_ui_viewmodel_TopicSelectionViewModel = "com.ujereading.app.ui.viewmodel.TopicSelectionViewModel";

      static String com_ujereading_app_ui_viewmodel_HomeViewModel = "com.ujereading.app.ui.viewmodel.HomeViewModel";

      static String com_ujereading_app_ui_viewmodel_WritePartViewModel = "com.ujereading.app.ui.viewmodel.WritePartViewModel";

      static String com_ujereading_app_ui_viewmodel_ProfileViewModel = "com.ujereading.app.ui.viewmodel.ProfileViewModel";

      static String com_ujereading_app_ui_viewmodel_EditorViewModel = "com.ujereading.app.ui.viewmodel.EditorViewModel";

      static String com_ujereading_app_ui_viewmodel_InventoryViewModel = "com.ujereading.app.ui.viewmodel.InventoryViewModel";

      static String com_ujereading_app_ui_viewmodel_BookDetailViewModel = "com.ujereading.app.ui.viewmodel.BookDetailViewModel";

      static String com_ujereading_app_ui_viewmodel_ContestViewModel = "com.ujereading.app.ui.viewmodel.ContestViewModel";

      static String com_ujereading_app_ui_viewmodel_NotificationsViewModel = "com.ujereading.app.ui.viewmodel.NotificationsViewModel";

      @KeepFieldType
      AuthViewModel com_ujereading_app_ui_viewmodel_AuthViewModel2;

      @KeepFieldType
      SearchViewModel com_ujereading_app_ui_viewmodel_SearchViewModel2;

      @KeepFieldType
      QuestViewModel com_ujereading_app_ui_viewmodel_QuestViewModel2;

      @KeepFieldType
      ExploreViewModel com_ujereading_app_ui_viewmodel_ExploreViewModel2;

      @KeepFieldType
      VerificationViewModel com_ujereading_app_ui_viewmodel_VerificationViewModel2;

      @KeepFieldType
      ShopViewModel com_ujereading_app_ui_viewmodel_ShopViewModel2;

      @KeepFieldType
      TintaEmasViewModel com_ujereading_app_ui_viewmodel_TintaEmasViewModel2;

      @KeepFieldType
      CreatorViewModel com_ujereading_app_ui_viewmodel_CreatorViewModel2;

      @KeepFieldType
      DiscussionViewModel com_ujereading_app_ui_viewmodel_DiscussionViewModel2;

      @KeepFieldType
      LibraryViewModel com_ujereading_app_ui_viewmodel_LibraryViewModel2;

      @KeepFieldType
      ReaderViewModel com_ujereading_app_ui_viewmodel_ReaderViewModel2;

      @KeepFieldType
      BedahKaryaViewModel com_ujereading_app_ui_viewmodel_BedahKaryaViewModel2;

      @KeepFieldType
      TopicSelectionViewModel com_ujereading_app_ui_viewmodel_TopicSelectionViewModel2;

      @KeepFieldType
      HomeViewModel com_ujereading_app_ui_viewmodel_HomeViewModel2;

      @KeepFieldType
      WritePartViewModel com_ujereading_app_ui_viewmodel_WritePartViewModel2;

      @KeepFieldType
      ProfileViewModel com_ujereading_app_ui_viewmodel_ProfileViewModel2;

      @KeepFieldType
      EditorViewModel com_ujereading_app_ui_viewmodel_EditorViewModel2;

      @KeepFieldType
      InventoryViewModel com_ujereading_app_ui_viewmodel_InventoryViewModel2;

      @KeepFieldType
      BookDetailViewModel com_ujereading_app_ui_viewmodel_BookDetailViewModel2;

      @KeepFieldType
      ContestViewModel com_ujereading_app_ui_viewmodel_ContestViewModel2;

      @KeepFieldType
      NotificationsViewModel com_ujereading_app_ui_viewmodel_NotificationsViewModel2;
    }
  }

  private static final class ViewModelCImpl extends UjeApplication_HiltComponents.ViewModelC {
    private final SavedStateHandle savedStateHandle;

    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<AuthViewModel> authViewModelProvider;

    private Provider<BedahKaryaViewModel> bedahKaryaViewModelProvider;

    private Provider<BookDetailViewModel> bookDetailViewModelProvider;

    private Provider<ContestViewModel> contestViewModelProvider;

    private Provider<CreatorViewModel> creatorViewModelProvider;

    private Provider<DiscussionViewModel> discussionViewModelProvider;

    private Provider<EditorViewModel> editorViewModelProvider;

    private Provider<ExploreViewModel> exploreViewModelProvider;

    private Provider<HomeViewModel> homeViewModelProvider;

    private Provider<InventoryViewModel> inventoryViewModelProvider;

    private Provider<LibraryViewModel> libraryViewModelProvider;

    private Provider<NotificationsViewModel> notificationsViewModelProvider;

    private Provider<ProfileViewModel> profileViewModelProvider;

    private Provider<QuestViewModel> questViewModelProvider;

    private Provider<ReaderViewModel> readerViewModelProvider;

    private Provider<SearchViewModel> searchViewModelProvider;

    private Provider<ShopViewModel> shopViewModelProvider;

    private Provider<TintaEmasViewModel> tintaEmasViewModelProvider;

    private Provider<TopicSelectionViewModel> topicSelectionViewModelProvider;

    private Provider<VerificationViewModel> verificationViewModelProvider;

    private Provider<WritePartViewModel> writePartViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.savedStateHandle = savedStateHandleParam;
      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.authViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.bedahKaryaViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.bookDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.contestViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.creatorViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.discussionViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.editorViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.exploreViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.homeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
      this.inventoryViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 9);
      this.libraryViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 10);
      this.notificationsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 11);
      this.profileViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 12);
      this.questViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 13);
      this.readerViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 14);
      this.searchViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 15);
      this.shopViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 16);
      this.tintaEmasViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 17);
      this.topicSelectionViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 18);
      this.verificationViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 19);
      this.writePartViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 20);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(ImmutableMap.<String, javax.inject.Provider<ViewModel>>builderWithExpectedSize(21).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_AuthViewModel, ((Provider) authViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_BedahKaryaViewModel, ((Provider) bedahKaryaViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_BookDetailViewModel, ((Provider) bookDetailViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_ContestViewModel, ((Provider) contestViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_CreatorViewModel, ((Provider) creatorViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_DiscussionViewModel, ((Provider) discussionViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_EditorViewModel, ((Provider) editorViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_ExploreViewModel, ((Provider) exploreViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_HomeViewModel, ((Provider) homeViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_InventoryViewModel, ((Provider) inventoryViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_LibraryViewModel, ((Provider) libraryViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_NotificationsViewModel, ((Provider) notificationsViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_ProfileViewModel, ((Provider) profileViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_QuestViewModel, ((Provider) questViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_ReaderViewModel, ((Provider) readerViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_SearchViewModel, ((Provider) searchViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_ShopViewModel, ((Provider) shopViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_TintaEmasViewModel, ((Provider) tintaEmasViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_TopicSelectionViewModel, ((Provider) topicSelectionViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_VerificationViewModel, ((Provider) verificationViewModelProvider)).put(LazyClassKeyProvider.com_ujereading_app_ui_viewmodel_WritePartViewModel, ((Provider) writePartViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return ImmutableMap.<Class<?>, Object>of();
    }

    @IdentifierNameString
    private static final class LazyClassKeyProvider {
      static String com_ujereading_app_ui_viewmodel_BedahKaryaViewModel = "com.ujereading.app.ui.viewmodel.BedahKaryaViewModel";

      static String com_ujereading_app_ui_viewmodel_CreatorViewModel = "com.ujereading.app.ui.viewmodel.CreatorViewModel";

      static String com_ujereading_app_ui_viewmodel_ExploreViewModel = "com.ujereading.app.ui.viewmodel.ExploreViewModel";

      static String com_ujereading_app_ui_viewmodel_InventoryViewModel = "com.ujereading.app.ui.viewmodel.InventoryViewModel";

      static String com_ujereading_app_ui_viewmodel_SearchViewModel = "com.ujereading.app.ui.viewmodel.SearchViewModel";

      static String com_ujereading_app_ui_viewmodel_WritePartViewModel = "com.ujereading.app.ui.viewmodel.WritePartViewModel";

      static String com_ujereading_app_ui_viewmodel_QuestViewModel = "com.ujereading.app.ui.viewmodel.QuestViewModel";

      static String com_ujereading_app_ui_viewmodel_TopicSelectionViewModel = "com.ujereading.app.ui.viewmodel.TopicSelectionViewModel";

      static String com_ujereading_app_ui_viewmodel_ContestViewModel = "com.ujereading.app.ui.viewmodel.ContestViewModel";

      static String com_ujereading_app_ui_viewmodel_HomeViewModel = "com.ujereading.app.ui.viewmodel.HomeViewModel";

      static String com_ujereading_app_ui_viewmodel_ShopViewModel = "com.ujereading.app.ui.viewmodel.ShopViewModel";

      static String com_ujereading_app_ui_viewmodel_LibraryViewModel = "com.ujereading.app.ui.viewmodel.LibraryViewModel";

      static String com_ujereading_app_ui_viewmodel_NotificationsViewModel = "com.ujereading.app.ui.viewmodel.NotificationsViewModel";

      static String com_ujereading_app_ui_viewmodel_AuthViewModel = "com.ujereading.app.ui.viewmodel.AuthViewModel";

      static String com_ujereading_app_ui_viewmodel_TintaEmasViewModel = "com.ujereading.app.ui.viewmodel.TintaEmasViewModel";

      static String com_ujereading_app_ui_viewmodel_EditorViewModel = "com.ujereading.app.ui.viewmodel.EditorViewModel";

      static String com_ujereading_app_ui_viewmodel_ReaderViewModel = "com.ujereading.app.ui.viewmodel.ReaderViewModel";

      static String com_ujereading_app_ui_viewmodel_ProfileViewModel = "com.ujereading.app.ui.viewmodel.ProfileViewModel";

      static String com_ujereading_app_ui_viewmodel_VerificationViewModel = "com.ujereading.app.ui.viewmodel.VerificationViewModel";

      static String com_ujereading_app_ui_viewmodel_BookDetailViewModel = "com.ujereading.app.ui.viewmodel.BookDetailViewModel";

      static String com_ujereading_app_ui_viewmodel_DiscussionViewModel = "com.ujereading.app.ui.viewmodel.DiscussionViewModel";

      @KeepFieldType
      BedahKaryaViewModel com_ujereading_app_ui_viewmodel_BedahKaryaViewModel2;

      @KeepFieldType
      CreatorViewModel com_ujereading_app_ui_viewmodel_CreatorViewModel2;

      @KeepFieldType
      ExploreViewModel com_ujereading_app_ui_viewmodel_ExploreViewModel2;

      @KeepFieldType
      InventoryViewModel com_ujereading_app_ui_viewmodel_InventoryViewModel2;

      @KeepFieldType
      SearchViewModel com_ujereading_app_ui_viewmodel_SearchViewModel2;

      @KeepFieldType
      WritePartViewModel com_ujereading_app_ui_viewmodel_WritePartViewModel2;

      @KeepFieldType
      QuestViewModel com_ujereading_app_ui_viewmodel_QuestViewModel2;

      @KeepFieldType
      TopicSelectionViewModel com_ujereading_app_ui_viewmodel_TopicSelectionViewModel2;

      @KeepFieldType
      ContestViewModel com_ujereading_app_ui_viewmodel_ContestViewModel2;

      @KeepFieldType
      HomeViewModel com_ujereading_app_ui_viewmodel_HomeViewModel2;

      @KeepFieldType
      ShopViewModel com_ujereading_app_ui_viewmodel_ShopViewModel2;

      @KeepFieldType
      LibraryViewModel com_ujereading_app_ui_viewmodel_LibraryViewModel2;

      @KeepFieldType
      NotificationsViewModel com_ujereading_app_ui_viewmodel_NotificationsViewModel2;

      @KeepFieldType
      AuthViewModel com_ujereading_app_ui_viewmodel_AuthViewModel2;

      @KeepFieldType
      TintaEmasViewModel com_ujereading_app_ui_viewmodel_TintaEmasViewModel2;

      @KeepFieldType
      EditorViewModel com_ujereading_app_ui_viewmodel_EditorViewModel2;

      @KeepFieldType
      ReaderViewModel com_ujereading_app_ui_viewmodel_ReaderViewModel2;

      @KeepFieldType
      ProfileViewModel com_ujereading_app_ui_viewmodel_ProfileViewModel2;

      @KeepFieldType
      VerificationViewModel com_ujereading_app_ui_viewmodel_VerificationViewModel2;

      @KeepFieldType
      BookDetailViewModel com_ujereading_app_ui_viewmodel_BookDetailViewModel2;

      @KeepFieldType
      DiscussionViewModel com_ujereading_app_ui_viewmodel_DiscussionViewModel2;
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.ujereading.app.ui.viewmodel.AuthViewModel 
          return (T) new AuthViewModel(singletonCImpl.provideUserPreferencesProvider.get(), singletonCImpl.authRepositoryProvider.get());

          case 1: // com.ujereading.app.ui.viewmodel.BedahKaryaViewModel 
          return (T) new BedahKaryaViewModel(singletonCImpl.bedahKaryaRepositoryProvider.get(), singletonCImpl.provideUserServiceProvider.get());

          case 2: // com.ujereading.app.ui.viewmodel.BookDetailViewModel 
          return (T) new BookDetailViewModel(singletonCImpl.provideContentServiceProvider.get(), singletonCImpl.provideQueueServiceProvider.get(), singletonCImpl.socialRepositoryProvider.get(), singletonCImpl.userRepositoryProvider.get(), singletonCImpl.bookRepositoryProvider.get(), singletonCImpl.provideReportServiceProvider.get());

          case 3: // com.ujereading.app.ui.viewmodel.ContestViewModel 
          return (T) new ContestViewModel(singletonCImpl.contestRepositoryProvider.get());

          case 4: // com.ujereading.app.ui.viewmodel.CreatorViewModel 
          return (T) new CreatorViewModel(singletonCImpl.provideCreatorServiceProvider.get(), singletonCImpl.provideDraftDaoProvider.get(), singletonCImpl.provideUserPreferencesProvider.get());

          case 5: // com.ujereading.app.ui.viewmodel.DiscussionViewModel 
          return (T) new DiscussionViewModel(singletonCImpl.discussionRepositoryProvider.get());

          case 6: // com.ujereading.app.ui.viewmodel.EditorViewModel 
          return (T) new EditorViewModel(singletonCImpl.provideDraftDaoProvider.get(), singletonCImpl.provideCreatorServiceProvider.get(), singletonCImpl.provideContentServiceProvider.get(), singletonCImpl.provideUserPreferencesProvider.get(), viewModelCImpl.savedStateHandle);

          case 7: // com.ujereading.app.ui.viewmodel.ExploreViewModel 
          return (T) new ExploreViewModel(singletonCImpl.bookRepositoryProvider.get(), singletonCImpl.socialRepositoryProvider.get());

          case 8: // com.ujereading.app.ui.viewmodel.HomeViewModel 
          return (T) new HomeViewModel(singletonCImpl.bookRepositoryProvider.get(), singletonCImpl.userRepositoryProvider.get(), singletonCImpl.notificationRepositoryProvider.get(), singletonCImpl.provideContentServiceProvider.get(), singletonCImpl.provideUserServiceProvider.get(), singletonCImpl.provideUserPreferencesProvider.get());

          case 9: // com.ujereading.app.ui.viewmodel.InventoryViewModel 
          return (T) new InventoryViewModel(singletonCImpl.userRepositoryProvider.get());

          case 10: // com.ujereading.app.ui.viewmodel.LibraryViewModel 
          return (T) new LibraryViewModel(singletonCImpl.provideContentServiceProvider.get(), singletonCImpl.provideQueueServiceProvider.get());

          case 11: // com.ujereading.app.ui.viewmodel.NotificationsViewModel 
          return (T) new NotificationsViewModel(singletonCImpl.notificationRepositoryProvider.get());

          case 12: // com.ujereading.app.ui.viewmodel.ProfileViewModel 
          return (T) new ProfileViewModel(singletonCImpl.userRepositoryProvider.get(), singletonCImpl.provideContentServiceProvider.get(), singletonCImpl.provideUserServiceProvider.get());

          case 13: // com.ujereading.app.ui.viewmodel.QuestViewModel 
          return (T) new QuestViewModel(singletonCImpl.questRepositoryProvider.get());

          case 14: // com.ujereading.app.ui.viewmodel.ReaderViewModel 
          return (T) new ReaderViewModel(singletonCImpl.bookRepositoryProvider.get(), singletonCImpl.bookmarkRepositoryProvider.get(), singletonCImpl.userRepositoryProvider.get(), singletonCImpl.provideContentServiceProvider.get(), singletonCImpl.provideUserPreferencesProvider.get());

          case 15: // com.ujereading.app.ui.viewmodel.SearchViewModel 
          return (T) new SearchViewModel(singletonCImpl.bookRepositoryProvider.get(), singletonCImpl.provideSearchHistoryDaoProvider.get());

          case 16: // com.ujereading.app.ui.viewmodel.ShopViewModel 
          return (T) new ShopViewModel(singletonCImpl.billingManagerProvider.get(), singletonCImpl.provideShopServiceProvider.get(), singletonCImpl.provideUserServiceProvider.get(), singletonCImpl.providePowerUpServiceProvider.get());

          case 17: // com.ujereading.app.ui.viewmodel.TintaEmasViewModel 
          return (T) new TintaEmasViewModel(singletonCImpl.bedahKaryaRepositoryProvider.get());

          case 18: // com.ujereading.app.ui.viewmodel.TopicSelectionViewModel 
          return (T) new TopicSelectionViewModel(singletonCImpl.provideUserPreferencesProvider.get());

          case 19: // com.ujereading.app.ui.viewmodel.VerificationViewModel 
          return (T) new VerificationViewModel();

          case 20: // com.ujereading.app.ui.viewmodel.WritePartViewModel 
          return (T) new WritePartViewModel(singletonCImpl.provideCreatorServiceProvider.get(), viewModelCImpl.savedStateHandle);

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends UjeApplication_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends UjeApplication_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectMyFirebaseMessagingService(
        MyFirebaseMessagingService myFirebaseMessagingService) {
      injectMyFirebaseMessagingService2(myFirebaseMessagingService);
    }

    @CanIgnoreReturnValue
    private MyFirebaseMessagingService injectMyFirebaseMessagingService2(
        MyFirebaseMessagingService instance) {
      MyFirebaseMessagingService_MembersInjector.injectUserService(instance, singletonCImpl.provideUserServiceProvider.get());
      return instance;
    }
  }

  private static final class SingletonCImpl extends UjeApplication_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<UserPreferences> provideUserPreferencesProvider;

    private Provider<RealTimeService> realTimeServiceProvider;

    private Provider<Interceptor> provideAuthInterceptorProvider;

    private Provider<Authenticator> provideTokenAuthenticatorProvider;

    private Provider<OkHttpClient> provideOkHttpClientProvider;

    private Provider<Retrofit> provideRetrofitProvider;

    private Provider<AuthService> provideAuthServiceProvider;

    private Provider<AuthRepository> authRepositoryProvider;

    private Provider<BedahKaryaService> provideBedahKaryaServiceProvider;

    private Provider<BedahKaryaRepository> bedahKaryaRepositoryProvider;

    private Provider<UserService> provideUserServiceProvider;

    private Provider<ContentService> provideContentServiceProvider;

    private Provider<QueueService> provideQueueServiceProvider;

    private Provider<SocialService> provideSocialServiceProvider;

    private Provider<SocialRepository> socialRepositoryProvider;

    private Provider<AppDatabase> provideAppDatabaseProvider;

    private Provider<UserDao> provideUserDaoProvider;

    private Provider<ReadingProgressDao> provideReadingProgressDaoProvider;

    private Provider<UserRepository> userRepositoryProvider;

    private Provider<BookDao> provideBookDaoProvider;

    private Provider<ChapterDao> provideChapterDaoProvider;

    private Provider<BookRepository> bookRepositoryProvider;

    private Provider<ReportService> provideReportServiceProvider;

    private Provider<ContestService> provideContestServiceProvider;

    private Provider<ContestRepository> contestRepositoryProvider;

    private Provider<CreatorService> provideCreatorServiceProvider;

    private Provider<DraftDao> provideDraftDaoProvider;

    private Provider<DiscussionService> provideDiscussionServiceProvider;

    private Provider<DiscussionRepository> discussionRepositoryProvider;

    private Provider<NotificationDao> provideNotificationDaoProvider;

    private Provider<NotificationService> provideNotificationServiceProvider;

    private Provider<NotificationRepository> notificationRepositoryProvider;

    private Provider<QuestDao> provideQuestDaoProvider;

    private Provider<AchievementDao> provideAchievementDaoProvider;

    private Provider<QuestService> provideQuestServiceProvider;

    private Provider<QuestRepository> questRepositoryProvider;

    private Provider<BookmarkDao> provideBookmarkDaoProvider;

    private Provider<BookmarkRepository> bookmarkRepositoryProvider;

    private Provider<SearchHistoryDao> provideSearchHistoryDaoProvider;

    private Provider<ShopService> provideShopServiceProvider;

    private Provider<BillingManager> billingManagerProvider;

    private Provider<PowerUpService> providePowerUpServiceProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideUserPreferencesProvider = DoubleCheck.provider(new SwitchingProvider<UserPreferences>(singletonCImpl, 0));
      this.realTimeServiceProvider = DoubleCheck.provider(new SwitchingProvider<RealTimeService>(singletonCImpl, 1));
      this.provideAuthInterceptorProvider = DoubleCheck.provider(new SwitchingProvider<Interceptor>(singletonCImpl, 6));
      this.provideTokenAuthenticatorProvider = DoubleCheck.provider(new SwitchingProvider<Authenticator>(singletonCImpl, 7));
      this.provideOkHttpClientProvider = DoubleCheck.provider(new SwitchingProvider<OkHttpClient>(singletonCImpl, 5));
      this.provideRetrofitProvider = DoubleCheck.provider(new SwitchingProvider<Retrofit>(singletonCImpl, 4));
      this.provideAuthServiceProvider = DoubleCheck.provider(new SwitchingProvider<AuthService>(singletonCImpl, 3));
      this.authRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<AuthRepository>(singletonCImpl, 2));
      this.provideBedahKaryaServiceProvider = DoubleCheck.provider(new SwitchingProvider<BedahKaryaService>(singletonCImpl, 9));
      this.bedahKaryaRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<BedahKaryaRepository>(singletonCImpl, 8));
      this.provideUserServiceProvider = DoubleCheck.provider(new SwitchingProvider<UserService>(singletonCImpl, 10));
      this.provideContentServiceProvider = DoubleCheck.provider(new SwitchingProvider<ContentService>(singletonCImpl, 11));
      this.provideQueueServiceProvider = DoubleCheck.provider(new SwitchingProvider<QueueService>(singletonCImpl, 12));
      this.provideSocialServiceProvider = DoubleCheck.provider(new SwitchingProvider<SocialService>(singletonCImpl, 14));
      this.socialRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<SocialRepository>(singletonCImpl, 13));
      this.provideAppDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<AppDatabase>(singletonCImpl, 17));
      this.provideUserDaoProvider = DoubleCheck.provider(new SwitchingProvider<UserDao>(singletonCImpl, 16));
      this.provideReadingProgressDaoProvider = DoubleCheck.provider(new SwitchingProvider<ReadingProgressDao>(singletonCImpl, 18));
      this.userRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<UserRepository>(singletonCImpl, 15));
      this.provideBookDaoProvider = DoubleCheck.provider(new SwitchingProvider<BookDao>(singletonCImpl, 20));
      this.provideChapterDaoProvider = DoubleCheck.provider(new SwitchingProvider<ChapterDao>(singletonCImpl, 21));
      this.bookRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<BookRepository>(singletonCImpl, 19));
      this.provideReportServiceProvider = DoubleCheck.provider(new SwitchingProvider<ReportService>(singletonCImpl, 22));
      this.provideContestServiceProvider = DoubleCheck.provider(new SwitchingProvider<ContestService>(singletonCImpl, 24));
      this.contestRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ContestRepository>(singletonCImpl, 23));
      this.provideCreatorServiceProvider = DoubleCheck.provider(new SwitchingProvider<CreatorService>(singletonCImpl, 25));
      this.provideDraftDaoProvider = DoubleCheck.provider(new SwitchingProvider<DraftDao>(singletonCImpl, 26));
      this.provideDiscussionServiceProvider = DoubleCheck.provider(new SwitchingProvider<DiscussionService>(singletonCImpl, 28));
      this.discussionRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<DiscussionRepository>(singletonCImpl, 27));
      this.provideNotificationDaoProvider = DoubleCheck.provider(new SwitchingProvider<NotificationDao>(singletonCImpl, 30));
      this.provideNotificationServiceProvider = DoubleCheck.provider(new SwitchingProvider<NotificationService>(singletonCImpl, 31));
      this.notificationRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<NotificationRepository>(singletonCImpl, 29));
      this.provideQuestDaoProvider = DoubleCheck.provider(new SwitchingProvider<QuestDao>(singletonCImpl, 33));
      this.provideAchievementDaoProvider = DoubleCheck.provider(new SwitchingProvider<AchievementDao>(singletonCImpl, 34));
      this.provideQuestServiceProvider = DoubleCheck.provider(new SwitchingProvider<QuestService>(singletonCImpl, 35));
      this.questRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<QuestRepository>(singletonCImpl, 32));
      this.provideBookmarkDaoProvider = DoubleCheck.provider(new SwitchingProvider<BookmarkDao>(singletonCImpl, 37));
      this.bookmarkRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<BookmarkRepository>(singletonCImpl, 36));
      this.provideSearchHistoryDaoProvider = DoubleCheck.provider(new SwitchingProvider<SearchHistoryDao>(singletonCImpl, 38));
      this.provideShopServiceProvider = DoubleCheck.provider(new SwitchingProvider<ShopService>(singletonCImpl, 40));
      this.billingManagerProvider = DoubleCheck.provider(new SwitchingProvider<BillingManager>(singletonCImpl, 39));
      this.providePowerUpServiceProvider = DoubleCheck.provider(new SwitchingProvider<PowerUpService>(singletonCImpl, 41));
    }

    @Override
    public void injectUjeApplication(UjeApplication ujeApplication) {
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return ImmutableSet.<Boolean>of();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.ujereading.app.data.local.UserPreferences 
          return (T) AppModule_ProvideUserPreferencesFactory.provideUserPreferences(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 1: // com.ujereading.app.data.service.RealTimeService 
          return (T) new RealTimeService();

          case 2: // com.ujereading.app.data.repository.AuthRepository 
          return (T) new AuthRepository(singletonCImpl.provideAuthServiceProvider.get());

          case 3: // com.ujereading.app.data.network.AuthService 
          return (T) NetworkModule_ProvideAuthServiceFactory.provideAuthService(singletonCImpl.provideRetrofitProvider.get());

          case 4: // retrofit2.Retrofit 
          return (T) NetworkModule_ProvideRetrofitFactory.provideRetrofit(singletonCImpl.provideOkHttpClientProvider.get());

          case 5: // okhttp3.OkHttpClient 
          return (T) NetworkModule_ProvideOkHttpClientFactory.provideOkHttpClient(singletonCImpl.provideAuthInterceptorProvider.get(), singletonCImpl.provideTokenAuthenticatorProvider.get());

          case 6: // okhttp3.Interceptor 
          return (T) NetworkModule_ProvideAuthInterceptorFactory.provideAuthInterceptor(singletonCImpl.provideUserPreferencesProvider.get());

          case 7: // okhttp3.Authenticator 
          return (T) NetworkModule_ProvideTokenAuthenticatorFactory.provideTokenAuthenticator(singletonCImpl.provideUserPreferencesProvider.get());

          case 8: // com.ujereading.app.data.repository.BedahKaryaRepository 
          return (T) new BedahKaryaRepository(singletonCImpl.provideBedahKaryaServiceProvider.get());

          case 9: // com.ujereading.app.data.network.BedahKaryaService 
          return (T) NetworkModule_ProvideBedahKaryaServiceFactory.provideBedahKaryaService(singletonCImpl.provideRetrofitProvider.get());

          case 10: // com.ujereading.app.data.network.UserService 
          return (T) NetworkModule_ProvideUserServiceFactory.provideUserService(singletonCImpl.provideRetrofitProvider.get());

          case 11: // com.ujereading.app.data.network.ContentService 
          return (T) NetworkModule_ProvideContentServiceFactory.provideContentService(singletonCImpl.provideRetrofitProvider.get());

          case 12: // com.ujereading.app.data.network.QueueService 
          return (T) NetworkModule_ProvideQueueServiceFactory.provideQueueService(singletonCImpl.provideRetrofitProvider.get());

          case 13: // com.ujereading.app.data.repository.SocialRepository 
          return (T) new SocialRepository(singletonCImpl.provideSocialServiceProvider.get());

          case 14: // com.ujereading.app.data.network.SocialService 
          return (T) NetworkModule_ProvideSocialServiceFactory.provideSocialService(singletonCImpl.provideRetrofitProvider.get());

          case 15: // com.ujereading.app.data.repository.UserRepository 
          return (T) new UserRepository(singletonCImpl.provideUserDaoProvider.get(), singletonCImpl.provideReadingProgressDaoProvider.get(), singletonCImpl.provideUserServiceProvider.get());

          case 16: // com.ujereading.app.data.local.UserDao 
          return (T) AppModule_ProvideUserDaoFactory.provideUserDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 17: // com.ujereading.app.data.local.AppDatabase 
          return (T) AppModule_ProvideAppDatabaseFactory.provideAppDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 18: // com.ujereading.app.data.local.ReadingProgressDao 
          return (T) AppModule_ProvideReadingProgressDaoFactory.provideReadingProgressDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 19: // com.ujereading.app.data.repository.BookRepository 
          return (T) new BookRepository(singletonCImpl.provideBookDaoProvider.get(), singletonCImpl.provideChapterDaoProvider.get(), singletonCImpl.provideContentServiceProvider.get());

          case 20: // com.ujereading.app.data.local.BookDao 
          return (T) AppModule_ProvideBookDaoFactory.provideBookDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 21: // com.ujereading.app.data.local.ChapterDao 
          return (T) AppModule_ProvideChapterDaoFactory.provideChapterDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 22: // com.ujereading.app.data.network.ReportService 
          return (T) NetworkModule_ProvideReportServiceFactory.provideReportService(singletonCImpl.provideRetrofitProvider.get());

          case 23: // com.ujereading.app.data.repository.ContestRepository 
          return (T) new ContestRepository(singletonCImpl.provideContestServiceProvider.get());

          case 24: // com.ujereading.app.data.network.ContestService 
          return (T) NetworkModule_ProvideContestServiceFactory.provideContestService(singletonCImpl.provideRetrofitProvider.get());

          case 25: // com.ujereading.app.data.network.CreatorService 
          return (T) NetworkModule_ProvideCreatorServiceFactory.provideCreatorService(singletonCImpl.provideRetrofitProvider.get());

          case 26: // com.ujereading.app.data.local.DraftDao 
          return (T) AppModule_ProvideDraftDaoFactory.provideDraftDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 27: // com.ujereading.app.data.repository.DiscussionRepository 
          return (T) new DiscussionRepository(singletonCImpl.provideDiscussionServiceProvider.get());

          case 28: // com.ujereading.app.data.network.DiscussionService 
          return (T) NetworkModule_ProvideDiscussionServiceFactory.provideDiscussionService(singletonCImpl.provideRetrofitProvider.get());

          case 29: // com.ujereading.app.data.repository.NotificationRepository 
          return (T) new NotificationRepository(singletonCImpl.provideNotificationDaoProvider.get(), singletonCImpl.provideNotificationServiceProvider.get());

          case 30: // com.ujereading.app.data.local.NotificationDao 
          return (T) AppModule_ProvideNotificationDaoFactory.provideNotificationDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 31: // com.ujereading.app.data.network.NotificationService 
          return (T) NetworkModule_ProvideNotificationServiceFactory.provideNotificationService(singletonCImpl.provideRetrofitProvider.get());

          case 32: // com.ujereading.app.data.repository.QuestRepository 
          return (T) new QuestRepository(singletonCImpl.provideQuestDaoProvider.get(), singletonCImpl.provideAchievementDaoProvider.get(), singletonCImpl.provideQuestServiceProvider.get());

          case 33: // com.ujereading.app.data.local.QuestDao 
          return (T) AppModule_ProvideQuestDaoFactory.provideQuestDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 34: // com.ujereading.app.data.local.AchievementDao 
          return (T) AppModule_ProvideAchievementDaoFactory.provideAchievementDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 35: // com.ujereading.app.data.network.QuestService 
          return (T) NetworkModule_ProvideQuestServiceFactory.provideQuestService(singletonCImpl.provideRetrofitProvider.get());

          case 36: // com.ujereading.app.data.repository.BookmarkRepository 
          return (T) new BookmarkRepository(singletonCImpl.provideBookmarkDaoProvider.get());

          case 37: // com.ujereading.app.data.local.BookmarkDao 
          return (T) AppModule_ProvideBookmarkDaoFactory.provideBookmarkDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 38: // com.ujereading.app.data.local.SearchHistoryDao 
          return (T) AppModule_ProvideSearchHistoryDaoFactory.provideSearchHistoryDao(singletonCImpl.provideAppDatabaseProvider.get());

          case 39: // com.ujereading.app.data.billing.BillingManager 
          return (T) new BillingManager(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.provideShopServiceProvider.get());

          case 40: // com.ujereading.app.data.network.ShopService 
          return (T) NetworkModule_ProvideShopServiceFactory.provideShopService(singletonCImpl.provideRetrofitProvider.get());

          case 41: // com.ujereading.app.data.network.PowerUpService 
          return (T) NetworkModule_ProvidePowerUpServiceFactory.providePowerUpService(singletonCImpl.provideRetrofitProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
