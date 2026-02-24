package com.ujereading.app;

import com.ujereading.app.data.local.UserPreferences;
import com.ujereading.app.data.service.RealTimeService;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "cast"
})
public final class MainActivity_MembersInjector implements MembersInjector<MainActivity> {
  private final Provider<UserPreferences> userPreferencesProvider;

  private final Provider<RealTimeService> realTimeServiceProvider;

  public MainActivity_MembersInjector(Provider<UserPreferences> userPreferencesProvider,
      Provider<RealTimeService> realTimeServiceProvider) {
    this.userPreferencesProvider = userPreferencesProvider;
    this.realTimeServiceProvider = realTimeServiceProvider;
  }

  public static MembersInjector<MainActivity> create(
      Provider<UserPreferences> userPreferencesProvider,
      Provider<RealTimeService> realTimeServiceProvider) {
    return new MainActivity_MembersInjector(userPreferencesProvider, realTimeServiceProvider);
  }

  @Override
  public void injectMembers(MainActivity instance) {
    injectUserPreferences(instance, userPreferencesProvider.get());
    injectRealTimeService(instance, realTimeServiceProvider.get());
  }

  @InjectedFieldSignature("com.ujereading.app.MainActivity.userPreferences")
  public static void injectUserPreferences(MainActivity instance, UserPreferences userPreferences) {
    instance.userPreferences = userPreferences;
  }

  @InjectedFieldSignature("com.ujereading.app.MainActivity.realTimeService")
  public static void injectRealTimeService(MainActivity instance, RealTimeService realTimeService) {
    instance.realTimeService = realTimeService;
  }
}
