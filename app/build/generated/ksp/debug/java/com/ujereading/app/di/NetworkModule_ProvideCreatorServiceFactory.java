package com.ujereading.app.di;

import com.ujereading.app.data.network.CreatorService;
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
public final class NetworkModule_ProvideCreatorServiceFactory implements Factory<CreatorService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideCreatorServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public CreatorService get() {
    return provideCreatorService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideCreatorServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideCreatorServiceFactory(retrofitProvider);
  }

  public static CreatorService provideCreatorService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideCreatorService(retrofit));
  }
}
