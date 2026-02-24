package com.ujereading.app.ui.viewmodel;

import androidx.lifecycle.SavedStateHandle;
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
public final class WritePartViewModel_Factory implements Factory<WritePartViewModel> {
  private final Provider<CreatorService> creatorServiceProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public WritePartViewModel_Factory(Provider<CreatorService> creatorServiceProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.creatorServiceProvider = creatorServiceProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public WritePartViewModel get() {
    return newInstance(creatorServiceProvider.get(), savedStateHandleProvider.get());
  }

  public static WritePartViewModel_Factory create(Provider<CreatorService> creatorServiceProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new WritePartViewModel_Factory(creatorServiceProvider, savedStateHandleProvider);
  }

  public static WritePartViewModel newInstance(CreatorService creatorService,
      SavedStateHandle savedStateHandle) {
    return new WritePartViewModel(creatorService, savedStateHandle);
  }
}
