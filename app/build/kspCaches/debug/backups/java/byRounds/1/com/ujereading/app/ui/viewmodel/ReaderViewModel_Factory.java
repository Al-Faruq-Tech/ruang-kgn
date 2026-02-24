package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.local.UserPreferences;
import com.ujereading.app.data.network.ContentService;
import com.ujereading.app.data.repository.BookRepository;
import com.ujereading.app.data.repository.BookmarkRepository;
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
public final class ReaderViewModel_Factory implements Factory<ReaderViewModel> {
  private final Provider<BookRepository> bookRepositoryProvider;

  private final Provider<BookmarkRepository> repositoryProvider;

  private final Provider<UserRepository> userRepositoryProvider;

  private final Provider<ContentService> contentServiceProvider;

  private final Provider<UserPreferences> userPreferencesProvider;

  public ReaderViewModel_Factory(Provider<BookRepository> bookRepositoryProvider,
      Provider<BookmarkRepository> repositoryProvider,
      Provider<UserRepository> userRepositoryProvider,
      Provider<ContentService> contentServiceProvider,
      Provider<UserPreferences> userPreferencesProvider) {
    this.bookRepositoryProvider = bookRepositoryProvider;
    this.repositoryProvider = repositoryProvider;
    this.userRepositoryProvider = userRepositoryProvider;
    this.contentServiceProvider = contentServiceProvider;
    this.userPreferencesProvider = userPreferencesProvider;
  }

  @Override
  public ReaderViewModel get() {
    return newInstance(bookRepositoryProvider.get(), repositoryProvider.get(), userRepositoryProvider.get(), contentServiceProvider.get(), userPreferencesProvider.get());
  }

  public static ReaderViewModel_Factory create(Provider<BookRepository> bookRepositoryProvider,
      Provider<BookmarkRepository> repositoryProvider,
      Provider<UserRepository> userRepositoryProvider,
      Provider<ContentService> contentServiceProvider,
      Provider<UserPreferences> userPreferencesProvider) {
    return new ReaderViewModel_Factory(bookRepositoryProvider, repositoryProvider, userRepositoryProvider, contentServiceProvider, userPreferencesProvider);
  }

  public static ReaderViewModel newInstance(BookRepository bookRepository,
      BookmarkRepository repository, UserRepository userRepository, ContentService contentService,
      UserPreferences userPreferences) {
    return new ReaderViewModel(bookRepository, repository, userRepository, contentService, userPreferences);
  }
}
