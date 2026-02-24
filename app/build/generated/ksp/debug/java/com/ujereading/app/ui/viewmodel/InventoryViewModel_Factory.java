package com.ujereading.app.ui.viewmodel;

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
public final class InventoryViewModel_Factory implements Factory<InventoryViewModel> {
  private final Provider<UserRepository> userRepositoryProvider;

  public InventoryViewModel_Factory(Provider<UserRepository> userRepositoryProvider) {
    this.userRepositoryProvider = userRepositoryProvider;
  }

  @Override
  public InventoryViewModel get() {
    return newInstance(userRepositoryProvider.get());
  }

  public static InventoryViewModel_Factory create(Provider<UserRepository> userRepositoryProvider) {
    return new InventoryViewModel_Factory(userRepositoryProvider);
  }

  public static InventoryViewModel newInstance(UserRepository userRepository) {
    return new InventoryViewModel(userRepository);
  }
}
