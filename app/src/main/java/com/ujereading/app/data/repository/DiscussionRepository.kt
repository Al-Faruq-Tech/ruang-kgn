package com.ujereading.app.data.repository

import com.ujereading.app.data.network.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiscussionRepository @Inject constructor(
    private val discussionService: DiscussionService
) {
    suspend fun getRooms(): Result<List<DiscussionRoom>> {
        return try {
            val response = discussionService.getRooms()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal memuat ruang diskusi"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getThreads(roomId: Int, page: Int = 1): Result<ThreadsResponse> {
        return try {
            val response = discussionService.getThreads(roomId, page)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal memuat thread"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getThread(threadId: Int): Result<ThreadDetailResponse> {
        return try {
            val response = discussionService.getThread(threadId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal memuat diskusi"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createThread(roomId: Int, title: String, content: String): Result<CreateThreadResponse> {
        return try {
            val response = discussionService.createThread(roomId, CreateThreadRequest(title, content))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal membuat diskusi"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reply(threadId: Int, content: String, parentId: Int? = null): Result<ReplyResponse> {
        return try {
            val response = discussionService.reply(threadId, ReplyRequest(content, parentId))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal mengirim balasan"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun react(type: String, id: Int, reaction: String): Result<ReactionResponse> {
        return try {
            val response = discussionService.react(ReactionRequest(type, id, reaction))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal mengirim reaksi"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
