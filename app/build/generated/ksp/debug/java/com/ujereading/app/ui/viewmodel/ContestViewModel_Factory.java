package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.repository.ContestRepository;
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
public final class ContestViewModel_Factory implements Factory<ContestViewModel> {
  private final Provider<ContestRepository> contestRepositoryProvider;

  public ContestViewModel_Factory(Provider<ContestRepository> contestRepositoryProvider) {
    this.contestRepositoryProvider = contestRepositoryProvider;
  }

  @Override
  public ContestViewModel get() {
    return newInstance(contestRepositoryProvider.get());
  }

  public static ContestViewModel_Factory create(
      Provider<ContestRepository> contestRepositoryProvider) {
    return new ContestViewModel_Factory(contestRepositoryProvider);
  }

  public static ContestViewModel newInstance(ContestRepository contestRepository) {
    return new ContestViewModel(contestRepository);
  }
}
