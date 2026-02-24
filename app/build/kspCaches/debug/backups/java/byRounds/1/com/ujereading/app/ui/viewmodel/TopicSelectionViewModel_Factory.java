package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.local.UserPreferences;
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
public final class TopicSelectionViewModel_Factory implements Factory<TopicSelectionViewModel> {
  private final Provider<UserPreferences> userPreferencesProvider;

  public TopicSelectionViewModel_Factory(Provider<UserPreferences> userPreferencesProvider) {
    this.userPreferencesProvider = userPreferencesProvider;
  }

  @Override
  public TopicSelectionViewModel get() {
    return newInstance(userPreferencesProvider.get());
  }

  public static TopicSelectionViewModel_Factory create(
      Provider<UserPreferences> userPreferencesProvider) {
    return new TopicSelectionViewModel_Factory(userPreferencesProvider);
  }

  public static TopicSelectionViewModel newInstance(UserPreferences userPreferences) {
    return new TopicSelectionViewModel(userPreferences);
  }
}
