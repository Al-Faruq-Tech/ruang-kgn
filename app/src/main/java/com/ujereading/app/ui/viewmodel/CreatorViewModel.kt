package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.local.DraftDao
import com.ujereading.app.data.local.DraftEntity
import com.ujereading.app.data.network.ApiClient
import com.ujereading.app.data.network.CreatorService
import com.ujereading.app.data.network.CreatorStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class CreatorViewModel @Inject constructor(
    private val creatorService: CreatorService,
    private val draftDao: DraftDao,
    private val userPreferences: com.ujereading.app.data.local.UserPreferences
) : ViewModel() {
    private val _uiState = MutableStateFlow<CreatorUiState>(CreatorUiState.Loading)
    val uiState: StateFlow<CreatorUiState> = _uiState
    
    // Verification status
    private val _isVerified = MutableStateFlow(false)
    val isVerified: StateFlow<Boolean> = _isVerified
    
    private val _verificationStatus = MutableStateFlow<String?>(null)
    val verificationStatus: StateFlow<String?> = _verificationStatus
    
    private val _creatorType = MutableStateFlow<String?>(null)
    val creatorType: StateFlow<String?> = _creatorType
    
    // User profile data for settings
    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName
    
    private val _userBio = MutableStateFlow("")
    val userBio: StateFlow<String> = _userBio
    
    private val _userAvatarUrl = MutableStateFlow<String?>(null)
    val userAvatarUrl: StateFlow<String?> = _userAvatarUrl
    
    // Settings toggles
    private val _notifyNewComment = MutableStateFlow(true)
    val notifyNewComment: StateFlow<Boolean> = _notifyNewComment
    
    private val _notifyModerationStatus = MutableStateFlow(true)
    val notifyModerationStatus: StateFlow<Boolean> = _notifyModerationStatus
    
    private val _notifyNewReader = MutableStateFlow(false)
    val notifyNewReader: StateFlow<Boolean> = _notifyNewReader
    
    private val _autoSaveDraft = MutableStateFlow(true)
    val autoSaveDraft: StateFlow<Boolean> = _autoSaveDraft
    
    // Save status
    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving
    
    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage = _snackbarMessage.asSharedFlow()
    
    // Drafts from local database - filtered by current user
    val drafts = userPreferences.userId
        .flatMapLatest { userId ->
            if (userId.isNullOrEmpty()) {
                kotlinx.coroutines.flow.flowOf(emptyList())
            } else {
                draftDao.getDrafts(userId)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    // Published works from API
    private val _publishedWorks = MutableStateFlow<List<PublishedWork>>(emptyList())
    val publishedWorks: StateFlow<List<PublishedWork>> = _publishedWorks

    // Combined Activities (Recent Drafts + Published Works updates)
    val activities = combine(drafts, _publishedWorks) { draftList, workList ->
        val activitiesList = mutableListOf<DashboardActivity>()
        
        // Map drafts to activities
        draftList.forEach { draft ->
            activitiesList.add(
                DashboardActivity(
                    id = draft.id,
                    type = "draft",
                    title = if (draft.createdAt == draft.updatedAt) "Draft Dibuat" else "Draft Disimpan",
                    description = draft.title.ifBlank { "Tanpa Judul" },
                    timestamp = draft.updatedAt,
                    iconType = if (draft.createdAt == draft.updatedAt) "add" else "edit"
                )
            )
        }
        
        // Map works to activities
        // Note: Simple placeholder mapping for now as we don't parse date strings yet
        workList.take(3).forEach { work ->
            activitiesList.add(
                DashboardActivity(
                    id = work.id,
                    type = "published",
                    title = "Karya Terbit",
                    description = work.title,
                    timestamp = parseIsoTimestamp(work.createdAt),
                    iconType = "publish"
                )
            )
        }
        
        activitiesList.sortedByDescending { it.timestamp }.take(5)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        checkVerificationStatus()
        loadStats()
        loadPublishedWorks()
        loadUserProfile()
    }
    
    // Parse ISO 8601 timestamp to milliseconds
    private fun parseIsoTimestamp(isoString: String): Long {
        return try {
            if (isoString.isBlank()) return 0L
            val formatter = DateTimeFormatter.ISO_DATE_TIME
            val dateTime = ZonedDateTime.parse(isoString, formatter)
            dateTime.toInstant().toEpochMilli()
        } catch (e: Exception) {
            0L
        }
    }
    
    private fun loadUserProfile() {
        viewModelScope.launch {
            try {
                val response = ApiClient.userService.getCurrentUser()
                if (response.isSuccessful && response.body() != null) {
                    val userData = response.body()!!.data
                    _userName.value = userData.name
                    _userBio.value = userData.bio ?: ""
                    _userAvatarUrl.value = userData.avatarUrl
                }
            } catch (e: Exception) {
                // Keep default values on error
            }
        }
    }
    
    fun updateUserName(name: String) {
        _userName.value = name
    }
    
    fun updateUserBio(bio: String) {
        _userBio.value = bio
    }
    
    fun updateNotifyNewComment(value: Boolean) {
        _notifyNewComment.value = value
    }
    
    fun updateNotifyModerationStatus(value: Boolean) {
        _notifyModerationStatus.value = value
    }
    
    fun updateNotifyNewReader(value: Boolean) {
        _notifyNewReader.value = value
    }
    
    fun updateAutoSaveDraft(value: Boolean) {
        _autoSaveDraft.value = value
    }
    
    fun saveProfile() {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                val response = ApiClient.userService.updateProfile(
                    com.ujereading.app.data.network.UpdateProfileRequest(
                        name = _userName.value,
                        bio = _userBio.value,
                        avatarUrl = null // Not updating avatar here yet
                    )
                )
                if (response.isSuccessful) {
                    _snackbarMessage.emit("Profil berhasil disimpan")
                } else {
                    _snackbarMessage.emit("Gagal menyimpan profil")
                }
            } catch (e: Exception) {
                _snackbarMessage.emit("Gagal menyimpan: ${e.message}")
            } finally {
                _isSaving.value = false
            }
        }
    }
    
    private fun checkVerificationStatus() {
        viewModelScope.launch {
            try {
                val response = ApiClient.userService.getVerificationStatus()
                if (response.isSuccessful && response.body() != null) {
                    val status = response.body()!!
                    _isVerified.value = status.canWrite
                    _verificationStatus.value = status.certificationStatus
                    _creatorType.value = status.creatorType
                }
            } catch (e: Exception) {
                _isVerified.value = false
            }
        }
    }

    fun loadStats() {
        viewModelScope.launch {
            _uiState.value = CreatorUiState.Loading
            try {
                val response = creatorService.getStats()
                if (response.isSuccessful && response.body() != null) {
                    _uiState.value = CreatorUiState.Success(response.body()!!)
                } else {
                    // Check if it's a verification error (403)
                    if (response.code() == 403) {
                        _isVerified.value = false
                    }
                    // Fallback to empty stats instead of showing error
                    _uiState.value = CreatorUiState.Success(
                        CreatorStats(
                            totalViews = 0,
                            totalBooks = 0,
                            totalEarnings = 0,
                            averageRating = 0f
                        )
                    )
                }
            } catch (e: Exception) {
                // Fallback to empty stats on network error
                _uiState.value = CreatorUiState.Success(
                    CreatorStats(
                        totalViews = 0,
                        totalBooks = 0,
                        totalEarnings = 0,
                        averageRating = 0f
                    )
                )
            }
        }
    }
    
    private fun loadPublishedWorks() {
        viewModelScope.launch {
            try {
                val response = creatorService.getContent()
                if (response.isSuccessful && response.body() != null) {
                    _publishedWorks.value = response.body()!!.map { map ->
                        PublishedWork(
                            id = map["id"]?.toString() ?: "",
                            title = map["title"]?.toString() ?: "",
                            coverUrl = map["coverUrl"]?.toString(),
                            contentType = map["contentType"]?.toString() ?: "POST",
                            totalChapters = (map["totalChapters"] as? Number)?.toInt() ?: 0,
                            totalReaders = (map["totalReaders"] as? Number)?.toInt() ?: 0,
                            rating = (map["rating"] as? Number)?.toFloat() ?: 0f,
                            createdAt = map["createdAt"]?.toString() ?: "",
                            moderationStatus = map["moderationStatus"]?.toString() ?: "pending",
                            rejectionReason = map["rejectionReason"]?.toString(),
                            updatedAt = map["updatedAt"]?.toString() ?: "",
                            totalComments = (map["totalComments"] as? Number)?.toInt() ?: 0
                        )
                    }
                }
            } catch (e: Exception) {
                // Keep empty list on error
            }
        }
    }
    
    fun deleteDraft(draftId: String) {
        viewModelScope.launch {
            draftDao.deleteDraft(draftId)
        }
    }

    fun deleteContent(contentId: String) {
        viewModelScope.launch {
            try {
                val response = creatorService.deleteContent(contentId)
                if (response.isSuccessful) {
                    // Refresh list or remove locally
                    val currentList = _publishedWorks.value.toMutableList()
                    currentList.removeAll { it.id == contentId }
                    _publishedWorks.value = currentList
                    
                    // Also refresh stats as they might change
                    loadStats()
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}

data class PublishedWork(
    val id: String,
    val title: String,
    val coverUrl: String?,
    val contentType: String,
    val totalChapters: Int,
    val totalReaders: Int,
    val rating: Float,
    val createdAt: String,
    val moderationStatus: String = "pending",
    val rejectionReason: String? = null,
    val updatedAt: String = "",
    val totalComments: Int = 0
)

sealed class CreatorUiState {
    object Loading : CreatorUiState()
    data class Success(val stats: CreatorStats) : CreatorUiState()
    data class Error(val message: String) : CreatorUiState()
}

data class DashboardActivity(
    val id: String,
    val type: String,
    val title: String,
    val description: String,
    val timestamp: Long,
    val iconType: String
)
