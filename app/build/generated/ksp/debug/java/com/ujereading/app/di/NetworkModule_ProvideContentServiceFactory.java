package com.ujereading.app.di;

import com.ujereading.app.data.network.ContentService;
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
public final class NetworkModule_ProvideContentServiceFactory implements Factory<ContentService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideContentServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public ContentService get() {
    return provideContentService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideContentServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideContentServiceFactory(retrofitProvider);
  }

  public static ContentService provideContentService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideContentService(retrofit));
  }
}
