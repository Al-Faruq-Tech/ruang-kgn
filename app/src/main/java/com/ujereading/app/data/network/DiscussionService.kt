package com.ujereading.app.data.network

import retrofit2.Response
import retrofit2.http.*

/**
 * Service for discussion forum operations
 */
interface DiscussionService {
    
    @GET("v1/discussions/rooms")
    suspend fun getRooms(): Response<RoomsResponse>
    
    @GET("v1/discussions/rooms/{id}/threads")
    suspend fun getThreads(
        @Path("id") roomId: Int,
        @Query("page") page: Int = 1
    ): Response<ThreadsResponse>
    
    @GET("v1/discussions/threads/{id}")
    suspend fun getThread(@Path("id") threadId: Int): Response<ThreadDetailResponse>
    
    @POST("v1/discussions/rooms/{id}/threads")
    suspend fun createThread(
        @Path("id") roomId: Int,
        @Body request: CreateThreadRequest
    ): Response<CreateThreadResponse>
    
    @POST("v1/discussions/threads/{id}/replies")
    suspend fun reply(
        @Path("id") threadId: Int,
        @Body request: ReplyRequest
    ): Response<ReplyResponse>
    
    @POST("v1/discussions/react")
    suspend fun react(@Body request: ReactionRequest): Response<ReactionResponse>
}

data class RoomsResponse(
    val data: List<DiscussionRoom>
)

data class DiscussionRoom(
    val id: Int,
    val name: String,
    val description: String?,
    val icon: String,
    val color: String,
    val threadsCount: Int,
    val membersOnly: Boolean
)

data class ThreadsResponse(
    val room: RoomBasic,
    val data: List<ThreadItem>,
    val meta: PaginationMeta
)

data class RoomBasic(
    val id: Int,
    val name: String,
    val description: String?
)

data class ThreadItem(
    val id: Int,
    val title: String,
    val content: String,
    val isPinned: Boolean,
    val isLocked: Boolean,
    val viewCount: Int,
    val repliesCount: Int,
    val reactionsCount: Int,
    val user: ThreadUser,
    val createdAt: String,
    val lastActivityAt: String
)

data class ThreadUser(
    val id: Int,
    val name: String,
    val avatarUrl: String?
)

data class PaginationMeta(
    val currentPage: Int,
    val lastPage: Int,
    val total: Int
)

data class ThreadDetailResponse(
    val data: ThreadDetail,
    val replies: List<ReplyItem>,
    val userReactions: Map<String, String>
)

data class ThreadDetail(
    val id: Int,
    val title: String,
    val content: String,
    val isPinned: Boolean,
    val isLocked: Boolean,
    val viewCount: Int,
    val repliesCount: Int,
    val reactionsCount: Int,
    val user: ThreadUser,
    val room: RoomBasic,
    val createdAt: String,
    val lastActivityAt: String
)

data class ReplyItem(
    val id: Int,
    val content: String,
    val isSolution: Boolean,
    val reactionsCount: Int,
    val user: ThreadUser,
    val createdAt: String,
    val children: List<ReplyItem>?
)

data class CreateThreadRequest(
    val title: String,
    val content: String
)

data class CreateThreadResponse(
    val message: String,
    val data: CreatedThread
)

data class CreatedThread(
    val id: Int,
    val title: String
)

data class ReplyRequest(
    val content: String,
    val parentId: Int? = null
)

data class ReplyResponse(
    val message: String,
    val data: CreatedReply
)

data class CreatedReply(
    val id: Int,
    val content: String,
    val user: ThreadUser,
    val createdAt: String
)

data class ReactionRequest(
    val type: String,  // "thread" or "reply"
    val id: Int,
    val reaction: String
)

data class ReactionResponse(
    val message: String,
    val action: String  // "added" or "removed"
)
