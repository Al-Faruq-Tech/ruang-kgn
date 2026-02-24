package com.ujereading.app.data.network

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

data class CreatorStats(
    val totalViews: Int = 0,
    val totalBooks: Int = 0,
    val totalEarnings: Int = 0,
    val averageRating: Float = 0f
)

data class PublishContentRequest(
    val title: String,
    val content: String? = null,
    val synopsis: String? = null,
    val genre: String? = null,
    val contentType: String = "post",
    val coverUrl: String? = null,
    val pricingType: String = "free"
)

data class PublishContentResponse(
    val id: String,
    val title: String,
    val message: String? = null
)

data class UploadImageResponse(
    val url: String,
    val filename: String? = null
)

data class ChapterRequest(
    val title: String,
    val content: String,
    val chapterNumber: Int? = null,
    val status: String = "published" // draft, published
)

data class ChapterResponse(
    val id: String,
    val title: String,
    val chapterNumber: Int,
    val status: String? = null
)

interface CreatorService {
    @GET("v1/creator/stats")
    suspend fun getStats(): Response<CreatorStats>
    
    @GET("v1/creator/content")
    suspend fun getContent(): Response<List<Map<String, Any>>>
    
    @POST("v1/creator/content")
    suspend fun publishContent(@Body request: PublishContentRequest): Response<PublishContentResponse>
    
    @PUT("v1/creator/content/{id}")
    suspend fun updateContent(
        @Path("id") contentId: String,
        @Body request: PublishContentRequest
    ): Response<PublishContentResponse>
    
    @POST("v1/creator/content/{id}/chapters")
    suspend fun storeChapter(
        @Path("id") bookId: String,
        @Body request: ChapterRequest
    ): Response<ChapterResponse>

    @PUT("v1/creator/content/{id}/chapters/{chapterId}")
    suspend fun updateChapter(
        @Path("id") bookId: String,
        @Path("chapterId") chapterId: String,
        @Body request: ChapterRequest
    ): Response<ChapterResponse>
    
    @Multipart
    @POST("v1/creator/upload-image")
    suspend fun uploadImage(@Part image: MultipartBody.Part): Response<UploadImageResponse>

    @DELETE("v1/creator/content/{id}")
    suspend fun deleteContent(@Path("id") id: String): Response<Unit>
}
