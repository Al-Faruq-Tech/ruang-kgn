package com.ujereading.app.di;

import com.ujereading.app.data.local.AppDatabase;
import com.ujereading.app.data.local.ChapterDao;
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
public final class AppModule_ProvideChapterDaoFactory implements Factory<ChapterDao> {
  private final Provider<AppDatabase> databaseProvider;

  public AppModule_ProvideChapterDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public ChapterDao get() {
    return provideChapterDao(databaseProvider.get());
  }

  public static AppModule_ProvideChapterDaoFactory create(Provider<AppDatabase> databaseProvider) {
    return new AppModule_ProvideChapterDaoFactory(databaseProvider);
  }

  public static ChapterDao provideChapterDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideChapterDao(database));
  }
}
