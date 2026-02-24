package com.ujereading.app.di;

import com.ujereading.app.data.network.QuestService;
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
public final class NetworkModule_ProvideQuestServiceFactory implements Factory<QuestService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideQuestServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public QuestService get() {
    return provideQuestService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideQuestServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideQuestServiceFactory(retrofitProvider);
  }

  public static QuestService provideQuestService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideQuestService(retrofit));
  }
}
