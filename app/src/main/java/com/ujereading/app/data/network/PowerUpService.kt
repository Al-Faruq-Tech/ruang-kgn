package com.ujereading.app.data.network

import com.ujereading.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * Service for power-up operations
 * 
 * @deprecated Power-ups feature is disabled for MVP. Routes are not active on server.
 * This will be re-enabled in a future release.
 */
@Deprecated("Power-ups disabled for MVP", level = DeprecationLevel.WARNING)
interface PowerUpService {
    
    @GET("v1/power-ups")
    suspend fun getAllPowerUps(): Response<List<PowerUp>>
    
    @GET("v1/power-ups/mine")
    suspend fun getUserPowerUps(): Response<UserPowerUpsResponse>
    
    @POST("v1/power-ups/{id}/purchase")
    suspend fun purchasePowerUp(@Path("id") powerUpId: String): Response<PowerUpPurchaseResponse>
    
    @POST("v1/power-ups/{id}/activate")
    suspend fun activatePowerUp(@Path("id") powerUpId: String): Response<PowerUpActivationResponse>
    
    @GET("v1/power-ups/active/{type}")
    suspend fun checkActivePowerUp(@Path("type") type: String): Response<ActivePowerUpStatus>
}

/**
 * Active power-up status check response
 */
data class ActivePowerUpStatus(
    val isActive: Boolean,
    val expiresAt: String? = null,
    val remainingMinutes: Int = 0
)
