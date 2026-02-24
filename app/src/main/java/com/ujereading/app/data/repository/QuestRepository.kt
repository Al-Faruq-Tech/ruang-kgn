package com.ujereading.app.data.repository

import com.ujereading.app.data.local.AchievementDao
import com.ujereading.app.data.local.AchievementEntity
import com.ujereading.app.data.local.QuestDao
import com.ujereading.app.data.local.QuestEntity
import com.ujereading.app.data.network.AchievementResponse
import com.ujereading.app.data.network.AchievementClaimResponse
import com.ujereading.app.data.network.QuestCompleteResponse
import com.ujereading.app.data.network.QuestService
import com.ujereading.app.data.network.StreakResponse
import com.ujereading.app.data.network.WeeklyChallengeResponse
import com.ujereading.app.data.network.LeaderboardResponse
import com.ujereading.app.ui.viewmodel.Achievement
import com.ujereading.app.ui.viewmodel.Quest
import com.ujereading.app.ui.viewmodel.WeeklyChallenge
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuestRepository @Inject constructor(
    private val questDao: QuestDao,
    private val achievementDao: AchievementDao,
    private val questService: QuestService
) {

    fun getDailyQuests(): Flow<List<Quest>> = questDao.getQuests("daily").map { entities ->
        entities.map { entity ->
            Quest(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                reward = entity.coinReward,
                progress = entity.currentProgress,
                target = entity.targetProgress,
                isCompleted = entity.isCompleted
            )
        }
    }

    suspend fun refreshDailyQuests() {
        try {
            val response = questService.getDailyQuests()
            if (response.isSuccessful && response.body() != null) {
                val quests = response.body()!!
                questDao.insertQuests(quests.map {
                    QuestEntity(
                        id = it.id,
                        title = it.title,
                        description = it.description,
                        type = "daily",
                        coinReward = it.reward,
                        currentProgress = it.progress,
                        targetProgress = it.target,
                        isCompleted = it.isCompleted
                    )
                })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    suspend fun getWeeklyChallenge(): Result<WeeklyChallengeResponse> {
        return try {
            val response = questService.getWeeklyChallenge()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("No weekly challenge found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun getStreak(): Result<StreakResponse> {
        return try {
            val response = questService.getStreak()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal memuat data streak"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun completeQuest(questId: String): Result<QuestCompleteResponse> {
        return try {
            val response = questService.completeQuest(questId)
            if (response.isSuccessful && response.body() != null) {
                 questDao.updateProgress(questId, 100, true)
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal menyelesaikan quest"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Achievements
    suspend fun getAchievements(): Result<List<AchievementResponse>> {
        return try {
            val response = questService.getAchievements()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal memuat achievements"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun refreshAchievements() {
        try {
            val response = questService.getAchievements()
            if (response.isSuccessful && response.body() != null) {
                val achievements = response.body()!!
                achievementDao.insertAchievements(achievements.map {
                    AchievementEntity(
                        id = it.id,
                        title = it.title,
                        description = it.description,
                        iconName = it.iconName,
                        category = "general",
                        coinReward = 0,
                        targetProgress = 1,
                        isUnlocked = it.isUnlocked
                    )
                })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    // Leaderboard
    suspend fun getLeaderboard(type: String): Result<LeaderboardResponse> {
        return try {
            val response = questService.getLeaderboard(type)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Gagal memuat leaderboard"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Claim Achievement
    suspend fun claimAchievement(achievementId: String): Result<AchievementClaimResponse> {
        return try {
            val response = questService.claimAchievement(achievementId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMsg = response.errorBody()?.string() ?: "Gagal mengklaim achievement"
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


