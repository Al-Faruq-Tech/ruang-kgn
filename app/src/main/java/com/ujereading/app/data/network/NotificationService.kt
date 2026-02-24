package com.ujereading.app.data.network

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.*

interface NotificationService {
    @GET("v1/notifications")
    suspend fun getNotifications(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<List<NotificationResponse>>
    
    @GET("v1/notifications/unread-count")
    suspend fun getUnreadCount(): Response<UnreadCountResponse>
    
    @POST("v1/notifications/{id}/read")
    suspend fun markAsRead(@Path("id") id: String): Response<Unit>
    
    @POST("v1/notifications/read-all")
    suspend fun markAllAsRead(): Response<Unit>
}

data class NotificationResponse(
    val id: String,
    val type: String,
    val title: String,
    val message: String,
    @SerializedName("icon_name") val iconName: String? = null,
    @SerializedName("target_type") val targetType: String? = null,
    @SerializedName("target_id") val targetId: String? = null,
    @SerializedName("is_read") val isRead: Boolean = false,
    @SerializedName("created_at") val createdAt: String
)

data class UnreadCountResponse(
    @SerializedName("count") val count: Int
)
