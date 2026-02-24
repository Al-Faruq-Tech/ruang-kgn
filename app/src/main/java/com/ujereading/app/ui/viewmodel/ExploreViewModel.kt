package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.model.Book
import com.ujereading.app.data.model.ContentStatus
import com.ujereading.app.data.model.ContentType
import com.ujereading.app.data.repository.BookRepository
import com.ujereading.app.data.repository.SocialRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val repository: BookRepository,
    private val socialRepository: SocialRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExploreUiState>(ExploreUiState.Loading)
    val uiState: StateFlow<ExploreUiState> = _uiState

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()
    
    init {
        // Observe database
        viewModelScope.launch {
            repository.allBooks.collect { books ->
                if (books.isNotEmpty()) {
                    _uiState.value = ExploreUiState.Success(
                        serials = books.filter { it.type == ContentType.SERIAL },
                        books = books.filter { it.type == ContentType.BOOK },
                        articles = books.filter { it.type == ContentType.ARTICLE },
                        posts = books.filter { it.type == ContentType.POST }
                    )
                } 
            }
        }
        
        loadExploreData()
    }

    fun likePost(postId: String) {
        viewModelScope.launch {
            try {
                // For MVP, "Like" behaves as "Add to Library/Collection"
                val result = repository.addToLibrary(postId)
                if (result.isSuccess) {
                     _snackbarEvent.emit("Ditambahkan ke Koleksi!")
                } else {
                     _snackbarEvent.emit("Gagal menambahkan: ${result.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Gagal menyukai: ${e.message}")
            }
        }
    }
    
    fun followAuthor(authorId: String) {
        viewModelScope.launch {
            val result = socialRepository.followAuthor(authorId)
            if (result.isSuccess) {
                _snackbarEvent.emit("Berhasil mengikuti penulis!")
            } else {
                _snackbarEvent.emit("Gagal mengikuti: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun loadExploreData(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) _isRefreshing.value = true 
            if (_uiState.value !is ExploreUiState.Success) {
                 _uiState.value = ExploreUiState.Loading
            }
            
            try {
                repository.getHomeFeed(forceRefresh = true)
                // Repository updates observable flow, which updates UI
            } catch (e: Exception) {
                if (_uiState.value !is ExploreUiState.Success) {
                    // Show error state instead of mock data
                    _uiState.value = ExploreUiState.Error(e.message ?: "Tidak dapat memuat data")
                } else {
                    // Already have cached data, just show error message
                    _snackbarEvent.emit("Gagal memperbarui: ${e.message}")
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}

sealed class ExploreUiState {
    object Loading : ExploreUiState()
    data class Success(
        val serials: List<Book>,
        val books: List<Book>,
        val articles: List<Book>,
        val posts: List<Book>
    ) : ExploreUiState()
    data class Error(val message: String) : ExploreUiState()
}
