package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.network.ChapterRequest
import com.ujereading.app.data.network.CreatorService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WritePartViewModel @Inject constructor(
    private val creatorService: CreatorService,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val bookId: String = savedStateHandle["storyId"] ?: ""
    private val partNumber: Int = savedStateHandle.get<String?>("partNumber")?.toIntOrNull() ?: 1
    private var chapterId: String? = savedStateHandle["chapterId"] // If editing existing chapter

    private val _uiState = MutableStateFlow(WritePartUiState())
    val uiState: StateFlow<WritePartUiState> = _uiState

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    private val _navigationEvent = MutableSharedFlow<WritePartNavEvent>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    fun updateTitle(title: String) {
        _uiState.value = _uiState.value.copy(title = title)
    }

    fun updateContent(content: String) {
        val wordCount = content.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }.size
        _uiState.value = _uiState.value.copy(content = content, wordCount = wordCount)
    }

    fun saveDraft() {
        submitChapter(status = "draft")
    }

    fun publish() {
        submitChapter(status = "published")
    }

    private fun submitChapter(status: String) {
        if (bookId.isEmpty()) {
            viewModelScope.launch { _snackbarEvent.emit("Error: Book ID missing") }
            return
        }
        
        val currentState = _uiState.value
        if (currentState.title.isBlank() || currentState.content.isBlank()) {
             viewModelScope.launch { _snackbarEvent.emit("Title and content cannot be empty") }
             return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(isLoading = true)
            try {
                val request = ChapterRequest(
                    title = currentState.title,
                    content = currentState.content,
                    chapterNumber = partNumber,
                    status = status
                )

                val response = if (chapterId == null) {
                    creatorService.storeChapter(bookId, request)
                } else {
                    creatorService.updateChapter(bookId, chapterId!!, request)
                }

                if (response.isSuccessful && response.body() != null) {
                    val result = response.body()!!
                    chapterId = result.id // Update ID if just created
                    
                    val msg = if (status == "published") "Chapter published!" else "Draft saved"
                    _snackbarEvent.emit(msg)
                    
                    if (status == "published") {
                        _navigationEvent.emit(WritePartNavEvent.NavigateBack)
                    }
                } else {
                    _snackbarEvent.emit("Failed: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Error: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
}

data class WritePartUiState(
    val title: String = "",
    val content: String = "",
    val wordCount: Int = 0,
    val isLoading: Boolean = false
)

sealed class WritePartNavEvent {
    object NavigateBack : WritePartNavEvent()
}
