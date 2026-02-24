package com.ujereading.app.data.billing;

import android.content.Context;
import com.ujereading.app.data.network.ShopService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class BillingManager_Factory implements Factory<BillingManager> {
  private final Provider<Context> contextProvider;

  private final Provider<ShopService> shopServiceProvider;

  public BillingManager_Factory(Provider<Context> contextProvider,
      Provider<ShopService> shopServiceProvider) {
    this.contextProvider = contextProvider;
    this.shopServiceProvider = shopServiceProvider;
  }

  @Override
  public BillingManager get() {
    return newInstance(contextProvider.get(), shopServiceProvider.get());
  }

  public static BillingManager_Factory create(Provider<Context> contextProvider,
      Provider<ShopService> shopServiceProvider) {
    return new BillingManager_Factory(contextProvider, shopServiceProvider);
  }

  public static BillingManager newInstance(Context context, ShopService shopService) {
    return new BillingManager(context, shopService);
  }
}
