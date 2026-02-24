package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.local.UserPreferences;
import com.ujereading.app.data.network.ContentService;
import com.ujereading.app.data.network.UserService;
import com.ujereading.app.data.repository.BookRepository;
import com.ujereading.app.data.repository.NotificationRepository;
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
public final class HomeViewModel_Factory implements Factory<HomeViewModel> {
  private final Provider<BookRepository> bookRepositoryProvider;

  private final Provider<UserRepository> userRepositoryProvider;

  private final Provider<NotificationRepository> notificationRepositoryProvider;

  private final Provider<ContentService> contentServiceProvider;

  private final Provider<UserService> userServiceProvider;

  private final Provider<UserPreferences> userPreferencesProvider;

  public HomeViewModel_Factory(Provider<BookRepository> bookRepositoryProvider,
      Provider<UserRepository> userRepositoryProvider,
      Provider<NotificationRepository> notificationRepositoryProvider,
      Provider<ContentService> contentServiceProvider, Provider<UserService> userServiceProvider,
      Provider<UserPreferences> userPreferencesProvider) {
    this.bookRepositoryProvider = bookRepositoryProvider;
    this.userRepositoryProvider = userRepositoryProvider;
    this.notificationRepositoryProvider = notificationRepositoryProvider;
    this.contentServiceProvider = contentServiceProvider;
    this.userServiceProvider = userServiceProvider;
    this.userPreferencesProvider = userPreferencesProvider;
  }

  @Override
  public HomeViewModel get() {
    return newInstance(bookRepositoryProvider.get(), userRepositoryProvider.get(), notificationRepositoryProvider.get(), contentServiceProvider.get(), userServiceProvider.get(), userPreferencesProvider.get());
  }

  public static HomeViewModel_Factory create(Provider<BookRepository> bookRepositoryProvider,
      Provider<UserRepository> userRepositoryProvider,
      Provider<NotificationRepository> notificationRepositoryProvider,
      Provider<ContentService> contentServiceProvider, Provider<UserService> userServiceProvider,
      Provider<UserPreferences> userPreferencesProvider) {
    return new HomeViewModel_Factory(bookRepositoryProvider, userRepositoryProvider, notificationRepositoryProvider, contentServiceProvider, userServiceProvider, userPreferencesProvider);
  }

  public static HomeViewModel newInstance(BookRepository bookRepository,
      UserRepository userRepository, NotificationRepository notificationRepository,
      ContentService contentService, UserService userService, UserPreferences userPreferences) {
    return new HomeViewModel(bookRepository, userRepository, notificationRepository, contentService, userService, userPreferences);
  }
}
