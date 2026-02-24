package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.model.ContentStatus
import com.ujereading.app.data.model.User
import com.ujereading.app.data.model.UserUpdateRequest
import com.ujereading.app.data.network.ActiveDay
import com.ujereading.app.data.network.ContentService
import com.ujereading.app.data.network.UserService
import com.ujereading.app.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import java.time.YearMonth
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val contentService: ContentService,
    private val userService: UserService
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()
    
    // Streak Calendar State
    private val _streakCalendarState = MutableStateFlow(StreakCalendarState())
    val streakCalendarState: StateFlow<StreakCalendarState> = _streakCalendarState

    init {
        loadProfile()
        loadStreakHistory()
    }

    fun loadProfile(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) _isRefreshing.value = true else _uiState.value = ProfileUiState.Loading
            
            try {
                // Trigger refresh in background
                launch { 
                     userRepository.refreshUser() 
                     // We could also fetch wallet separately if needed, but user data has coinBalance
                }
                
                // Observe local DB
                userRepository.getUser("me").collect { user ->
                    if (user != null) {
                         // Calculate reading hours from minutes
                        val readingHours = user.readingTimeMinutes / 60f
                        
                        _uiState.value = ProfileUiState.Success(
                            user = user,
                            readingStats = ReadingStats(
                                booksRead = user.booksRead,
                                coinBalance = user.coinBalance,
                                hoursRead = readingHours,
                                streakDays = user.currentStreak
                            ),
                            recentActivity = emptyList() // TODO: Fetch separate activity if needed
                        )
                    } else {
                         if (_uiState.value is ProfileUiState.Loading) {
                             // Keep loading or show empty? 
                             // Wait for refreshUser to populate
                         }
                    }
                }
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error(e.message ?: "Tidak dapat memuat profil")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun updateProfile(name: String, bio: String) {
        viewModelScope.launch {
            val result = userRepository.updateProfile(UserUpdateRequest(name, bio))
            if (result.isSuccess) {
                _snackbarEvent.emit("Profil berhasil diperbarui")
                // Flow collection will auto-update UI
            } else {
                _snackbarEvent.emit("Gagal memperbarui profil: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun uploadAvatar(context: android.content.Context, uri: android.net.Uri) {
        viewModelScope.launch {
            _snackbarEvent.emit("Mengunggah foto...")
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                if (bytes != null) {
                    val requestBody = okhttp3.RequestBody.create("image/*".toMediaTypeOrNull(), bytes)
                    val body = okhttp3.MultipartBody.Part.createFormData("avatar", "avatar.jpg", requestBody)

                    val response = userRepository.uploadAvatar(body)
                    if (response.isSuccess) {
                        _snackbarEvent.emit("Foto profil berhasi diperbarui")
                        loadProfile(true) 
                    } else {
                        _snackbarEvent.emit("Gagal mengunggah: ${response.exceptionOrNull()?.message}")
                    }
                } else {
                    _snackbarEvent.emit("Gagal membaca file gambar")
                }
            } catch (e: Exception) {
                 _snackbarEvent.emit("Error: ${e.message}")
            }
        }
    }

    private val _logoutEvent = MutableSharedFlow<Unit>()
    val logoutEvent = _logoutEvent.asSharedFlow()

    fun logout() {
        viewModelScope.launch {
            try {
                // Try to logout on server (optional - may fail if token expired)
                userService.getCurrentUser() // Check if we have valid session
            } catch (_: Exception) {
                // Ignore - we're logging out anyway
            }
            
            // Clear local auth data
            userRepository.clearLocalData()
            
            // Emit logout event for navigation
            _logoutEvent.emit(Unit)
        }
    }
    
    // Streak Calendar functions
    fun loadStreakHistory(yearMonth: YearMonth = YearMonth.now()) {
        viewModelScope.launch {
            _streakCalendarState.value = _streakCalendarState.value.copy(
                isLoading = true,
                currentMonth = yearMonth
            )
            
            try {
                val response = userService.getStreakHistory(
                    month = yearMonth.monthValue,
                    year = yearMonth.year
                )
                
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    _streakCalendarState.value = _streakCalendarState.value.copy(
                        isLoading = false,
                        currentStreak = data.currentStreak,
                        longestStreak = data.longestStreak,
                        activeDays = data.activeDays,
                        totalActiveDays = data.totalActiveDays
                    )
                } else {
                    _streakCalendarState.value = _streakCalendarState.value.copy(
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _streakCalendarState.value = _streakCalendarState.value.copy(
                    isLoading = false
                )
            }
        }
    }
    
    fun changeMonth(yearMonth: YearMonth) {
        loadStreakHistory(yearMonth)
    }
}

data class StreakCalendarState(
    val isLoading: Boolean = false,
    val currentMonth: YearMonth = YearMonth.now(),
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val activeDays: List<ActiveDay> = emptyList(),
    val totalActiveDays: Int = 0
)

data class ReadingStats(
    val booksRead: Int,
    val coinBalance: Int = 0,
    val hoursRead: Float,
    val streakDays: Int,
    val longestStreak: Int = 0
)

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    data class Success(
        val user: User,
        val readingStats: ReadingStats,
        val recentActivity: List<ActivityItem>
    ) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

data class ActivityItem(
    val id: String,
    val type: String,
    val title: String,
    val timestamp: String
)

