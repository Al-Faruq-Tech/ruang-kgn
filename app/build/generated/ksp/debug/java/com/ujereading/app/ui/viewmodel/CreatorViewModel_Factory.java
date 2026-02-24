package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.local.DraftDao;
import com.ujereading.app.data.local.UserPreferences;
import com.ujereading.app.data.network.CreatorService;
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
public final class CreatorViewModel_Factory implements Factory<CreatorViewModel> {
  private final Provider<CreatorService> creatorServiceProvider;

  private final Provider<DraftDao> draftDaoProvider;

  private final Provider<UserPreferences> userPreferencesProvider;

  public CreatorViewModel_Factory(Provider<CreatorService> creatorServiceProvider,
      Provider<DraftDao> draftDaoProvider, Provider<UserPreferences> userPreferencesProvider) {
    this.creatorServiceProvider = creatorServiceProvider;
    this.draftDaoProvider = draftDaoProvider;
    this.userPreferencesProvider = userPreferencesProvider;
  }

  @Override
  public CreatorViewModel get() {
    return newInstance(creatorServiceProvider.get(), draftDaoProvider.get(), userPreferencesProvider.get());
  }

  public static CreatorViewModel_Factory create(Provider<CreatorService> creatorServiceProvider,
      Provider<DraftDao> draftDaoProvider, Provider<UserPreferences> userPreferencesProvider) {
    return new CreatorViewModel_Factory(creatorServiceProvider, draftDaoProvider, userPreferencesProvider);
  }

  public static CreatorViewModel newInstance(CreatorService creatorService, DraftDao draftDao,
      UserPreferences userPreferences) {
    return new CreatorViewModel(creatorService, draftDao, userPreferences);
  }
}
