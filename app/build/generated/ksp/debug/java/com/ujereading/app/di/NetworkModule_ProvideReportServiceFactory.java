package com.ujereading.app.di;

import com.ujereading.app.data.network.ReportService;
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
public final class NetworkModule_ProvideReportServiceFactory implements Factory<ReportService> {
  private final Provider<Retrofit> retrofitProvider;

  public NetworkModule_ProvideReportServiceFactory(Provider<Retrofit> retrofitProvider) {
    this.retrofitProvider = retrofitProvider;
  }

  @Override
  public ReportService get() {
    return provideReportService(retrofitProvider.get());
  }

  public static NetworkModule_ProvideReportServiceFactory create(
      Provider<Retrofit> retrofitProvider) {
    return new NetworkModule_ProvideReportServiceFactory(retrofitProvider);
  }

  public static ReportService provideReportService(Retrofit retrofit) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideReportService(retrofit));
  }
}
