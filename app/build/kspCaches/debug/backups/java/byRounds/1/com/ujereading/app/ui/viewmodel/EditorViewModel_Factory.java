package com.ujereading.app.ui.viewmodel;

import androidx.lifecycle.SavedStateHandle;
import com.ujereading.app.data.local.DraftDao;
import com.ujereading.app.data.local.UserPreferences;
import com.ujereading.app.data.network.ContentService;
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
public final class EditorViewModel_Factory implements Factory<EditorViewModel> {
  private final Provider<DraftDao> draftDaoProvider;

  private final Provider<CreatorService> creatorServiceProvider;

  private final Provider<ContentService> contentServiceProvider;

  private final Provider<UserPreferences> userPreferencesProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public EditorViewModel_Factory(Provider<DraftDao> draftDaoProvider,
      Provider<CreatorService> creatorServiceProvider,
      Provider<ContentService> contentServiceProvider,
      Provider<UserPreferences> userPreferencesProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.draftDaoProvider = draftDaoProvider;
    this.creatorServiceProvider = creatorServiceProvider;
    this.contentServiceProvider = contentServiceProvider;
    this.userPreferencesProvider = userPreferencesProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public EditorViewModel get() {
    return newInstance(draftDaoProvider.get(), creatorServiceProvider.get(), contentServiceProvider.get(), userPreferencesProvider.get(), savedStateHandleProvider.get());
  }

  public static EditorViewModel_Factory create(Provider<DraftDao> draftDaoProvider,
      Provider<CreatorService> creatorServiceProvider,
      Provider<ContentService> contentServiceProvider,
      Provider<UserPreferences> userPreferencesProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new EditorViewModel_Factory(draftDaoProvider, creatorServiceProvider, contentServiceProvider, userPreferencesProvider, savedStateHandleProvider);
  }

  public static EditorViewModel newInstance(DraftDao draftDao, CreatorService creatorService,
      ContentService contentService, UserPreferences userPreferences,
      SavedStateHandle savedStateHandle) {
    return new EditorViewModel(draftDao, creatorService, contentService, userPreferences, savedStateHandle);
  }
}
