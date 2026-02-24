package com.ujereading.app.data.repository;

import com.ujereading.app.data.local.AchievementDao;
import com.ujereading.app.data.local.QuestDao;
import com.ujereading.app.data.network.QuestService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class QuestRepository_Factory implements Factory<QuestRepository> {
  private final Provider<QuestDao> questDaoProvider;

  private final Provider<AchievementDao> achievementDaoProvider;

  private final Provider<QuestService> questServiceProvider;

  public QuestRepository_Factory(Provider<QuestDao> questDaoProvider,
      Provider<AchievementDao> achievementDaoProvider,
      Provider<QuestService> questServiceProvider) {
    this.questDaoProvider = questDaoProvider;
    this.achievementDaoProvider = achievementDaoProvider;
    this.questServiceProvider = questServiceProvider;
  }

  @Override
  public QuestRepository get() {
    return newInstance(questDaoProvider.get(), achievementDaoProvider.get(), questServiceProvider.get());
  }

  public static QuestRepository_Factory create(Provider<QuestDao> questDaoProvider,
      Provider<AchievementDao> achievementDaoProvider,
      Provider<QuestService> questServiceProvider) {
    return new QuestRepository_Factory(questDaoProvider, achievementDaoProvider, questServiceProvider);
  }

  public static QuestRepository newInstance(QuestDao questDao, AchievementDao achievementDao,
      QuestService questService) {
    return new QuestRepository(questDao, achievementDao, questService);
  }
}
