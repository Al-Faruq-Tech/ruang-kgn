package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.network.UserService;
import com.ujereading.app.data.repository.BedahKaryaRepository;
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
public final class BedahKaryaViewModel_Factory implements Factory<BedahKaryaViewModel> {
  private final Provider<BedahKaryaRepository> repositoryProvider;

  private final Provider<UserService> userServiceProvider;

  public BedahKaryaViewModel_Factory(Provider<BedahKaryaRepository> repositoryProvider,
      Provider<UserService> userServiceProvider) {
    this.repositoryProvider = repositoryProvider;
    this.userServiceProvider = userServiceProvider;
  }

  @Override
  public BedahKaryaViewModel get() {
    return newInstance(repositoryProvider.get(), userServiceProvider.get());
  }

  public static BedahKaryaViewModel_Factory create(
      Provider<BedahKaryaRepository> repositoryProvider,
      Provider<UserService> userServiceProvider) {
    return new BedahKaryaViewModel_Factory(repositoryProvider, userServiceProvider);
  }

  public static BedahKaryaViewModel newInstance(BedahKaryaRepository repository,
      UserService userService) {
    return new BedahKaryaViewModel(repository, userService);
  }
}
