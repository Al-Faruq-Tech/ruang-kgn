package com.ujereading.app.di;

import com.ujereading.app.data.local.AppDatabase;
import com.ujereading.app.data.local.ReadingProgressDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class AppModule_ProvideReadingProgressDaoFactory implements Factory<ReadingProgressDao> {
  private final Provider<AppDatabase> databaseProvider;

  public AppModule_ProvideReadingProgressDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public ReadingProgressDao get() {
    return provideReadingProgressDao(databaseProvider.get());
  }

  public static AppModule_ProvideReadingProgressDaoFactory create(
      Provider<AppDatabase> databaseProvider) {
    return new AppModule_ProvideReadingProgressDaoFactory(databaseProvider);
  }

  public static ReadingProgressDao provideReadingProgressDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideReadingProgressDao(database));
  }
}
