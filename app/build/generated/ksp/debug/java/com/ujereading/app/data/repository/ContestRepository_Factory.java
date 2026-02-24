package com.ujereading.app.data.repository;

import com.ujereading.app.data.network.ContestService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class ContestRepository_Factory implements Factory<ContestRepository> {
  private final Provider<ContestService> contestServiceProvider;

  public ContestRepository_Factory(Provider<ContestService> contestServiceProvider) {
    this.contestServiceProvider = contestServiceProvider;
  }

  @Override
  public ContestRepository get() {
    return newInstance(contestServiceProvider.get());
  }

  public static ContestRepository_Factory create(Provider<ContestService> contestServiceProvider) {
    return new ContestRepository_Factory(contestServiceProvider);
  }

  public static ContestRepository newInstance(ContestService contestService) {
    return new ContestRepository(contestService);
  }
}
