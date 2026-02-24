package com.ujereading.app.data.network

import retrofit2.Response
import retrofit2.http.*

/**
 * Service for quest and achievement operations
 */
interface QuestService {
    
    @GET("v1/quests/daily")
    suspend fun getDailyQuests(): Response<List<QuestResponse>>
    
    @GET("v1/quests/weekly")
    suspend fun getWeeklyChallenge(): Response<WeeklyChallengeResponse>
    
    @POST("v1/quests/{questId}/complete")
    suspend fun completeQuest(@Path("questId") questId: String): Response<QuestCompleteResponse>
    
    @GET("v1/achievements")
    suspend fun getAchievements(): Response<List<AchievementResponse>>
    
    @GET("v1/quests/streak")
    suspend fun getStreak(): Response<StreakResponse>
    
    @GET("v1/quests/leaderboard")
    suspend fun getLeaderboard(@Query("type") type: String = "coins"): Response<LeaderboardResponse>
    
    @POST("v1/achievements/{achievementId}/claim")
    suspend fun claimAchievement(@Path("achievementId") achievementId: String): Response<AchievementClaimResponse>
}

data class QuestResponse(
    val id: String,
    val title: String,
    val description: String,
    val reward: Int,
    val rewardType: String, // "POINTS" or "COINS"
    val progress: Int,
    val target: Int,
    val isCompleted: Boolean,
    val expiresAt: String?
)

data class WeeklyChallengeResponse(
    val id: String,
    val title: String,
    val description: String,
    val reward: Int,
    val progress: Int,
    val target: Int,
    val daysRemaining: Int,
    val participants: Int,
    val isCompleted: Boolean = false
)

data class QuestCompleteResponse(
    val questId: String,
    val rewardEarned: Int,
    val newBalance: Int
)

data class AchievementResponse(
    val id: String,
    val title: String,
    val description: String,
    val iconName: String,
    val isUnlocked: Boolean,
    val unlockedAt: String?,
    val progress: Int?,
    val target: Int?
)

data class StreakResponse(
    val currentStreak: Int,
    val longestStreak: Int,
    val lastActivityDate: String?,
    val streakStatus: String = "new"
)

data class LeaderboardResponse(
    val type: String,
    val leaderboard: List<LeaderboardUser>,
    val currentUserRank: Int
)

data class LeaderboardUser(
    val rank: Int,
    val userId: String,
    val displayName: String,
    val avatarUrl: String?,
    val value: Int
)

data class AchievementClaimResponse(
    val message: String,
    val achievementId: String,
    val title: String,
    val bonusCoins: Int,
    val newCoinBalance: Int
)
