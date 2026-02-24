package com.ujereading.app.data.repository;

import com.ujereading.app.data.local.NotificationDao;
import com.ujereading.app.data.network.NotificationService;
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
public final class NotificationRepository_Factory implements Factory<NotificationRepository> {
  private final Provider<NotificationDao> notificationDaoProvider;

  private final Provider<NotificationService> notificationServiceProvider;

  public NotificationRepository_Factory(Provider<NotificationDao> notificationDaoProvider,
      Provider<NotificationService> notificationServiceProvider) {
    this.notificationDaoProvider = notificationDaoProvider;
    this.notificationServiceProvider = notificationServiceProvider;
  }

  @Override
  public NotificationRepository get() {
    return newInstance(notificationDaoProvider.get(), notificationServiceProvider.get());
  }

  public static NotificationRepository_Factory create(
      Provider<NotificationDao> notificationDaoProvider,
      Provider<NotificationService> notificationServiceProvider) {
    return new NotificationRepository_Factory(notificationDaoProvider, notificationServiceProvider);
  }

  public static NotificationRepository newInstance(NotificationDao notificationDao,
      NotificationService notificationService) {
    return new NotificationRepository(notificationDao, notificationService);
  }
}
