package com.ujereading.app.data.repository

import com.ujereading.app.data.network.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContestRepository @Inject constructor(
    private val contestService: ContestService
) {
    suspend fun getContests(): Result<List<ContestItem>> {
        return try {
            val response = contestService.getContests()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memuat lomba"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getContest(id: Int): Result<ContestDetail> {
        return try {
            val response = contestService.getContest(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memuat detail lomba"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitEntry(contestId: Int, bookId: Int): Result<SubmitEntryResponse> {
        return try {
            val response = contestService.submitEntry(contestId, SubmitEntryRequest(bookId))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal submit karya"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMySubmission(contestId: Int): Result<MySubmission?> {
        return try {
            val response = contestService.getMySubmission(contestId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memuat submission"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getResults(contestId: Int): Result<ContestResults> {
        return try {
            val response = contestService.getResults(contestId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Hasil belum diumumkan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
