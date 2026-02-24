package com.ujereading.app.data.model

import com.google.gson.annotations.SerializedName

data class Comment(
    val id: String,
    val user: CommentUser?, // Nested user object from API
    val content: String,
    @SerializedName("createdAt") val createdAt: String, // API returns camelCase "createdAt"
    @SerializedName("likesCount") val likes: Int = 0, // API returns "likesCount"
    @SerializedName("isOwn") val isOwn: Boolean = false
) {
    // Helper properties to maintain usage compatibility
    val userId: String get() = user?.id ?: ""
    val userName: String get() = user?.name ?: "Unknown"
    val userAvatar: String? get() = user?.avatarUrl
    val isLiked: Boolean get() = false // Not in API response yet
}

data class CommentUser(
    val id: String,
    val name: String,
    val avatarUrl: String?
)

data class CommentRequest(
    @SerializedName("target_id") val targetId: String, // bookId or postId
    @SerializedName("target_type") val targetType: String, // "book" or "post"
    val content: String
)

data class FollowRequest(
    @SerializedName("author_id") val authorId: String
)
