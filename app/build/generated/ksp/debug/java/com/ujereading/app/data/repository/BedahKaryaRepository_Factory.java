package com.ujereading.app.data.repository;

import com.ujereading.app.data.network.BedahKaryaService;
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
public final class BedahKaryaRepository_Factory implements Factory<BedahKaryaRepository> {
  private final Provider<BedahKaryaService> apiServiceProvider;

  public BedahKaryaRepository_Factory(Provider<BedahKaryaService> apiServiceProvider) {
    this.apiServiceProvider = apiServiceProvider;
  }

  @Override
  public BedahKaryaRepository get() {
    return newInstance(apiServiceProvider.get());
  }

  public static BedahKaryaRepository_Factory create(
      Provider<BedahKaryaService> apiServiceProvider) {
    return new BedahKaryaRepository_Factory(apiServiceProvider);
  }

  public static BedahKaryaRepository newInstance(BedahKaryaService apiService) {
    return new BedahKaryaRepository(apiService);
  }
}
