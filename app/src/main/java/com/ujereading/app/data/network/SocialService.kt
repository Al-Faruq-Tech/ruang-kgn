package com.ujereading.app.data.network

import com.ujereading.app.data.model.Comment
import com.ujereading.app.data.model.CommentRequest
import com.ujereading.app.data.model.FollowRequest
import retrofit2.Response
import retrofit2.http.*

interface SocialService {

    // --- Comments ---
    @GET("v1/social/comments")
    suspend fun getComments(
        @Query("target_id") targetId: String,
        @Query("target_type") targetType: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<List<Comment>>

    @POST("v1/social/comments")
    suspend fun postComment(@Body request: CommentRequest): Response<Comment>

    @DELETE("v1/social/comments/{id}")
    suspend fun deleteComment(@Path("id") commentId: String): Response<Unit>
    
    // --- Following ---
    @POST("v1/social/follow")
    suspend fun followAuthor(@Body request: FollowRequest): Response<Unit>
    
    @DELETE("v1/social/follow/{authorId}")
    suspend fun unfollowAuthor(@Path("authorId") authorId: String): Response<Unit>
    
    @GET("v1/social/follow/status/{authorId}")
    suspend fun getFollowStatus(@Path("authorId") authorId: String): Response<Boolean> // Returns true if following

    // --- Feed ---
    @GET("v1/feed")
    suspend fun getFeed(
        @Query("page") page: Int = 1
    ): Response<com.ujereading.app.data.model.FeedResponse>

    @POST("v1/feed")
    suspend fun createPost(@Body request: com.ujereading.app.data.model.CreatePostRequest): Response<Any>

    @POST("v1/feed/{id}/like")
    suspend fun likePost(@Path("id") postId: Int): Response<com.ujereading.app.data.model.LikeResponse>

    // --- Chat ---
    @GET("v1/chat/conversations")
    suspend fun getConversations(): Response<com.ujereading.app.data.model.ConversationsResponse>

    @POST("v1/chat/conversations")
    suspend fun createConversation(@Body request: com.ujereading.app.data.model.CreateConversationRequest): Response<com.ujereading.app.data.model.CreateConversationResponse>

    @GET("v1/chat/conversations/{id}/messages")
    suspend fun getMessages(@Path("id") conversationId: Int): Response<com.ujereading.app.data.model.MessagesResponse>

    @POST("v1/chat/conversations/{id}/messages")
    suspend fun sendMessage(
        @Path("id") conversationId: Int,
        @Body request: com.ujereading.app.data.model.SendMessageRequest
    ): Response<Any>
}
