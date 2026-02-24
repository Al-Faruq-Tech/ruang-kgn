package com.ujereading.app.ui.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.billing.BillingManager
import com.ujereading.app.data.billing.PurchaseEvent
import com.ujereading.app.data.model.CoinPackage
import com.ujereading.app.data.model.Reward
import com.ujereading.app.data.model.Transaction
import com.ujereading.app.data.network.ShopService
// QuotaPackage import removed
import com.ujereading.app.data.network.UserService
import com.ujereading.app.data.network.PowerUpService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val billingManager: BillingManager,
    private val shopService: ShopService,
    private val userService: UserService,
    private val powerUpService: PowerUpService
) : ViewModel() {
    private val _uiState = MutableStateFlow<ShopUiState>(ShopUiState.Loading)
    val uiState: StateFlow<ShopUiState> = _uiState

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    // Success events for animations
    private val _successEvent = MutableSharedFlow<ShopSuccessEvent>()
    val successEvent = _successEvent.asSharedFlow()

    // Billing integration
    val billingConnectionState = billingManager.connectionState
    val playStoreProducts = billingManager.productDetails

    init {
        loadShopData()
        initBilling()
    }

    private fun initBilling() {
        billingManager.startConnection()

        // Observe purchase events
        viewModelScope.launch {
            billingManager.purchaseEvent.collect { event ->
                when (event) {
                    is PurchaseEvent.Success -> {
                        _successEvent.emit(ShopSuccessEvent.CoinsPurchased(event.coinsGranted))
                        loadShopData() // Refresh to update balance
                    }
                    is PurchaseEvent.Error -> {
                        _snackbarEvent.emit("Gagal: ${event.message}")
                    }
                    is PurchaseEvent.Cancelled -> {
                        _snackbarEvent.emit("Pembelian dibatalkan")
                    }
                }
            }
        }
    }

    fun loadShopData(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) _isRefreshing.value = true else _uiState.value = ShopUiState.Loading
            try {
                // Fetch all data in parallel
                val packagesDef = async { shopService.getCoinPackages() }
                val rewardsDef = async { shopService.getRewards() }
                val txDef = async { 
                    try { shopService.getTransactionHistory() }
                    catch (_: Exception) { null }
                }
                val userDef = async { userService.getCurrentUser() }
                val powerUpsDef = async {
                    try { powerUpService.getUserPowerUps() }
                    catch (_: Exception) { null }
                }
                val catalogDef = async {
                    try { powerUpService.getAllPowerUps() }
                    catch (_: Exception) { null }
                }
                // Quota packages fetch removed

                val pkgResp = packagesDef.await()
                val rewResp = rewardsDef.await()
                val txResp = txDef.await()
                val userResp = userDef.await()
                val powerUpsResp = powerUpsDef.await()
                val catalogResp = catalogDef.await()
                // quotaPackagesResp removed

                // Get user data for balances
                val userData = if (userResp.isSuccessful) userResp.body()?.data else null
                val userPowerUpsData = if (powerUpsResp?.isSuccessful == true) powerUpsResp.body() else null
                val activePowerUps = userPowerUpsData?.active ?: emptyList()
                val ownedPowerUps = userPowerUpsData?.owned ?: emptyList()
                
                val availablePowerUps = if (catalogResp?.isSuccessful == true) {
                    catalogResp.body() ?: emptyList()
                } else emptyList()

                if (pkgResp.isSuccessful && rewResp.isSuccessful) {
                    _uiState.value = ShopUiState.Success(
                        packages = pkgResp.body() ?: emptyList(),
                        rewards = rewResp.body() ?: emptyList(),
                        transactions = txResp?.body() ?: emptyList(),
                        coinBalance = userData?.coinBalance ?: 0,
                        // borrowQuota removed
                        // quotaPackages removed
                        activePowerUps = activePowerUps,
                        availablePowerUps = availablePowerUps,
                        ownedPowerUps = ownedPowerUps
                    )

                } else {
                    _uiState.value = ShopUiState.Error("Gagal memuat data toko")
                }
            } catch (e: Exception) {
                _uiState.value = ShopUiState.Error(e.message ?: "Tidak dapat terhubung ke server")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun redeemReward(reward: Reward) {
        viewModelScope.launch {
            try {
                // Use injected shopService
                val response = shopService.redeemReward(reward.id)
                if (response.isSuccessful) {
                    _successEvent.emit(ShopSuccessEvent.RewardRedeemed(reward.title))
                    loadShopData() // Reload to update balance and transactions
                } else {
                    _snackbarEvent.emit("Gagal menukar reward")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Error: ${e.message}")
            }
        }
    }

    // purchaseQuota function removed

    /**
     * Purchase coin package using Google Play Billing
     * 
     * @param activity The activity to launch purchase flow from
     * @param productId The Play Store product ID (e.g., "coin_pack_50")
     */
    fun purchaseCoinPackage(activity: Activity, productId: String) {
        val productDetails = playStoreProducts.value.find { it.productId == productId }
        
        if (productDetails != null) {
            billingManager.launchPurchaseFlow(activity, productDetails)
        } else {
            viewModelScope.launch {
                _snackbarEvent.emit("Produk tidak tersedia. Coba refresh halaman.")
            }
        }
    }

    /**
     * Get formatted price for a product ID
     */
    fun getFormattedPrice(productId: String): String? {
        return billingManager.getFormattedPrice(productId)
    }

    /**
     * Map API package to Play Store product ID
     */
    fun getPlayStoreProductId(pkg: CoinPackage): String {
        // Map based on coin amount 
        return when {
            pkg.coinAmount <= 50 -> BillingManager.COIN_PACK_SMALL
            pkg.coinAmount <= 150 -> BillingManager.COIN_PACK_MEDIUM
            pkg.coinAmount <= 500 -> BillingManager.COIN_PACK_LARGE
            else -> BillingManager.COIN_PACK_MEGA
        }
    }

    /**
     * Purchase a power-up
     */
    fun purchasePowerUp(powerUpId: String) {
        viewModelScope.launch {
            try {
                val response = powerUpService.purchasePowerUp(powerUpId)
                if (response.isSuccessful) {
                    _snackbarEvent.emit(response.body()?.message ?: "Power-up dibeli!")
                    loadShopData() // Reload to update balance
                } else {
                    _snackbarEvent.emit("Gagal membeli power-up")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Error: ${e.message}")
            }
        }
    }

    /**
     * Activate a power-up
     */
    fun activatePowerUp(powerUpId: String) {
        viewModelScope.launch {
            try {
                val response = powerUpService.activatePowerUp(powerUpId)
                if (response.isSuccessful) {
                    _snackbarEvent.emit(response.body()?.message ?: "Power-up diaktifkan!")
                    loadShopData() // Reload to update active power-ups
                } else {
                    _snackbarEvent.emit("Gagal mengaktifkan power-up")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Error: ${e.message}")
            }
        }
    }


    /**
     * Donate points to a cause (Giving Feature)
     */
    fun donatePoints(amount: Int) {
        viewModelScope.launch {
            try {
                // TODO: Replace with actual API call when backend is ready
                // For now, simulate a successful donation transaction
                // val response = shopService.donatePoints(amount)
                
                // Simulate network delay
                kotlinx.coroutines.delay(1000)
                
                // Emit success event (mocked)
                _successEvent.emit(ShopSuccessEvent.RewardRedeemed("Wakaf Literasi (Donasi $amount Biji Kopi)"))
                _snackbarEvent.emit("Terima kasih atas donasi Anda! Barokallah.")
                
                // Ideally should reload data, but balance won't change without backend
                // loadShopData() 
            } catch (e: Exception) {
                _snackbarEvent.emit("Gagal melakukan donasi: ${e.message}")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.endConnection()
    }
}

sealed class ShopUiState {
    object Loading : ShopUiState()
    data class Success(
        val packages: List<CoinPackage>,
        val rewards: List<Reward>,
        val transactions: List<Transaction>,
        val coinBalance: Int,
        // borrowQuota removed
        // quotaPackages removed
        val activePowerUps: List<com.ujereading.app.data.model.ActivePowerUp> = emptyList(),
        val availablePowerUps: List<com.ujereading.app.data.model.PowerUp> = emptyList(),
        val ownedPowerUps: List<com.ujereading.app.data.model.OwnedPowerUp> = emptyList()
    ) : ShopUiState()
    data class Error(val message: String) : ShopUiState()
}

sealed class ShopSuccessEvent {
    data class RewardRedeemed(val rewardTitle: String) : ShopSuccessEvent()
    // QuotaPurchased removed
    data class CoinsPurchased(val amount: Int) : ShopSuccessEvent()
}

