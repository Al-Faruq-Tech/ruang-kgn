package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.local.UserPreferences;
import com.ujereading.app.data.repository.AuthRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class AuthViewModel_Factory implements Factory<AuthViewModel> {
  private final Provider<UserPreferences> userPreferencesProvider;

  private final Provider<AuthRepository> authRepositoryProvider;

  public AuthViewModel_Factory(Provider<UserPreferences> userPreferencesProvider,
      Provider<AuthRepository> authRepositoryProvider) {
    this.userPreferencesProvider = userPreferencesProvider;
    this.authRepositoryProvider = authRepositoryProvider;
  }

  @Override
  public AuthViewModel get() {
    return newInstance(userPreferencesProvider.get(), authRepositoryProvider.get());
  }

  public static AuthViewModel_Factory create(Provider<UserPreferences> userPreferencesProvider,
      Provider<AuthRepository> authRepositoryProvider) {
    return new AuthViewModel_Factory(userPreferencesProvider, authRepositoryProvider);
  }

  public static AuthViewModel newInstance(UserPreferences userPreferences,
      AuthRepository authRepository) {
    return new AuthViewModel(userPreferences, authRepository);
  }
}
