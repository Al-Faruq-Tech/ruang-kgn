package com.ujereading.app.data.model

import com.google.gson.annotations.SerializedName

data class FeedPost(
    val id: Int,
    val content: String,
    val type: String,
    @SerializedName("reference_id") val referenceId: Int?,
    @SerializedName("likes_count") val likesCount: Int,
    @SerializedName("comments_count") val commentsCount: Int,
    val user: FeedPostUser?,
    @SerializedName("created_at") val createdAt: String
)

data class FeedPostUser(
    val id: Int,
    val name: String,
    @SerializedName("avatar_url") val avatarUrl: String?
)

data class FeedResponse(
    val data: List<FeedPost>,
    val meta: PaginationMeta
)

data class PaginationMeta(
    @SerializedName("current_page") val currentPage: Int,
    @SerializedName("last_page") val lastPage: Int,
    @SerializedName("has_more") val hasMore: Boolean
)

data class CreatePostRequest(
    val content: String,
    val type: String? = null,
    @SerializedName("reference_id") val referenceId: Int? = null
)

data class LikeResponse(
    val message: String,
    @SerializedName("likes_count") val likesCount: Int
)
