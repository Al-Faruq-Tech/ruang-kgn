package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.repository.BookRepository;
import com.ujereading.app.data.repository.SocialRepository;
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
public final class ExploreViewModel_Factory implements Factory<ExploreViewModel> {
  private final Provider<BookRepository> repositoryProvider;

  private final Provider<SocialRepository> socialRepositoryProvider;

  public ExploreViewModel_Factory(Provider<BookRepository> repositoryProvider,
      Provider<SocialRepository> socialRepositoryProvider) {
    this.repositoryProvider = repositoryProvider;
    this.socialRepositoryProvider = socialRepositoryProvider;
  }

  @Override
  public ExploreViewModel get() {
    return newInstance(repositoryProvider.get(), socialRepositoryProvider.get());
  }

  public static ExploreViewModel_Factory create(Provider<BookRepository> repositoryProvider,
      Provider<SocialRepository> socialRepositoryProvider) {
    return new ExploreViewModel_Factory(repositoryProvider, socialRepositoryProvider);
  }

  public static ExploreViewModel newInstance(BookRepository repository,
      SocialRepository socialRepository) {
    return new ExploreViewModel(repository, socialRepository);
  }
}
