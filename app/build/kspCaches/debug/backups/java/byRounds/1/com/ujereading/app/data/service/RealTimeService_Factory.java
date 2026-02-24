package com.ujereading.app.data.service;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class RealTimeService_Factory implements Factory<RealTimeService> {
  @Override
  public RealTimeService get() {
    return newInstance();
  }

  public static RealTimeService_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static RealTimeService newInstance() {
    return new RealTimeService();
  }

  private static final class InstanceHolder {
    private static final RealTimeService_Factory INSTANCE = new RealTimeService_Factory();
  }
}
