package com.ujereading.app.data.model

import com.google.gson.annotations.SerializedName

data class Transaction(
    val id: String,
    @SerializedName("user_id") val userId: String,
    val type: TransactionType,
    val amount: Int,
    val currency: CurrencyType,
    @SerializedName("reference_id") val referenceId: String?,
    val description: String,
    @SerializedName("created_at") val createdAt: String
)

enum class TransactionType {
    TOPUP, SPEND, EARN, REDEEM, DONATION
}

enum class CurrencyType {
    COIN, POINT
}

data class CoinPackage(
    val id: String,
    val name: String,
    @SerializedName("coins") val coinAmount: Int,
    @SerializedName("price") val priceIdr: Double,
    @SerializedName("bonusCoins") val bonusCoins: Int,
    @SerializedName("isPopular") val isPopular: Boolean
)

data class Reward(
    val id: String,
    @SerializedName("name") val title: String,
    @SerializedName("description") val subtitle: String,
    @SerializedName("pointCost") val pointCost: Int,
    @SerializedName("image_url") val imageUrl: String?
)

data class PurchaseQuotaRequest(
    val amount: Int,
    val price: Int,
    val title: String
)

data class PurchaseQuotaResponse(
    val message: String,
    val newBalance: Int,
    val newQuota: Int
)
