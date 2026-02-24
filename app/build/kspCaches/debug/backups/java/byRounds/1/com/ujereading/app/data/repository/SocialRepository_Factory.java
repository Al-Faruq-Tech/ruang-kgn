package com.ujereading.app.data.repository;

import com.ujereading.app.data.network.SocialService;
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
public final class SocialRepository_Factory implements Factory<SocialRepository> {
  private final Provider<SocialService> socialServiceProvider;

  public SocialRepository_Factory(Provider<SocialService> socialServiceProvider) {
    this.socialServiceProvider = socialServiceProvider;
  }

  @Override
  public SocialRepository get() {
    return newInstance(socialServiceProvider.get());
  }

  public static SocialRepository_Factory create(Provider<SocialService> socialServiceProvider) {
    return new SocialRepository_Factory(socialServiceProvider);
  }

  public static SocialRepository newInstance(SocialService socialService) {
    return new SocialRepository(socialService);
  }
}
