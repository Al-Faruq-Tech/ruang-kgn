package com.ujereading.app.data.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.*
import com.ujereading.app.data.network.ShopService
import com.ujereading.app.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * BillingManager handles in-app purchases using Google Play Billing Library
 */
@Singleton
class BillingManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val shopService: ShopService
) {
    
    companion object {
        private const val TAG = "BillingManager"
        
        // Product IDs - should match Play Console configuration
        const val COIN_PACK_SMALL = "coin_pack_50"
        const val COIN_PACK_MEDIUM = "coin_pack_150"
        const val COIN_PACK_LARGE = "coin_pack_500"
        const val COIN_PACK_MEGA = "coin_pack_1500"
        
        val COIN_PRODUCT_IDS = listOf(
            COIN_PACK_SMALL,
            COIN_PACK_MEDIUM,
            COIN_PACK_LARGE,
            COIN_PACK_MEGA
        )
    }
    
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    // State flows
    private val _connectionState = MutableStateFlow(BillingConnectionState.DISCONNECTED)
    val connectionState = _connectionState.asStateFlow()
    
    private val _productDetails = MutableStateFlow<List<ProductDetails>>(emptyList())
    val productDetails = _productDetails.asStateFlow()
    
    private val _purchases = MutableStateFlow<List<Purchase>>(emptyList())
    val purchases = _purchases.asStateFlow()
    
    // Events
    private val _purchaseEvent = MutableSharedFlow<PurchaseEvent>()
    val purchaseEvent = _purchaseEvent.asSharedFlow()
    
    private val purchasesUpdatedListener = PurchasesUpdatedListener { billingResult, purchases ->
        scope.launch {
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    if (purchases != null) {
                        _purchases.value = purchases
                        // Process and acknowledge purchases
                        purchases.forEach { purchase ->
                            handlePurchase(purchase)
                        }
                    }
                }
                BillingClient.BillingResponseCode.USER_CANCELED -> {
                    _purchaseEvent.emit(PurchaseEvent.Cancelled)
                }
                else -> {
                    _purchaseEvent.emit(
                        PurchaseEvent.Error("Pembelian gagal: ${billingResult.debugMessage}")
                    )
                }
            }
        }
    }
    
    private val billingClient = BillingClient.newBuilder(context)
        .setListener(purchasesUpdatedListener)
        .enablePendingPurchases() // For Billing Library v6.x
        .build()
    
    /**
     * Start billing client connection
     */
    fun startConnection() {
        if (billingClient.isReady) {
            _connectionState.value = BillingConnectionState.CONNECTED
            return
        }
        
        _connectionState.value = BillingConnectionState.CONNECTING
        
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(billingResult: BillingResult) {
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _connectionState.value = BillingConnectionState.CONNECTED
                    Log.d(TAG, "Billing client connected")
                    
                    // Query products after connection
                    scope.launch {
                        queryProducts()
                        queryPurchases()
                    }
                } else {
                    _connectionState.value = BillingConnectionState.ERROR
                    Log.e(TAG, "Billing setup failed: ${billingResult.debugMessage}")
                }
            }
            
            override fun onBillingServiceDisconnected() {
                _connectionState.value = BillingConnectionState.DISCONNECTED
                Log.w(TAG, "Billing service disconnected")
                // Try to reconnect with exponential backoff in production
            }
        })
    }
    
    /**
     * Query available products from Play Store
     */
    suspend fun queryProducts() {
        if (!billingClient.isReady) {
            Log.w(TAG, "Billing client not ready for product query")
            return
        }
        
        val productList = COIN_PRODUCT_IDS.map { productId ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }
        
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(productList)
            .build()
        
        withContext(Dispatchers.IO) {
            billingClient.queryProductDetailsAsync(params) { billingResult, productDetailsList ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _productDetails.value = productDetailsList
                    Log.d(TAG, "Found ${productDetailsList.size} products")
                } else {
                    Log.e(TAG, "Product query failed: ${billingResult.debugMessage}")
                }
            }
        }
    }
    
    /**
     * Query existing purchases
     */
    suspend fun queryPurchases() {
        if (!billingClient.isReady) return
        
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        
        val result = billingClient.queryPurchasesAsync(params)
        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            _purchases.value = result.purchasesList
            
            // Process any unacknowledged purchases
            result.purchasesList.forEach { purchase ->
                if (!purchase.isAcknowledged) {
                    handlePurchase(purchase)
                }
            }
        }
    }
    
    /**
     * Launch purchase flow for a product
     */
    fun launchPurchaseFlow(activity: Activity, productDetails: ProductDetails) {
        val productDetailsParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(productDetails)
            .build()
        
        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productDetailsParams))
            .build()
        
        val result = billingClient.launchBillingFlow(activity, billingFlowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            scope.launch {
                _purchaseEvent.emit(
                    PurchaseEvent.Error("Gagal memulai pembelian: ${result.debugMessage}")
                )
            }
        }
    }
    
    /**
     * Handle a successful purchase - verify with server and acknowledge
     */
    private suspend fun handlePurchase(purchase: Purchase) {
        if (purchase.purchaseState != Purchase.PurchaseState.PURCHASED) {
            return
        }
        
        Log.d(TAG, "Processing purchase: ${purchase.products}")
        
        // Verify purchase on backend
        val verified = verifyPurchaseOnServer(purchase)
        
        if (verified) {
            // Acknowledge the purchase if not already
            if (!purchase.isAcknowledged) {
                val acknowledgePurchaseParams = AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchase.purchaseToken)
                    .build()
                
                val result = billingClient.acknowledgePurchase(acknowledgePurchaseParams)
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    Log.d(TAG, "Purchase acknowledged: ${purchase.products}")
                    
                    // Grant coins based on product
                    val coins = getCoinsForProduct(purchase.products.firstOrNull() ?: "")
                    _purchaseEvent.emit(PurchaseEvent.Success(coins))
                } else {
                    _purchaseEvent.emit(
                        PurchaseEvent.Error("Gagal konfirmasi: ${result.debugMessage}")
                    )
                }
            }
        } else {
            _purchaseEvent.emit(PurchaseEvent.Error("Verifikasi pembelian gagal"))
        }
    }
    
    /**
     * Verify purchase on backend server
     * IMPORTANT: In production, this should send the purchase token to your server
     * for verification with Google Play Developer API
     */
    private suspend fun verifyPurchaseOnServer(purchase: Purchase): Boolean {
        return try {
            // Send purchase data to backend for verification via injected ShopService
            val response = shopService.verifyPurchase(
                PurchaseVerificationRequest(
                    productId = purchase.products.firstOrNull() ?: "",
                    purchaseToken = purchase.purchaseToken,
                    orderId = purchase.orderId ?: ""
                )
            )
            
            if (response.isSuccessful && response.body() != null) {
                response.body()!!.verified
            } else {
                Log.w(TAG, "Verification request failed: ${response.code()}")
                // For development, return true to allow testing
                // In production, this should return false
                com.ujereading.app.BuildConfig.DEBUG
            }
        } catch (e: Exception) {
            Log.e(TAG, "Verification error", e)
            // For development, return true to allow testing
            com.ujereading.app.BuildConfig.DEBUG
        }
    }
    
    /**
     * Get coin amount for product ID
     */
    private fun getCoinsForProduct(productId: String): Int {
        return when (productId) {
            COIN_PACK_SMALL -> 50
            COIN_PACK_MEDIUM -> 150
            COIN_PACK_LARGE -> 500
            COIN_PACK_MEGA -> 1500
            else -> 0
        }
    }
    
    /**
     * Get formatted price for display
     */
    fun getFormattedPrice(productId: String): String? {
        return productDetails.value
            .find { it.productId == productId }
            ?.oneTimePurchaseOfferDetails
            ?.formattedPrice
    }
    
    /**
     * End billing connection
     */
    fun endConnection() {
        billingClient.endConnection()
        _connectionState.value = BillingConnectionState.DISCONNECTED
    }
}

enum class BillingConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

sealed class PurchaseEvent {
    data class Success(val coinsGranted: Int) : PurchaseEvent()
    data class Error(val message: String) : PurchaseEvent()
    object Cancelled : PurchaseEvent()
}

// Request model for purchase verification
data class PurchaseVerificationRequest(
    val productId: String,
    val purchaseToken: String,
    val orderId: String
)

// Response model for purchase verification
data class PurchaseVerificationResponse(
    val verified: Boolean,
    val coinsGranted: Int = 0,
    val message: String = ""
)
