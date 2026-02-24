package com.ujereading.app.di;

import com.ujereading.app.data.network.ShopService;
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
public final class NetworkModule_ProvideShopServiceFactory implements Factory<ShopService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideShopServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public ShopService get() {
    return provideShopService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideShopServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideShopServiceFactory(retrofitProvider);
  }

  public static ShopService provideShopService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideShopService(retrofit));
  }
}
