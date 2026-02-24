package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.model.UserLibraryItem
import com.ujereading.app.data.network.ContentService
import com.ujereading.app.data.network.QueueService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val contentService: ContentService,
    private val queueService: QueueService
) : ViewModel() {
    private val _uiState = MutableStateFlow<LibraryUiState>(LibraryUiState.Loading)
    val uiState: StateFlow<LibraryUiState> = _uiState

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent: SharedFlow<String> = _snackbarEvent.asSharedFlow()

    private var allItems: List<UserLibraryItem> = emptyList()
    private var currentQuery: String = ""
    private var currentFilter: String = "Semua"

    init {
        loadLibrary()
    }

    fun loadLibrary(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) _isRefreshing.value = true else _uiState.value = LibraryUiState.Loading
            try {
                val response = contentService.getUserLibrary()
                
                if (response.isSuccessful && response.body() != null) {
                    allItems = response.body()!!
                    applyFilters()
                } else {
                    _uiState.value = LibraryUiState.Error("Gagal memuat perpustakaan: ${response.code()}")
                }
            } catch (e: Exception) {
                _uiState.value = LibraryUiState.Error(e.message ?: "Tidak dapat terhubung ke server")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun searchBooks(query: String) {
        currentQuery = query
        applyFilters()
    }

    fun filterByStatus(status: String) {
        currentFilter = status
        applyFilters()
    }

    private fun applyFilters() {
        val filteredList = allItems.filter { item ->
            item.title.contains(currentQuery, ignoreCase = true) || 
            item.authorName.contains(currentQuery, ignoreCase = true)
        }

        // Collection: Shows SHELVED (default), READING, and FINISHED
        // Borrowed: BORROWED
        // Queue: QUEUED
        // History: FINISHED

        _uiState.value = LibraryUiState.Success(
            collection = filteredList.filter { 
                it.status == "COLLECTION" || 
                it.status == "READING" || 
                it.status == "FINISHED" ||
                it.status == "SHELVED" ||
                it.status == null // Fallback
            },
            borrowed = filteredList.filter { it.status == "BORROWED" },
            queue = filteredList.filter { it.status == "QUEUED" || it.status == "QUEUE" },
            history = filteredList.filter { it.status == "HISTORY" || it.status == "FINISHED" }
        )
    }

    fun removeFromQueue(bookId: String) {
        viewModelScope.launch {
            try {
                val response = queueService.leaveQueue(bookId)
                if (response.isSuccessful) {
                    loadLibrary()
                }
            } catch (e: Exception) {
                // Could emit error event here
            }
        }
    }
    
    fun jumpQueue(bookId: String) {
        viewModelScope.launch {
             try {
                val response = queueService.skipQueue(bookId)
                if (response.isSuccessful) {
                    _snackbarEvent.emit("Berhasil melompati antrean!")
                    loadLibrary() // Refresh list to show new status (Reading/Available)
                } else {
                    _snackbarEvent.emit("Gagal melompati antrean: ${response.message()}")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Terjadi kesalahan: ${e.message}")
            }
        }
    }
}

sealed class LibraryUiState {
    object Loading : LibraryUiState()
    data class Success(
        val collection: List<UserLibraryItem>,
        val borrowed: List<UserLibraryItem>,
        val queue: List<UserLibraryItem>,
        val history: List<UserLibraryItem>
    ) : LibraryUiState()
    data class Error(val message: String) : LibraryUiState()
}
