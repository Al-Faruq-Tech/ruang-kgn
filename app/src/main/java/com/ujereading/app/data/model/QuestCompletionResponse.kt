package com.ujereading.app.data.model

data class QuestCompletionResponse(
    val questId: String,
    val success: Boolean,
    val rewardEarned: Int,
    val newTotalPoints: Int
)
