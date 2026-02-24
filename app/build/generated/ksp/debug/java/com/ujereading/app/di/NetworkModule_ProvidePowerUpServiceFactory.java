package com.ujereading.app.di;

import com.ujereading.app.data.network.PowerUpService;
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
public final class NetworkModule_ProvidePowerUpServiceFactory implements Factory<PowerUpService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvidePowerUpServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public PowerUpService get() {
    return providePowerUpService(retrofitProvider.get());
  }

  public static NetworkModule_ProvidePowerUpServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvidePowerUpServiceFactory(retrofitProvider);
  }

  public static PowerUpService providePowerUpService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.providePowerUpService(retrofit));
  }
}
