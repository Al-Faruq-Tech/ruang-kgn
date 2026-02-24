package com.ujereading.app.data.repository;

import com.ujereading.app.data.local.ReadingProgressDao;
import com.ujereading.app.data.local.UserDao;
import com.ujereading.app.data.network.UserService;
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
public final class UserRepository_Factory implements Factory<UserRepository> {
  private final Provider<UserDao> userDaoProvider;

  private final Provider<ReadingProgressDao> readingProgressDaoProvider;

  private final Provider<UserService> userServiceProvider;

  public UserRepository_Factory(Provider<UserDao> userDaoProvider,
      Provider<ReadingProgressDao> readingProgressDaoProvider,
      Provider<UserService> userServiceProvider) {
    this.userDaoProvider = userDaoProvider;
    this.readingProgressDaoProvider = readingProgressDaoProvider;
    this.userServiceProvider = userServiceProvider;
  }

  @Override
  public UserRepository get() {
    return newInstance(userDaoProvider.get(), readingProgressDaoProvider.get(), userServiceProvider.get());
  }

  public static UserRepository_Factory create(Provider<UserDao> userDaoProvider,
      Provider<ReadingProgressDao> readingProgressDaoProvider,
      Provider<UserService> userServiceProvider) {
    return new UserRepository_Factory(userDaoProvider, readingProgressDaoProvider, userServiceProvider);
  }

  public static UserRepository newInstance(UserDao userDao, ReadingProgressDao readingProgressDao,
      UserService userService) {
    return new UserRepository(userDao, readingProgressDao, userService);
  }
}
