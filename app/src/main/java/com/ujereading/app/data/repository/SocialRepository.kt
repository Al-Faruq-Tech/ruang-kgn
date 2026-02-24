package com.ujereading.app.data.repository

import com.ujereading.app.data.model.Comment
import com.ujereading.app.data.model.CommentRequest
import com.ujereading.app.data.model.FollowRequest
import com.ujereading.app.data.network.SocialService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SocialRepository @Inject constructor(
    private val socialService: SocialService
) {

    suspend fun getComments(targetId: String, targetType: String = "book"): Flow<List<Comment>> = flow {
        try {
            val response = socialService.getComments(targetId, targetType)
            if (response.isSuccessful && response.body() != null) {
                emit(response.body()!!)
            } else {
                emit(emptyList())
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList()) // Ideally emit Result.failure
        }
    }

    suspend fun postComment(targetId: String, targetType: String = "book", content: String): Result<Comment> {
        return try {
            val response = socialService.postComment(CommentRequest(targetId, targetType, content))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal mengirim komentar"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteComment(commentId: String): Result<Unit> {
        return try {
            val response = socialService.deleteComment(commentId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal menghapus komentar"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun followAuthor(authorId: String): Result<Unit> {
        return try {
            val response = socialService.followAuthor(FollowRequest(authorId))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal mengikuti penulis"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun unfollowAuthor(authorId: String): Result<Unit> {
        return try {
            val response = socialService.unfollowAuthor(authorId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal berhenti mengikuti penulis"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getFollowStatus(authorId: String): Result<Boolean> {
        return try {
             val response = socialService.getFollowStatus(authorId)
             if (response.isSuccessful && response.body() != null) {
                 Result.success(response.body()!!)
             } else {
                 Result.success(false) // Default to false if error? Or failure.
             }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
