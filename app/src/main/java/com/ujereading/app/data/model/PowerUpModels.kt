package com.ujereading.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * Power-up catalog item
 */
data class PowerUp(
    val id: String,
    val name: String,
    val description: String,
    val type: PowerUpType,
    val icon: String? = null,
    @SerializedName("durationHours") val durationHours: Int = 24,
    @SerializedName("xpCost") val xpCost: Int = 0,
    @SerializedName("coinCost") val coinCost: Int = 0
)

/**
 * Types of power-ups
 */
enum class PowerUpType {
    @SerializedName("streak_freeze") STREAK_FREEZE,
    @SerializedName("double_xp") DOUBLE_XP,
    @SerializedName("extra_quota") EXTRA_QUOTA,
    @SerializedName("queue_skip") QUEUE_SKIP
}

/**
 * User's owned power-up
 */
data class OwnedPowerUp(
    val id: String,
    @SerializedName("powerUpId") val powerUpId: String,
    val name: String,
    val type: PowerUpType,
    val quantity: Int = 0,
    @SerializedName("isActive") val isActive: Boolean = false,
    @SerializedName("activatedAt") val activatedAt: String? = null,
    @SerializedName("expiresAt") val expiresAt: String? = null,
    @SerializedName("remainingMinutes") val remainingMinutes: Int = 0
)

/**
 * Active power-up summary
 */
data class ActivePowerUp(
    val type: PowerUpType,
    val name: String,
    @SerializedName("expiresAt") val expiresAt: String,
    @SerializedName("remainingMinutes") val remainingMinutes: Int
)

/**
 * User power-ups response
 */
data class UserPowerUpsResponse(
    val owned: List<OwnedPowerUp>,
    val active: List<ActivePowerUp>
)

/**
 * Power-up purchase response
 */
data class PowerUpPurchaseResponse(
    val message: String,
    val quantity: Int,
    @SerializedName("coinBalance") val coinBalance: Int,
    @SerializedName("xpBalance") val xpBalance: Int
)

/**
 * Power-up activation response
 */
data class PowerUpActivationResponse(
    val message: String,
    @SerializedName("expiresAt") val expiresAt: String,
    @SerializedName("remainingMinutes") val remainingMinutes: Int,
    @SerializedName("quantityRemaining") val quantityRemaining: Int
)

/**
 * Level reward
 */
data class LevelReward(
    val level: Int,
    @SerializedName("rewardType") val rewardType: String, // coins, xp, power_up, badge, premium_trial
    @SerializedName("rewardValue") val rewardValue: Int,
    val description: String,
    @SerializedName("badgeName") val badgeName: String? = null
)

/**
 * Level-up event data
 */
data class LevelUpEvent(
    val oldLevel: Int,
    val newLevel: Int,
    val rewards: List<LevelReward>,
    val totalXp: Int,
    val xpToNextLevel: Int
)
