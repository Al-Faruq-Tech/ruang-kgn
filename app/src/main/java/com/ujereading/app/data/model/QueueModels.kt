package com.ujereading.app.data.model

import com.google.gson.annotations.SerializedName

data class QueueEntry(
    @SerializedName("content_id") val contentId: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("entry_time") val entryTime: String,
    @SerializedName("current_position") val currentPosition: Int,
    @SerializedName("estimated_wait_minutes") val estimatedWaitMinutes: Int,
    @SerializedName("is_active") val isActive: Boolean, // True if it's their turn
    @SerializedName("due_time") val dueTime: String? // If active, when they must return/finish
)

data class QueueStatusResponse(
    @SerializedName("is_in_queue") val isInQueue: Boolean,
    @SerializedName("queue_entry") val queueEntry: QueueEntry?
)
