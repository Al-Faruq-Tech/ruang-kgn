package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.repository.DiscussionRepository;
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
public final class DiscussionViewModel_Factory implements Factory<DiscussionViewModel> {
  private final Provider<DiscussionRepository> discussionRepositoryProvider;

  public DiscussionViewModel_Factory(Provider<DiscussionRepository> discussionRepositoryProvider) {
    this.discussionRepositoryProvider = discussionRepositoryProvider;
  }

  @Override
  public DiscussionViewModel get() {
    return newInstance(discussionRepositoryProvider.get());
  }

  public static DiscussionViewModel_Factory create(
      Provider<DiscussionRepository> discussionRepositoryProvider) {
    return new DiscussionViewModel_Factory(discussionRepositoryProvider);
  }

  public static DiscussionViewModel newInstance(DiscussionRepository discussionRepository) {
    return new DiscussionViewModel(discussionRepository);
  }
}
