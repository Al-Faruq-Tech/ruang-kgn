package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.network.ContentService;
import com.ujereading.app.data.network.UserService;
import com.ujereading.app.data.repository.UserRepository;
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
public final class ProfileViewModel_Factory implements Factory<ProfileViewModel> {
  private final Provider<UserRepository> userRepositoryProvider;

  private final Provider<ContentService> contentServiceProvider;

  private final Provider<UserService> userServiceProvider;

  public ProfileViewModel_Factory(Provider<UserRepository> userRepositoryProvider,
      Provider<ContentService> contentServiceProvider, Provider<UserService> userServiceProvider) {
    this.userRepositoryProvider = userRepositoryProvider;
    this.contentServiceProvider = contentServiceProvider;
    this.userServiceProvider = userServiceProvider;
  }

  @Override
  public ProfileViewModel get() {
    return newInstance(userRepositoryProvider.get(), contentServiceProvider.get(), userServiceProvider.get());
  }

  public static ProfileViewModel_Factory create(Provider<UserRepository> userRepositoryProvider,
      Provider<ContentService> contentServiceProvider, Provider<UserService> userServiceProvider) {
    return new ProfileViewModel_Factory(userRepositoryProvider, contentServiceProvider, userServiceProvider);
  }

  public static ProfileViewModel newInstance(UserRepository userRepository,
      ContentService contentService, UserService userService) {
    return new ProfileViewModel(userRepository, contentService, userService);
  }
}
