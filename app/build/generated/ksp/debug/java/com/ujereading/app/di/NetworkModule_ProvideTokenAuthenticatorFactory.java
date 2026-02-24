package com.ujereading.app.di;

import com.ujereading.app.data.local.UserPreferences;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import okhttp3.Authenticator;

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
    "cast"
})
public final class NetworkModule_ProvideTokenAuthenticatorFactory implements Factory<Authenticator> {
  private final Provider<UserPreferences> userPreferencesProvider;

  public NetworkModule_ProvideTokenAuthenticatorFactory(
      Provider<UserPreferences> userPreferencesProvider) {
    this.userPreferencesProvider = userPreferencesProvider;
  }

  @Override
  public Authenticator get() {
    return provideTokenAuthenticator(userPreferencesProvider.get());
  }

  public static NetworkModule_ProvideTokenAuthenticatorFactory create(
      Provider<UserPreferences> userPreferencesProvider) {
    return new NetworkModule_ProvideTokenAuthenticatorFactory(userPreferencesProvider);
  }

  public static Authenticator provideTokenAuthenticator(UserPreferences userPreferences) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideTokenAuthenticator(userPreferences));
  }
}
