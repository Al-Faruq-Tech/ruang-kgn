package com.ujereading.app.data.model

import com.google.gson.annotations.SerializedName

data class InventoryResponse(
    // borrowQuota removed
    val powerUps: List<UserPowerUp>,
    val redeemedRewards: List<RedeemedReward>
)

data class UserPowerUp(
    val id: String,
    val name: String,
    val type: String,
    val description: String,
    val icon: String,
    val isActive: Boolean,
    val expiresAt: String?
)

data class RedeemedReward(
    val id: String,
    val name: String,
    val cost: Int,
    val date: String
)

/**
 * User data model used throughout the app
 */
data class User(
    val id: String,
    val name: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val bio: String? = null,
    @SerializedName("is_creator") val isCreator: Boolean = false,
    @SerializedName("is_admin") val isAdmin: Boolean = false,
    @SerializedName("is_tinta_emas") val isTintaEmas: Boolean = false,
    @SerializedName("coin_balance") val coinBalance: Int = 0,
    @SerializedName("current_streak") val currentStreak: Int = 0,
    @SerializedName("reading_time_minutes") val readingTimeMinutes: Int = 0,
    @SerializedName("books_read") val booksRead: Int = 0,
    @SerializedName("weekly_reading_minutes") val weeklyReadingMinutes: Int = 0,
    @SerializedName("weekly_books_read") val weeklyChaptersRead: Int = 0,
    @SerializedName("longest_streak") val longestStreak: Int = 0,
    val rank: String = "Newbie",
    @SerializedName("streak_status") val streakStatus: String = "new", // new, active, frozen, broken
    val createdAt: String = ""
) {
    /**
     * Display name - returns name or fallback to email prefix
     */
    val displayName: String
        get() = name.ifEmpty { email.substringBefore("@") }
}

/**
 * Request model for updating user profile
 */
data class UserUpdateRequest(
    val name: String? = null,
    val bio: String? = null
)
