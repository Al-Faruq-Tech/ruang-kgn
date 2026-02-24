package com.ujereading.app.di;

import com.ujereading.app.data.network.QueueService;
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
public final class NetworkModule_ProvideQueueServiceFactory implements Factory<QueueService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideQueueServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public QueueService get() {
    return provideQueueService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideQueueServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideQueueServiceFactory(retrofitProvider);
  }

  public static QueueService provideQueueService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideQueueService(retrofit));
  }
}
