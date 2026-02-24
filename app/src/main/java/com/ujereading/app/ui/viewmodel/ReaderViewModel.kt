package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.model.Chapter
import com.ujereading.app.data.network.ContentService
import com.ujereading.app.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val repository: com.ujereading.app.data.repository.BookmarkRepository,
    private val userRepository: com.ujereading.app.data.repository.UserRepository,
    private val contentService: ContentService,
    private val userPreferences: com.ujereading.app.data.local.UserPreferences
) : ViewModel() {
    
    // User Preferences
    val fontSize = userPreferences.readingFontSize.stateIn(
        viewModelScope, 
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000), 
        18f
    )
    
    val theme = userPreferences.readingTheme.stateIn(
        viewModelScope,
        kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5000),
        "system" // system, light, dark
    )
    
    private val _uiState = MutableStateFlow<ReaderUiState>(ReaderUiState.Loading)
    val uiState: StateFlow<ReaderUiState> = _uiState

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    private var currentBookId: String = ""
    private var currentChapterIndex: Int = 0
    private var chaptersList: List<Chapter> = emptyList()
    
    // Reading time tracking
    private var heartbeatJob: Job? = null
    
    // Exposed chapters for chapter selection dialog
    private val _chapters = MutableStateFlow<List<Chapter>>(emptyList())
    val chapters: StateFlow<List<Chapter>> = _chapters
    
    private var currentLibraryItemId: String? = null
    
    fun startReadingTimer() {
        heartbeatJob?.cancel()
        heartbeatJob = viewModelScope.launch {
            // Initial Ping to Start Session
            try {
                // Initial delay to avoid spamming if user opens/closes quickly
                delay(5000) 
                userRepository.sendHeartbeat()
                
                // Ticker Loop
                while (isActive) {
                    delay(60_000) // 1 minute
                    val result = userRepository.sendHeartbeat()
                    // Optional: Update local UI stats if server returns totalMinutes
                    // but ReaderUiState doesn't show reading time, so we just persist it.
                }
            } catch (e: Exception) {
                // Silent fail, loop breaks
            }
        }
    }
    
    fun stopReadingTimer() {
        heartbeatJob?.cancel()
        viewModelScope.launch {
            try {
                // Send final heartbeat to capture the session end
                userRepository.sendHeartbeat()
                // Then refresh user data
                userRepository.refreshUser()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Bookmarks Map: ChapterID -> BookmarkItem
    private val _bookmarks = MutableStateFlow<Map<String, com.ujereading.app.data.model.BookmarkItem>>(emptyMap())

    fun loadBook(bookId: String, startChapter: Int = 1, type: String = "book") {
        currentBookId = bookId
        viewModelScope.launch {
            _uiState.value = ReaderUiState.Loading
            try {
                // Fetch bookmarks first
                launch {
                    try {
                        val bookmarksResp = contentService.getBookmarks(bookId)
                        if (bookmarksResp.isSuccessful && bookmarksResp.body() != null) {
                            val bookmarkMap = bookmarksResp.body()!!.associateBy { it.chapterId }
                            _bookmarks.value = bookmarkMap
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // Fetch Library Item ID (for progress)
                launch {
                    try {
                        val libResp = contentService.getUserLibrary()
                        if (libResp.isSuccessful && libResp.body() != null) {
                            val item = libResp.body()!!.find { it.bookId == bookId }
                            if (item != null) {
                                currentLibraryItemId = item.id
                            } else {
                                // Not in library, add it
                                val addResp = bookRepository.addToLibrary(bookId)
                                if (addResp.isSuccess) {
                                    currentLibraryItemId = addResp.getOrNull()?.id
                                }
                            }
                        }
                    } catch (_: Exception) {}
                }
                
                if (type == "article") {
                    // Handle article loading (single chapter from synopsis)
                    val bookResp = contentService.getBookDetail(bookId)
                    if (bookResp.isSuccessful && bookResp.body() != null) {
                        val book = bookResp.body()!!.toBook()
                        val content = book.synopsis.ifEmpty { "Konten artikel tidak tersedia." }
                        
                        val fakeChapter = Chapter(
                            id = "art_${book.id}",
                            contentId = book.id,
                            title = book.title,
                            sequenceNumber = 1,
                            isLocked = false,
                            coinPrice = 0,
                            content = content
                        )
                        
                        chaptersList = listOf(fakeChapter)
                        _chapters.value = chaptersList
                        currentChapterIndex = 0
                        
                        _uiState.value = ReaderUiState.Success(
                            contentTitle = book.title,
                            chapterTitle = book.title,
                            content = content,
                            currentChapter = 1,
                            totalChapters = 1
                        )
                    } else {
                        _uiState.value = ReaderUiState.Error("Gagal memuat artikel")
                    }
                } else {
                    // Load Chapters
                    bookRepository.getChapters(bookId).collect { chapters ->
                         chaptersList = chapters
                         _chapters.value = chapters
                         
                         if (chapters.isEmpty()) {
                             _uiState.value = ReaderUiState.Error("Buku ini belum memiliki chapter untuk dibaca")
                             return@collect
                         }
                         
                         // Determine start index (0-based)
                         val initialIndex = if (startChapter > 0 && startChapter <= chapters.size) startChapter - 1 else 0
                         loadChapter(initialIndex)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = ReaderUiState.Error(e.message ?: "Tidak dapat terhubung ke server")
            }
        }
    }

    private fun loadChapter(index: Int, bookTitle: String? = null) {
        if (index < 0 || index >= chaptersList.size) return
        
        currentChapterIndex = index
        val chapter = chaptersList[index]
        
        viewModelScope.launch {
            try {
                // Use Repository to support offline mode
                bookRepository.getChapterContent(currentBookId, chapter.id).collect { cachedChapter ->
                    if (cachedChapter != null) {
                         val content = cachedChapter.content ?: "Konten tidak tersedia"
                         
                         val currentState = _uiState.value
                         val title = if (currentState is ReaderUiState.Success) currentState.contentTitle else (bookTitle ?: "Buku")

                         _uiState.value = ReaderUiState.Success(
                            contentTitle = title,
                            chapterTitle = chapter.title,
                            content = content,
                            currentChapter = index + 1,
                            totalChapters = chaptersList.size,
                            isLocked = chapter.isLocked,
                            coinPrice = chapter.coinPrice
                        )
                    } else {
                         _snackbarEvent.emit("Konten belum diunduh dan Anda mungkin offline")
                    }
                }
                
                checkBookmarkStatus(currentBookId, chapter.id)
            } catch (e: Exception) {
                _snackbarEvent.emit("Gagal memuat chapter: ${e.message}")
            }
        }
    }

    fun nextChapter() {
        if (currentChapterIndex < chaptersList.size - 1) {
            loadChapter(currentChapterIndex + 1)
        }
    }

    fun previousChapter() {
        if (currentChapterIndex > 0) {
            loadChapter(currentChapterIndex - 1)
        }
    }
    
    fun goToChapter(index: Int) {
        if (index in 0 until chaptersList.size) {
            loadChapter(index)
        }
    }

    fun updateProgress(progress: Float) {
        viewModelScope.launch {
            try {
                if (currentChapterIndex in chaptersList.indices) {
                    val chapter = chaptersList[currentChapterIndex]
                    val libId = currentLibraryItemId
                    if (libId != null) {
                        bookRepository.updateProgress(libId, chapter.sequenceNumber, progress)
                    }
                    // If libId is null, user hasn't been added to library yet - progress not tracked
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun toggleBookmark() {
        val currentChapter = chaptersList.getOrNull(currentChapterIndex) ?: return
        
        viewModelScope.launch {
            val bookId = currentBookId
            val chapterId = currentChapter.id
            
            try {
                val currentBookmarks = _bookmarks.value.toMutableMap()
                val existingBookmark = currentBookmarks[chapterId]
                
                if (existingBookmark != null) {
                     // Delete
                     try {
                         val response = contentService.deleteBookmark(existingBookmark.id)
                         if (response.isSuccessful) {
                             _snackbarEvent.emit("Bookmark dihapus")
                             currentBookmarks.remove(chapterId)
                             _bookmarks.value = currentBookmarks
                             _isBookmarked.value = false
                         } else {
                             _snackbarEvent.emit("Gagal menghapus bookmark")
                         }
                     } catch (e: Exception) {
                        _snackbarEvent.emit("Error: ${e.message}")
                     }
                } else {
                    // Add
                    val response = contentService.createBookmark(
                        com.ujereading.app.data.model.BookmarkRequest(
                            bookId = bookId,
                            chapterId = chapterId,
                            position = 0,
                            text = "Chapter Bookmark"
                        )
                    )
                    if (response.isSuccessful && response.body() != null) {
                        _snackbarEvent.emit("Ditambahkan ke Bookmark")
                        val newBookmark = response.body()!!
                        currentBookmarks[chapterId] = newBookmark
                        _bookmarks.value = currentBookmarks
                        _isBookmarked.value = true
                    } else {
                        _snackbarEvent.emit("Gagal menyimpan bookmark")
                    }
                }
            } catch (e: Exception) {
                 _snackbarEvent.emit("Error: ${e.message}")
            }
        }
    }

    private val _finishSuccess = MutableSharedFlow<Unit>()
    val finishSuccess = _finishSuccess.asSharedFlow()

    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked

    private fun checkBookmarkStatus(bookId: String, chapterId: String) {
        viewModelScope.launch {
            // Check based on loaded bookmarks
            _isBookmarked.value = _bookmarks.value.containsKey(chapterId)
        }
    }
    
    fun finishReading() {
        viewModelScope.launch {
            try {
                val response = contentService.finishBook(currentBookId)
                if (response.isSuccessful) {
                    _finishSuccess.emit(Unit)
                } else {
                    _snackbarEvent.emit("Gagal: ${response.code()} ${response.message()}")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Error: ${e.message}")
            }
        }
    }
    fun saveFontSize(size: Float) {
        viewModelScope.launch {
            userPreferences.setReadingFontSize(size)
        }
    }
    
    fun saveTheme(theme: String) {
        viewModelScope.launch {
            userPreferences.setReadingTheme(theme)
        }
    }
    
    override fun onCleared() {
        super.onCleared()
        heartbeatJob?.cancel()
    }
}

sealed class ReaderUiState {
    object Loading : ReaderUiState()
    data class Success(
        val contentTitle: String,
        val chapterTitle: String,
        val content: String,
        val currentChapter: Int,
        val totalChapters: Int,
        val isLocked: Boolean = false,
        val coinPrice: Int = 0
    ) : ReaderUiState()
    data class Error(val message: String) : ReaderUiState()
}
