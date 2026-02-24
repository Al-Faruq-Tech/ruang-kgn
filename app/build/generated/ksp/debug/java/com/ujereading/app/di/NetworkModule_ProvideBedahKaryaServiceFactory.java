package com.ujereading.app.di;

import com.ujereading.app.data.network.BedahKaryaService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import retrofit2.Retrofit;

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
public final class NetworkModule_ProvideBedahKaryaServiceFactory implements Factory<BedahKaryaService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideBedahKaryaServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public BedahKaryaService get() {
    return provideBedahKaryaService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideBedahKaryaServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideBedahKaryaServiceFactory(retrofitProvider);
  }

  public static BedahKaryaService provideBedahKaryaService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideBedahKaryaService(retrofit));
  }
}
