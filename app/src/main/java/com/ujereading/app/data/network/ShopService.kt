package com.ujereading.app.data.network

import com.google.gson.annotations.SerializedName
import com.ujereading.app.data.billing.PurchaseVerificationRequest
import com.ujereading.app.data.billing.PurchaseVerificationResponse
import com.ujereading.app.data.model.CoinPackage
// PurchaseQuotaRequest import removed
// PurchaseQuotaResponse import removed
import com.ujereading.app.data.model.Reward
import com.ujereading.app.data.model.Transaction
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ShopService {
    @GET("v1/shop/packages")
    suspend fun getCoinPackages(): Response<List<CoinPackage>>

    @GET("v1/shop/rewards")
    suspend fun getRewards(): Response<List<Reward>>

    @POST("v1/shop/redeem/{rewardId}")
    suspend fun redeemReward(@Path("rewardId") rewardId: String): Response<Transaction>
    
    // purchaseQuota removed
    
    @GET("v1/transactions")
    suspend fun getTransactionHistory(): Response<List<Transaction>>

    @POST("v1/shop/verify-purchase")
    suspend fun verifyPurchase(@Body request: PurchaseVerificationRequest): Response<PurchaseVerificationResponse>
    
    // Quota endpoints removed
    // Quota data classes removed

}
