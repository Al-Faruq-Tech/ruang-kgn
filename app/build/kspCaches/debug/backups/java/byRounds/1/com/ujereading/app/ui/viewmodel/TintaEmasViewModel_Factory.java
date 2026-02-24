package com.ujereading.app.ui.viewmodel;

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
public final class TintaEmasViewModel_Factory implements Factory<TintaEmasViewModel> {
  private final Provider<BedahKaryaRepository> repositoryProvider;

  public TintaEmasViewModel_Factory(Provider<BedahKaryaRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public TintaEmasViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static TintaEmasViewModel_Factory create(
      Provider<BedahKaryaRepository> repositoryProvider) {
    return new TintaEmasViewModel_Factory(repositoryProvider);
  }

  public static TintaEmasViewModel newInstance(BedahKaryaRepository repository) {
    return new TintaEmasViewModel(repository);
  }
}
