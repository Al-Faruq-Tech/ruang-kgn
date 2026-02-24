package com.ujereading.app.data.model

import com.google.gson.annotations.SerializedName

data class ConversationItem(
    val id: Int,
    @SerializedName("other_user") val otherUser: ChatUser?,
    @SerializedName("last_message") val lastMessage: String?,
    @SerializedName("last_message_at") val lastMessageAt: String?,
    @SerializedName("unread_count") val unreadCount: Int
)

data class ChatUser(
    val id: Int,
    val name: String,
    @SerializedName("avatar_url") val avatarUrl: String?
)

data class ChatMessage(
    val id: Int,
    @SerializedName("conversation_id") val conversationId: Int,
    @SerializedName("sender_id") val senderId: Int,
    val content: String,
    @SerializedName("is_read") val isRead: Boolean,
    val sender: ChatUser?,
    @SerializedName("created_at") val createdAt: String
)

data class ConversationsResponse(
    val data: List<ConversationItem>
)

data class MessagesResponse(
    val data: List<ChatMessage>
)

data class SendMessageRequest(
    val content: String
)

data class CreateConversationRequest(
    @SerializedName("user_id") val userId: Int
)

data class CreateConversationResponse(
    val data: ConversationItem
)
