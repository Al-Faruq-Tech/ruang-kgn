package com.ujereading.app.data.network

import retrofit2.Response
import retrofit2.http.*

interface BedahKaryaService {
    @GET("v1/bedah-karya")
    suspend fun getSubmissions(): Response<BedahKaryaListResponse>

    @POST("v1/bedah-karya")
    suspend fun submitKarya(@Body request: SubmitKaryaRequest): Response<SubmitKaryaResponse>

    @GET("v1/tinta-emas/bedah-karya")
    suspend fun getTintaEmasSubmissions(@Query("status") status: String): Response<BedahKaryaListResponse>

    @PUT("v1/tinta-emas/bedah-karya/{id}/status")
    suspend fun updateSubmissionStatus(
        @Path("id") id: Int,
        @Body request: UpdateSubmissionStatusRequest
    ): Response<UpdateSubmissionStatusResponse>
}

data class UpdateSubmissionStatusRequest(
    val status: String,
    val feedback: String
)

data class UpdateSubmissionStatusResponse(
    val success: Boolean,
    val message: String,
    val data: BedahKaryaSubmission
)

data class BedahKaryaListResponse(
    val data: List<BedahKaryaSubmission>
)

data class BedahKaryaSubmission(
    val id: Int,
    val title: String,
    val content: String,
    val status: String,
    val reviewer: ReviewerInfo?,
    val feedback: String?,
    val created_at: String,
    val user: UserInfo?
)

data class ReviewerInfo(
    val id: Int,
    val name: String
)

data class UserInfo(
    val id: Int,
    val name: String
)

data class SubmitKaryaRequest(
    val title: String,
    val content: String
)

data class SubmitKaryaResponse(
    val message: String,
    val data: BedahKaryaSubmission
)
