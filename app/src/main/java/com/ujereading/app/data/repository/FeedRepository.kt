package com.ujereading.app.data.repository

import com.ujereading.app.data.model.CreatePostRequest
import com.ujereading.app.data.model.FeedResponse
import com.ujereading.app.data.model.LikeResponse
import com.ujereading.app.data.network.SocialService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedRepository @Inject constructor(
    private val socialService: SocialService
) {
    suspend fun getFeed(page: Int = 1): Result<FeedResponse> {
        return try {
            val response = socialService.getFeed(page)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal mengambil data feed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createPost(content: String, type: String? = null, referenceId: Int? = null): Result<Unit> {
        return try {
            val response = socialService.createPost(CreatePostRequest(content, type, referenceId))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal membuat postingan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun likePost(postId: Int): Result<LikeResponse> {
        return try {
            val response = socialService.likePost(postId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal menyukai postingan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
