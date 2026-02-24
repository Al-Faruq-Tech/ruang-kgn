package com.ujereading.app.di;

import com.ujereading.app.data.local.AppDatabase;
import com.ujereading.app.data.local.QuestDao;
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
public final class AppModule_ProvideQuestDaoFactory implements Factory<QuestDao> {
  private final Provider<AppDatabase> databaseProvider;

  public AppModule_ProvideQuestDaoFactory(Provider<AppDatabase> databaseProvider) {
    this.databaseProvider = databaseProvider;
  }

  @Override
  public QuestDao get() {
    return provideQuestDao(databaseProvider.get());
  }

  public static AppModule_ProvideQuestDaoFactory create(Provider<AppDatabase> databaseProvider) {
    return new AppModule_ProvideQuestDaoFactory(databaseProvider);
  }

  public static QuestDao provideQuestDao(AppDatabase database) {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideQuestDao(database));
  }
}
