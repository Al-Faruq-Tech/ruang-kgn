package com.ujereading.app.service;

import com.ujereading.app.data.network.UserService;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class MyFirebaseMessagingService_MembersInjector implements MembersInjector<MyFirebaseMessagingService> {
  private final Provider<UserService> userServiceProvider;

  public MyFirebaseMessagingService_MembersInjector(Provider<UserService> userServiceProvider) {
    this.userServiceProvider = userServiceProvider;
  }

  public static MembersInjector<MyFirebaseMessagingService> create(
      Provider<UserService> userServiceProvider) {
    return new MyFirebaseMessagingService_MembersInjector(userServiceProvider);
  }

  @Override
  public void injectMembers(MyFirebaseMessagingService instance) {
    injectUserService(instance, userServiceProvider.get());
  }

  @InjectedFieldSignature("com.ujereading.app.service.MyFirebaseMessagingService.userService")
  public static void injectUserService(MyFirebaseMessagingService instance,
      UserService userService) {
    instance.userService = userService;
  }
}
