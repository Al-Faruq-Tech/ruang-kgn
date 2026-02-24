package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.local.NotificationEntity
import com.ujereading.app.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val repository: NotificationRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<NotificationsUiState>(NotificationsUiState.Loading)
    val uiState: StateFlow<NotificationsUiState> = _uiState
    
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    init {
        loadNotifications()
        
        viewModelScope.launch {
            repository.getNotifications().collect { items ->
                _uiState.value = if (items.isEmpty()) {
                    // Check if we already loaded and it's truly empty, or initial
                    if (_uiState.value is NotificationsUiState.Loading) NotificationsUiState.Empty else NotificationsUiState.Success(items)
                } else {
                    NotificationsUiState.Success(items)
                }
            }
        }
    }
    
    fun loadNotifications(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) _isRefreshing.value = true
            try {
                repository.refreshNotifications()
            } catch (e: Exception) {
                // Error handling handled by Flow usually showing old data
            } finally {
                _isRefreshing.value = false
            }
        }
    }
    
    fun markAsRead(id: String) {
        viewModelScope.launch {
            repository.markAsRead(id)
        }
    }
    
    fun markAllAsRead() {
        viewModelScope.launch {
            repository.markAllAsRead()
        }
    }
}

sealed class NotificationsUiState {
    object Loading : NotificationsUiState()
    object Empty : NotificationsUiState()
    data class Success(val notifications: List<NotificationEntity>) : NotificationsUiState()
}
