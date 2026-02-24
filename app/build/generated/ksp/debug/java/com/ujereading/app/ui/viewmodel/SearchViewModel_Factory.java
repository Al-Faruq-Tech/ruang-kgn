package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.local.SearchHistoryDao;
import com.ujereading.app.data.repository.BookRepository;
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
public final class SearchViewModel_Factory implements Factory<SearchViewModel> {
  private final Provider<BookRepository> repositoryProvider;

  private final Provider<SearchHistoryDao> searchHistoryDaoProvider;

  public SearchViewModel_Factory(Provider<BookRepository> repositoryProvider,
      Provider<SearchHistoryDao> searchHistoryDaoProvider) {
    this.repositoryProvider = repositoryProvider;
    this.searchHistoryDaoProvider = searchHistoryDaoProvider;
  }

  @Override
  public SearchViewModel get() {
    return newInstance(repositoryProvider.get(), searchHistoryDaoProvider.get());
  }

  public static SearchViewModel_Factory create(Provider<BookRepository> repositoryProvider,
      Provider<SearchHistoryDao> searchHistoryDaoProvider) {
    return new SearchViewModel_Factory(repositoryProvider, searchHistoryDaoProvider);
  }

  public static SearchViewModel newInstance(BookRepository repository,
      SearchHistoryDao searchHistoryDao) {
    return new SearchViewModel(repository, searchHistoryDao);
  }
}
