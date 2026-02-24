package com.ujereading.app.ui.viewmodel

data class Quest(
    val id: String,
    val title: String,
    val description: String,
    val reward: Int,
    val progress: Int,
    val target: Int,
    val isCompleted: Boolean
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean,
    val iconName: String,
    val progress: Int = 0,
    val target: Int = 1
)

data class WeeklyChallenge(
    val id: String,
    val title: String,
    val target: Int,
    val progress: Int,
    val reward: String,
    val daysRemaining: Int = 7,
    val isCompleted: Boolean = false
)

data class LeaderboardUser(
    val rank: Int,
    val userId: String,
    val displayName: String,
    val avatarUrl: String?,
    val value: Int
)

sealed class QuestUiState {
    object Loading : QuestUiState()
    data class Error(val message: String) : QuestUiState()
    data class Success(
        val totalCoins: Int,
        val streakDays: Int,
        val streakStatus: String = "new",
        val weeklyChallenge: WeeklyChallenge?,
        val dailyQuests: List<Quest>,
        val achievements: List<Achievement>,
        val leaderboard: List<LeaderboardUser> = emptyList(),
        val claimedQuest: Quest? = null,
        val rewardEarned: Int? = null
    ) : QuestUiState()
}
