package com.ujereading.app.data.repository

import com.ujereading.app.data.network.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BedahKaryaRepository @Inject constructor(
    private val apiService: BedahKaryaService
) {
    suspend fun getSubmissions(): Result<List<BedahKaryaSubmission>> {
        return try {
            val response = apiService.getSubmissions()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memuat submission bedah karya"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitKarya(title: String, content: String): Result<SubmitKaryaResponse> {
        return try {
            val response = apiService.submitKarya(SubmitKaryaRequest(title, content))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal submit karya"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getTintaEmasSubmissions(status: String = "pending"): Result<List<BedahKaryaSubmission>> {
        return try {
            val response = apiService.getTintaEmasSubmissions(status)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memuat submission untuk Tinta Emas"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateSubmissionStatus(id: Int, status: String, feedback: String): Result<UpdateSubmissionStatusResponse> {
        return try {
            val response = apiService.updateSubmissionStatus(id, UpdateSubmissionStatusRequest(status, feedback))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal mengupdate status submission"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
