package com.ujereading.app.data.network

import com.ujereading.app.data.model.QueueStatusResponse
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface QueueService {
    @POST("v1/books/{bookId}/queue/join")
    suspend fun joinQueue(@Path("bookId") bookId: String): Response<QueueStatusResponse>

    @DELETE("v1/books/{bookId}/queue/leave")
    suspend fun leaveQueue(@Path("bookId") bookId: String): Response<QueueStatusResponse>

    @GET("v1/books/{bookId}/queue/status")
    suspend fun getQueueStatus(@Path("bookId") bookId: String): Response<QueueStatusResponse>
    
    @POST("v1/books/{bookId}/queue/skip")
    suspend fun skipQueue(@Path("bookId") bookId: String): Response<QueueStatusResponse>
}

