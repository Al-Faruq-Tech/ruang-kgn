package com.ujereading.app.data.repository;

import com.ujereading.app.data.network.DiscussionService;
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
public final class DiscussionRepository_Factory implements Factory<DiscussionRepository> {
  private final Provider<DiscussionService> discussionServiceProvider;

  public DiscussionRepository_Factory(Provider<DiscussionService> discussionServiceProvider) {
    this.discussionServiceProvider = discussionServiceProvider;
  }

  @Override
  public DiscussionRepository get() {
    return newInstance(discussionServiceProvider.get());
  }

  public static DiscussionRepository_Factory create(
      Provider<DiscussionService> discussionServiceProvider) {
    return new DiscussionRepository_Factory(discussionServiceProvider);
  }

  public static DiscussionRepository newInstance(DiscussionService discussionService) {
    return new DiscussionRepository(discussionService);
  }
}
