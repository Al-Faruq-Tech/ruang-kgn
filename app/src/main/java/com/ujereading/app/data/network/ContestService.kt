package com.ujereading.app.data.network

import retrofit2.Response
import retrofit2.http.*

/**
 * Service for contest operations
 */
interface ContestService {
    
    @GET("v1/contests")
    suspend fun getContests(): Response<ContestListResponse>
    
    @GET("v1/contests/{id}")
    suspend fun getContest(@Path("id") id: Int): Response<ContestDetailResponse>
    
    @POST("v1/contests/{id}/submit")
    suspend fun submitEntry(
        @Path("id") contestId: Int,
        @Body request: SubmitEntryRequest
    ): Response<SubmitEntryResponse>
    
    @GET("v1/contests/{id}/my-submission")
    suspend fun getMySubmission(@Path("id") contestId: Int): Response<MySubmissionResponse>
    
    @GET("v1/contests/{id}/results")
    suspend fun getResults(@Path("id") contestId: Int): Response<ContestResultsResponse>
}

data class ContestListResponse(
    val data: List<ContestItem>
)

data class ContestItem(
    val id: Int,
    val title: String,
    val description: String,
    val theme: String?,
    val category: String,
    val bannerUrl: String?,
    val startDate: String,
    val endDate: String,
    val status: String,
    val isOpen: Boolean,
    val submissionsCount: Int,
    val prizes: List<Prize>?
)

data class Prize(
    val rank: Int,
    val title: String,
    val reward: String
)

data class ContestDetailResponse(
    val data: ContestDetail
)

data class ContestDetail(
    val id: Int,
    val title: String,
    val description: String,
    val theme: String?,
    val category: String,
    val bannerUrl: String?,
    val startDate: String,
    val endDate: String,
    val announcementDate: String?,
    val minWordCount: Int,
    val maxWordCount: Int?,
    val rules: String?,
    val prizes: List<Prize>?,
    val status: String,
    val isOpen: Boolean,
    val submissionsCount: Int,
    val creator: CreatorInfo?
)

data class CreatorInfo(
    val id: Int,
    val name: String,
    val avatarUrl: String?
)

data class SubmitEntryRequest(
    val bookId: Int
)

data class SubmitEntryResponse(
    val message: String,
    val data: SubmissionData
)

data class SubmissionData(
    val id: Int,
    val status: String,
    val submittedAt: String
)

data class MySubmissionResponse(
    val data: MySubmission?
)

data class MySubmission(
    val id: Int,
    val status: String,
    val submittedAt: String,
    val score: Double?,
    val rank: Int?,
    val book: SubmissionBook
)

data class SubmissionBook(
    val id: Int,
    val title: String,
    val coverUrl: String?
)

data class ContestResultsResponse(
    val data: ContestResults
)

data class ContestResults(
    val contest: ContestBasic,
    val winners: List<Winner>
)

data class ContestBasic(
    val id: Int,
    val title: String,
    val prizes: List<Prize>?
)

data class Winner(
    val rank: Int?,
    val status: String,
    val score: Double?,
    val user: WinnerUser,
    val book: SubmissionBook
)

data class WinnerUser(
    val id: Int,
    val name: String,
    val avatarUrl: String?
)
