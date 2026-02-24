package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.network.ContentService;
import com.ujereading.app.data.network.QueueService;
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
public final class LibraryViewModel_Factory implements Factory<LibraryViewModel> {
  private final Provider<ContentService> contentServiceProvider;

  private final Provider<QueueService> queueServiceProvider;

  public LibraryViewModel_Factory(Provider<ContentService> contentServiceProvider,
      Provider<QueueService> queueServiceProvider) {
    this.contentServiceProvider = contentServiceProvider;
    this.queueServiceProvider = queueServiceProvider;
  }

  @Override
  public LibraryViewModel get() {
    return newInstance(contentServiceProvider.get(), queueServiceProvider.get());
  }

  public static LibraryViewModel_Factory create(Provider<ContentService> contentServiceProvider,
      Provider<QueueService> queueServiceProvider) {
    return new LibraryViewModel_Factory(contentServiceProvider, queueServiceProvider);
  }

  public static LibraryViewModel newInstance(ContentService contentService,
      QueueService queueService) {
    return new LibraryViewModel(contentService, queueService);
  }
}
