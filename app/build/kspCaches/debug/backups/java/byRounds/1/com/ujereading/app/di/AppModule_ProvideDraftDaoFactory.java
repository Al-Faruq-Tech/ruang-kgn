package com.ujereading.app.di;

import com.ujereading.app.data.local.AppDatabase;
import com.ujereading.app.data.local.DraftDao;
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
public final class AppModule_ProvideDraftDaoFactory implements Factory<DraftDao> {
  private final Provider<AppDatabase> databaseProvider;

  public AppModule_ProvideDraftDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public DraftDao get() {
    return provideDraftDao(databaseProvider.get());
  }

  public static AppModule_ProvideDraftDaoFactory create(Provider<AppDatabase> databaseProvider) {
    return new AppModule_ProvideDraftDaoFactory(databaseProvider);
  }

  public static DraftDao provideDraftDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideDraftDao(database));
  }
}
