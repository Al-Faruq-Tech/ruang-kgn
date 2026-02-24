package com.ujereading.app.data.repository

import com.ujereading.app.data.model.*
import com.ujereading.app.data.network.SocialService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val socialService: SocialService
) {
    suspend fun getConversations(): Result<List<ConversationItem>> {
        return try {
            val response = socialService.getConversations()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal mengambil daftar obrolan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createConversation(userId: Int): Result<ConversationItem> {
        return try {
            val response = socialService.createConversation(CreateConversationRequest(userId))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal membuat obrolan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMessages(conversationId: Int): Result<List<ChatMessage>> {
        return try {
            val response = socialService.getMessages(conversationId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!.data)
            } else {
                Result.failure(Exception("Gagal mengambil pesan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendMessage(conversationId: Int, content: String): Result<Unit> {
        return try {
            val response = socialService.sendMessage(conversationId, SendMessageRequest(content))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gagal mengirim pesan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
