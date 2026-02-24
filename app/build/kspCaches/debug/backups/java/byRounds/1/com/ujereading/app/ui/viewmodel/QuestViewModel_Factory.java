package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.repository.QuestRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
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
public final class QuestViewModel_Factory implements Factory<QuestViewModel> {
  private final Provider<QuestRepository> questRepositoryProvider;

  public QuestViewModel_Factory(Provider<QuestRepository> questRepositoryProvider) {
    this.questRepositoryProvider = questRepositoryProvider;
  }

  @Override
  public QuestViewModel get() {
    return newInstance(questRepositoryProvider.get());
  }

  public static QuestViewModel_Factory create(Provider<QuestRepository> questRepositoryProvider) {
    return new QuestViewModel_Factory(questRepositoryProvider);
  }

  public static QuestViewModel newInstance(QuestRepository questRepository) {
    return new QuestViewModel(questRepository);
  }
}
