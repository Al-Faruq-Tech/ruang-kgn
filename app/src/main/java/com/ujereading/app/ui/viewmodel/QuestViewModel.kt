package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.repository.QuestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import com.ujereading.app.ui.viewmodel.Quest
import com.ujereading.app.ui.viewmodel.Achievement
import com.ujereading.app.ui.viewmodel.WeeklyChallenge
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QuestViewModel @Inject constructor(
    private val questRepository: QuestRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<QuestUiState>(QuestUiState.Loading)
    val uiState: StateFlow<QuestUiState> = _uiState

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing
    
    // Streak data
    private val _currentStreak = MutableStateFlow(0)
    val currentStreak: StateFlow<Int> = _currentStreak
    
    // Reset time countdown
    private val _hoursUntilReset = MutableStateFlow(12)
    val hoursUntilReset: StateFlow<Int> = _hoursUntilReset

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    init {
        loadQuests()
        calculateResetTime()
        
        // Observe local data
        viewModelScope.launch {
            questRepository.getDailyQuests().collect { dailyQuests ->
                 val currentState = _uiState.value
                 if (currentState is QuestUiState.Success) {
                     _uiState.value = currentState.copy(dailyQuests = dailyQuests)
                 }
            }
        }
    }
    
    private fun calculateResetTime() {
        viewModelScope.launch {
            // Calculate hours until midnight (quest reset)
            val now = java.util.Calendar.getInstance()
            val midnight = java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.DAY_OF_MONTH, 1)
                set(java.util.Calendar.HOUR_OF_DAY, 0)
                set(java.util.Calendar.MINUTE, 0)
                set(java.util.Calendar.SECOND, 0)
            }
            val millisUntilMidnight = midnight.timeInMillis - now.timeInMillis
            _hoursUntilReset.value = (millisUntilMidnight / (1000 * 60 * 60)).toInt()
        }
    }

    fun loadQuests(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) _isRefreshing.value = true
            
            try {
                // Load all data in parallel
                val dailyDeferred = async { questRepository.refreshDailyQuests() }
                val weeklyDeferred = async { questRepository.getWeeklyChallenge() }
                val achievementsDeferred = async { questRepository.getAchievements() }
                val streakDeferred = async { questRepository.getStreak() }
                
                dailyDeferred.await()
                val weeklyResult = weeklyDeferred.await()
                val achievementsResult = achievementsDeferred.await()
                val streakResult = streakDeferred.await()
                
                // Update streak
                streakResult.onSuccess { streak ->
                    _currentStreak.value = streak.currentStreak
                }
                
                // Get daily quests from flow
                kotlinx.coroutines.delay(300)
                
                val currentQuests = (_uiState.value as? QuestUiState.Success)?.dailyQuests ?: emptyList()
                
                _uiState.value = QuestUiState.Success(
                    totalCoins = 0,
                    streakDays = streakResult.getOrNull()?.currentStreak ?: 0,
                    streakStatus = streakResult.getOrNull()?.streakStatus ?: "new",
                    weeklyChallenge = weeklyResult.getOrNull()?.let {
                        WeeklyChallenge(
                            id = it.id,
                            title = it.title,
                            target = it.target,
                            progress = it.progress,
                            reward = "Mystery Box",
                            daysRemaining = it.daysRemaining,
                            isCompleted = it.isCompleted
                        )
                    },
                    dailyQuests = currentQuests,
                    achievements = achievementsResult.getOrNull()?.map {
                        Achievement(
                            id = it.id,
                            title = it.title,
                            description = it.description,
                            isUnlocked = it.isUnlocked,
                            iconName = it.iconName,
                            progress = it.progress ?: 0,
                            target = it.target ?: 1
                        )
                    } ?: emptyList()
                )
                
            } catch (e: Exception) {
                if (_uiState.value is QuestUiState.Loading) {
                    _uiState.value = QuestUiState.Error(e.message ?: "Tidak dapat terhubung ke server")
                }
            }
            
            _isRefreshing.value = false
        }
    }
    
    fun completeQuest(questId: String) {
        viewModelScope.launch {
            val result = questRepository.completeQuest(questId)
            if (result.isSuccess) {
                val response = result.getOrNull()
                _snackbarEvent.emit("Selamat! Anda mendapat ${response?.rewardEarned} Biji Kopi!")
                
                // Show claim animation
                val currentState = _uiState.value
                if (currentState is QuestUiState.Success) {
                    val quest = currentState.dailyQuests.find { it.id == questId }
                    
                    if (quest != null) {
                        // Update daily quest status locally
                        val updatedQuests = currentState.dailyQuests.map {
                             if (it.id == questId) it.copy(isCompleted = true) else it
                        }
                        
                        _uiState.value = currentState.copy(
                            dailyQuests = updatedQuests,
                            claimedQuest = quest,
                            rewardEarned = response?.rewardEarned
                        )
                    } else if (currentState.weeklyChallenge?.id == questId) {
                        // Update weekly challenge status locally
                        val updatedWeekly = currentState.weeklyChallenge.copy(isCompleted = true)
                        
                        // Create a temporary quest object for the animation
                        val weeklyQuest = Quest(
                            id = updatedWeekly.id,
                            title = updatedWeekly.title,
                            description = "Tantangan Mingguan",
                            reward = 0, // Value not used for animation title
                            progress = updatedWeekly.progress,
                            target = updatedWeekly.target,
                            isCompleted = true
                        )
                        
                        _uiState.value = currentState.copy(
                            weeklyChallenge = updatedWeekly,
                            claimedQuest = weeklyQuest,
                            rewardEarned = response?.rewardEarned
                        )
                        
                        // Also trigger a full refresh in background to sync everything
                        loadQuests(isRefresh = true)
                    }
                }
            } else {
                _snackbarEvent.emit("Gagal menyelesaikan quest: ${result.exceptionOrNull()?.message}")
            }
        }
    }
    
    fun clearClaimedQuest() {
        val currentState = _uiState.value
        if (currentState is QuestUiState.Success) {
            _uiState.value = currentState.copy(claimedQuest = null, rewardEarned = null)
        }
    }
    
    fun claimAchievement(achievementId: String) {
        viewModelScope.launch {
            val result = questRepository.claimAchievement(achievementId)
            if (result.isSuccess) {
                val response = result.getOrNull()
                _snackbarEvent.emit("🏆 Pencapaian diklaim! +${response?.bonusCoins ?: 0} Biji Kopi")
                
                // Refresh achievements to update UI
                loadQuests(isRefresh = true)
            } else {
                _snackbarEvent.emit("Gagal mengklaim pencapaian: ${result.exceptionOrNull()?.message}")
            }
        }
    }
}

