package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.local.SearchHistoryDao
import com.ujereading.app.data.local.SearchHistoryEntity
import com.ujereading.app.data.model.Book
import com.ujereading.app.data.network.ContentService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: com.ujereading.app.data.repository.BookRepository,
    private val searchHistoryDao: SearchHistoryDao
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState

    val recentSearches = searchHistoryDao.getRecentSearches()

    fun performSearch(query: String) {
        if (query.isBlank()) {
            _uiState.value = SearchUiState.Idle
            return
        }

        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            
            val result = repository.searchBooks(query)
            
            if (result.isSuccess) {
                val books = result.getOrDefault(emptyList())
                if (books.isEmpty()) {
                    _uiState.value = SearchUiState.Empty("Tidak ditemukan hasil untuk '$query'")
                } else {
                    _uiState.value = SearchUiState.Success(books)
                }
            } else {
                _uiState.value = SearchUiState.Error("Terjadi kesalahan koneksi")
            }
        }
    }
    
    fun saveSearch(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            searchHistoryDao.insertSearch(SearchHistoryEntity(query, System.currentTimeMillis()))
        }
    }
    
    fun deleteSearch(query: String) {
        viewModelScope.launch {
            searchHistoryDao.deleteSearch(query)
        }
    }
    
    fun clearHistory() {
        viewModelScope.launch {
            searchHistoryDao.clearAll()
        }
    }
}

sealed class SearchUiState {
    object Idle : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val books: List<Book>) : SearchUiState()
    data class Empty(val message: String) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}
