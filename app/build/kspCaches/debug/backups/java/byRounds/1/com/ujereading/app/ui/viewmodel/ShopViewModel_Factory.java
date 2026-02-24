package com.ujereading.app.ui.viewmodel;

import com.ujereading.app.data.billing.BillingManager;
import com.ujereading.app.data.network.PowerUpService;
import com.ujereading.app.data.network.ShopService;
import com.ujereading.app.data.network.UserService;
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
public final class ShopViewModel_Factory implements Factory<ShopViewModel> {
  private final Provider<BillingManager> billingManagerProvider;

  private final Provider<ShopService> shopServiceProvider;

  private final Provider<UserService> userServiceProvider;

  private final Provider<PowerUpService> powerUpServiceProvider;

  public ShopViewModel_Factory(Provider<BillingManager> billingManagerProvider,
      Provider<ShopService> shopServiceProvider, Provider<UserService> userServiceProvider,
      Provider<PowerUpService> powerUpServiceProvider) {
    this.billingManagerProvider = billingManagerProvider;
    this.shopServiceProvider = shopServiceProvider;
    this.userServiceProvider = userServiceProvider;
    this.powerUpServiceProvider = powerUpServiceProvider;
  }

  @Override
  public ShopViewModel get() {
    return newInstance(billingManagerProvider.get(), shopServiceProvider.get(), userServiceProvider.get(), powerUpServiceProvider.get());
  }

  public static ShopViewModel_Factory create(Provider<BillingManager> billingManagerProvider,
      Provider<ShopService> shopServiceProvider, Provider<UserService> userServiceProvider,
      Provider<PowerUpService> powerUpServiceProvider) {
    return new ShopViewModel_Factory(billingManagerProvider, shopServiceProvider, userServiceProvider, powerUpServiceProvider);
  }

  public static ShopViewModel newInstance(BillingManager billingManager, ShopService shopService,
      UserService userService, PowerUpService powerUpService) {
    return new ShopViewModel(billingManager, shopService, userService, powerUpService);
  }
}
