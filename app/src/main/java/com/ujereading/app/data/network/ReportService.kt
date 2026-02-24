package com.ujereading.app.data.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * Retrofit service for content reporting
 */
interface ReportService {
    
    @POST("v1/reports")
    suspend fun submitReport(@Body request: ReportRequest): Response<ReportResponse>
    
    @GET("v1/reports/mine")
    suspend fun getMyReports(): Response<MyReportsResponse>
    
    @GET("v1/reports/reasons")
    suspend fun getReasons(): Response<ReportReasonsResponse>
}

/**
 * Request body for submitting a report
 */
data class ReportRequest(
    val reportable_type: String,  // "book", "chapter", "comment"
    val reportable_id: String,
    val reason: String,           // "syirik", "vulgar", "hoax", etc.
    val description: String? = null
)

/**
 * Response after submitting report
 */
data class ReportResponse(
    val message: String,
    val report_id: Long?
)

/**
 * Response for user's submitted reports
 */
data class MyReportsResponse(
    val data: List<MyReport>,
    val current_page: Int,
    val total: Int
)

data class MyReport(
    val id: Long,
    val reportable_type: String,
    val reason: String,
    val description: String?,
    val status: String,
    val created_at: String
)

/**
 * Response for available report reasons
 */
data class ReportReasonsResponse(
    val reasons: List<ReportReason>
)

data class ReportReason(
    val value: String,
    val label: String
)
