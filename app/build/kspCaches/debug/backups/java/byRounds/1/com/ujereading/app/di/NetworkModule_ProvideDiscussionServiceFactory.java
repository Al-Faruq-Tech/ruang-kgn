package com.ujereading.app.di;

import com.ujereading.app.data.network.DiscussionService;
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
public final class NetworkModule_ProvideDiscussionServiceFactory implements Factory<DiscussionService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideDiscussionServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public DiscussionService get() {
    return provideDiscussionService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideDiscussionServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideDiscussionServiceFactory(retrofitProvider);
  }

  public static DiscussionService provideDiscussionService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideDiscussionService(retrofit));
  }
}
