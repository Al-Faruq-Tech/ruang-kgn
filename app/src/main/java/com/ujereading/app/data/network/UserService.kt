package com.ujereading.app.data.network

import com.ujereading.app.data.model.*
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*
import okhttp3.MultipartBody

/**
 * Service for user profile operations
 */
interface UserService {
    
    @GET("v1/users/me")
    suspend fun getCurrentUser(): Response<UserProfileWrapper>
    
    @PUT("v1/users/me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UserProfileResponse>

    @GET("v1/users/me/inventory")
    suspend fun getInventory(): Response<InventoryResponse>
    
    @GET("v1/users/me/stats")
    suspend fun getUserStats(): Response<UserStatsResponse>
    
    @GET("v1/users/me/wallet")
    suspend fun getUserWallet(): Response<WalletResponse>

    @POST("v1/users/me/reading-time")
    suspend fun updateReadingTime(@Body request: UpdateReadingTimeRequest): Response<UpdateReadingTimeResponse>

    @Multipart
    @POST("v1/users/me/avatar")
    suspend fun uploadAvatar(@Part image: okhttp3.MultipartBody.Part): Response<UserProfileWrapper>
    
    @POST("v1/users/me/fcm-token")
    suspend fun updateFcmToken(@Body request: FcmTokenRequest): Response<Unit>
    
    @POST("v1/reading/heartbeat")
    suspend fun heartbeat(): Response<HeartbeatResponse>
    
    @GET("v1/users/me/streak-history")
    suspend fun getStreakHistory(
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null
    ): Response<StreakHistoryResponse>
    
    // Verification endpoints for santri/ustadz
    @POST("v1/users/me/request-verification")
    suspend fun requestVerification(@Body request: Map<String, String>): Response<VerificationResponse>
    
    @GET("v1/users/me/verification-status")
    suspend fun getVerificationStatus(): Response<VerificationStatusResponse>
    
    @DELETE("v1/users/me/cancel-verification")
    suspend fun cancelVerification(): Response<MessageResponse>
}

data class FcmTokenRequest(
    @SerializedName("fcm_token") val fcmToken: String
)

// Wrapper for /users/me response (Laravel returns { "data": {...} })
data class UserProfileWrapper(
    val data: UserProfileResponse
)

data class UserProfileResponse(
    val id: String,
    val name: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val bio: String? = null,
    @SerializedName("is_creator") val isCreator: Boolean = false,
    @SerializedName("is_admin") val isAdmin: Boolean = false,
    @SerializedName("is_tinta_emas") val isTintaEmas: Boolean = false,
    @SerializedName("creator_type") val creatorType: String? = null, // free, certified, or null
    @SerializedName("certification_status") val certificationStatus: String? = null, // pending, approved, rejected, or null
    @SerializedName("coin_balance") val coinBalance: Int = 0,
    @SerializedName("borrow_quota") val borrowQuota: Int = 5,
    @SerializedName("current_streak") val currentStreak: Int = 0,
    @SerializedName("reading_time_minutes") val readingTimeMinutes: Int = 0,
    @SerializedName("books_read") val booksRead: Int = 0,
    @SerializedName("weekly_reading_minutes") val weeklyReadingMinutes: Int = 0,
    @SerializedName("weekly_books_read") val weeklyBooksRead: Int = 0,
    val rank: String? = "Newbie",
    val createdAt: String? = "",
    @SerializedName("streak_status") val streakStatus: String = "new" // active, pending, frozen, broken, new
)

data class UpdateProfileRequest(
    val name: String?,
    val bio: String?,
    val avatarUrl: String?
)

data class UserStatsResponse(
    val booksRead: Int = 0,
    val booksReading: Int = 0,
    val totalReadingTime: Int = 0, // in minutes
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalReviews: Int = 0
)

data class WalletResponse(
    val coinBalance: Int = 0,
    val totalCoinsSpent: Int = 0
)

data class HeartbeatResponse(
    val status: String,
    val message: String,
    @SerializedName("total_minutes") val totalMinutes: Int?
)

// Streak History Response for Calendar Feature
data class StreakHistoryResponse(
    val month: Int,
    val year: Int,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val activeDays: List<ActiveDay> = emptyList(),
    val totalActiveDays: Int = 0
)

data class ActiveDay(
    val date: String,
    val day: Int,
    val readingMinutes: Int = 0,
    val chaptersRead: Int = 0
)

// Verification Response Classes
data class VerificationResponse(
    val message: String,
    val status: String,
    val data: VerificationData? = null
)

data class VerificationData(
    @SerializedName("creator_type") val creatorType: String?,
    @SerializedName("certification_status") val certificationStatus: String?
)

data class VerificationStatusResponse(
    @SerializedName("is_creator") val isCreator: Boolean = false,
    @SerializedName("creator_type") val creatorType: String? = null,
    @SerializedName("certification_status") val certificationStatus: String? = null,
    @SerializedName("verification_institution") val verificationInstitution: String? = null,
    @SerializedName("verification_requested_at") val verificationRequestedAt: String? = null,
    @SerializedName("can_write") val canWrite: Boolean = false
)

data class MessageResponse(
    val message: String
)

data class UpdateReadingTimeRequest(
    val minutes: Int
)

data class UpdateReadingTimeResponse(
    val message: String,
    val total_minutes: Int,
    val coin_reward: Int = 0
)
