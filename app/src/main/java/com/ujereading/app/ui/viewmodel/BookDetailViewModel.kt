package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.model.Book
import com.ujereading.app.data.model.Chapter
import com.ujereading.app.data.model.QueueStatusResponse
import com.ujereading.app.data.model.UserLibraryItem
import com.ujereading.app.data.network.ContentService
import com.ujereading.app.data.network.QueueService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookDetailViewModel @Inject constructor(
    private val contentService: ContentService,
    private val queueService: QueueService,
    private val socialRepository: com.ujereading.app.data.repository.SocialRepository,
    private val userRepository: com.ujereading.app.data.repository.UserRepository,
    private val bookRepository: com.ujereading.app.data.repository.BookRepository,
    private val reportService: com.ujereading.app.data.network.ReportService
) : ViewModel() {
    private val _uiState = MutableStateFlow<BookDetailUiState>(BookDetailUiState.Loading)
    val uiState: StateFlow<BookDetailUiState> = _uiState

    private val _userCoins = MutableStateFlow(0)
    val userCoins: StateFlow<Int> = _userCoins
    
    private val _isBookmarked = MutableStateFlow(false)
    val isBookmarked: StateFlow<Boolean> = _isBookmarked
    // Track the specific bookmark item for deletion
    private var currentBookmarkItem: com.ujereading.app.data.model.BookmarkItem? = null
    
    // NEW: Reading Progress
    private val _readingProgress = MutableStateFlow<ReadingProgressInfo?>(null)
    val readingProgress: StateFlow<ReadingProgressInfo?> = _readingProgress
    
    // NEW: Similar Books
    private val _similarBooks = MutableStateFlow<List<Book>>(emptyList())
    val similarBooks: StateFlow<List<Book>> = _similarBooks
    
    // NEW: Author Info
    private val _authorInfo = MutableStateFlow<AuthorInfo?>(null)
    val authorInfo: StateFlow<AuthorInfo?> = _authorInfo
    
    // NEW: Is Following Author
    private val _isFollowingAuthor = MutableStateFlow(false)
    val isFollowingAuthor: StateFlow<Boolean> = _isFollowingAuthor
    
    // NEW: User's Rating
    private val _userRating = MutableStateFlow(0)
    val userRating: StateFlow<Int> = _userRating

    // NEW: In Wishlist state
    private val _isInWishlist = MutableStateFlow(false)
    val isInWishlist: StateFlow<Boolean> = _isInWishlist

    // NEW: Download Status
    private val _downloadStatus = MutableStateFlow<com.ujereading.app.data.repository.DownloadStatus?>(null)
    val downloadStatus: StateFlow<com.ujereading.app.data.repository.DownloadStatus?> = _downloadStatus

    init {
        // Load user coin balance - refresh first then get from cache
        viewModelScope.launch {
            try {
                // Refresh from API to get latest balance
                val user = userRepository.refreshUser()
                if (user != null) {
                    _userCoins.value = user.coinBalance
                }
                // Collect from cache which now has latest data
                userRepository.getUser("me").collect { user ->
                    if (user != null) {
                        _userCoins.value = user.coinBalance
                    }
                }
            } catch (e: Exception) {
                // Fallback to cached user data
                userRepository.getUser("me").collect { user ->
                    _userCoins.value = user?.coinBalance ?: 0
                }
            }
        }
    }



    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    fun loadBook(bookId: String) {
        viewModelScope.launch {
            _uiState.value = BookDetailUiState.Loading
            try {
                coroutineScope {
                    val bookDeferred = async { contentService.getBookDetail(bookId) }
                    val chaptersDeferred = async { contentService.getChapters(bookId) }
                    val queueDeferred = async { 
                        try { queueService.getQueueStatus(bookId) }
                        catch (_: Exception) { null }
                    }
                    val libraryDeferred = async {
                        try { contentService.getUserLibrary() }
                        catch (_: Exception) { null }
                    }
                    
                    val bookResp = bookDeferred.await()
                    val chaptersResp = chaptersDeferred.await()
                    val queueResp = queueDeferred.await()
                    val libraryResp = libraryDeferred.await()

                    // Check bookmark status
                    launch {
                        try {
                            val bookmarksResp = contentService.getBookmarks(bookId)
                            if (bookmarksResp.isSuccessful && bookmarksResp.body()?.isNotEmpty() == true) {
                                // For Detail screen, we just care if ANY bookmark exists. 
                                // Ideally we pick the one matching current progress, but for now just pick the first one as "active"
                                val bookmarks = bookmarksResp.body()!!
                                _isBookmarked.value = true
                                currentBookmarkItem = bookmarks.firstOrNull()
                            }
                        } catch (_: Exception) {}
                    }
                    
                    if (bookResp.isSuccessful && bookResp.body() != null) {
                        val book = bookResp.body()!!.toBook()
                        
                        // Find reading progress for this book
                        val libraryItem = libraryResp?.body()?.find { it.bookId == bookId }
                        if (libraryItem != null && libraryItem.progress > 0) {
                            _readingProgress.value = ReadingProgressInfo(
                                progress = libraryItem.progress,
                                currentChapter = libraryItem.currentChapter,
                                lastReadAt = libraryItem.lastReadAt
                            )
                        }
                        
                        // Load similar books in background
                        loadSimilarBooks(book.tags.firstOrNull() ?: "fiction", bookId)
                        
                        // Load author info
                        loadAuthorInfo(book.authorId, book.authorName)
                        
                        _uiState.value = BookDetailUiState.Success(
                            book = book,
                            chapters = chaptersResp.body() ?: emptyList(),
                            queueStatus = queueResp?.body()
                        )
                    } else {
                        _uiState.value = BookDetailUiState.Error("Gagal memuat buku")
                    }
                    
                    // Refresh user data to ensure latest coin balance
                    val latestUser = userRepository.refreshUser()
                    if (latestUser != null) {
                        _userCoins.value = latestUser.coinBalance
                    }
                }
            } catch (e: Exception) {
                _uiState.value = BookDetailUiState.Error(e.message ?: "Tidak dapat terhubung ke server")
            }
        }
    }
    
    private fun loadSimilarBooks(genre: String, excludeId: String) {
        viewModelScope.launch {
            try {
                val response = contentService.getExploreFeed()
                if (response.isSuccessful && response.body() != null) {
                    val allBooks = (response.body()!!.featured + response.body()!!.trending)
                        .distinctBy { it.id }
                        .filter { it.id != excludeId }
                        .shuffled() // Shuffle to avoid "same books everywhere" feeling
                        .take(6)
                        .map { it.toBook() }
                    _similarBooks.value = allBooks
                }
            } catch (_: Exception) { }
        }
    }
    
    private fun loadAuthorInfo(authorId: String?, authorName: String) {
        if (authorId == null) {
            _authorInfo.value = AuthorInfo(
                id = "unknown",
                name = authorName,
                avatarUrl = "https://ui-avatars.com/api/?name=${authorName.replace(" ", "+")}&background=random",
                bio = "Penulis Ruang KGN",
                followerCount = 0,
                bookCount = 0
            )
            return
        }
        
        viewModelScope.launch {
            try {
                val response = contentService.getUserProfile(authorId)
                if (response.isSuccessful && response.body() != null) {
                    val profile = response.body()!!.data
                    _authorInfo.value = AuthorInfo(
                        id = profile.id,
                        name = profile.name,
                        avatarUrl = profile.avatarUrl ?: "https://ui-avatars.com/api/?name=${profile.name.replace(" ", "+")}&background=random",
                        bio = profile.bio ?: "Penulis di Ruang KGN",
                        followerCount = profile.stats.followers,
                        bookCount = profile.stats.booksCreated
                    )
                } else {
                    // Fallback to basic info if API fails
                     _authorInfo.value = AuthorInfo(
                        id = authorId,
                        name = authorName,
                        avatarUrl = "https://ui-avatars.com/api/?name=${authorName.replace(" ", "+")}&background=random",
                        bio = "Penulis Ruang KGN",
                        followerCount = 0,
                        bookCount = 0
                    )
                }
            } catch (e: Exception) {
                 // Fallback
                 _authorInfo.value = AuthorInfo(
                    id = authorId,
                    name = authorName,
                    avatarUrl = "https://ui-avatars.com/api/?name=${authorName.replace(" ", "+")}&background=random",
                    bio = "Penulis Ruang KGN",
                    followerCount = 0,
                    bookCount = 0
                )
            }
        }
    }

    fun joinQueue(bookId: String, autoRead: Boolean = false) {
        val currentState = _uiState.value
        if (currentState is BookDetailUiState.Success) {
            viewModelScope.launch {
                try {
                    val response = queueService.joinQueue(bookId)
                    if (response.isSuccessful && response.body() != null) {
                        _uiState.value = currentState.copy(queueStatus = response.body())
                        _snackbarEvent.emit("Berhasil masuk antrian!")
                        if (autoRead && response.body()?.queueEntry?.isActive == true) {
                            _navigationEvent.emit("reader/$bookId?type=book")
                        }
                    } else {
                        _snackbarEvent.emit("Gagal masuk antrian")
                    }
                } catch (e: Exception) {
                    _snackbarEvent.emit("Error: ${e.message}")
                }
            }
        }
    }

    fun leaveQueue(bookId: String) {
        val currentState = _uiState.value
        if (currentState is BookDetailUiState.Success) {
            viewModelScope.launch {
                try {
                    val response = queueService.leaveQueue(bookId)
                    if (response.isSuccessful) {
                        _uiState.value = currentState.copy(queueStatus = null)
                        _snackbarEvent.emit("Berhasil keluar dari antrian")
                    } else {
                        _snackbarEvent.emit("Gagal keluar dari antrian")
                    }
                } catch (e: Exception) {
                    _snackbarEvent.emit("Error: ${e.message}")
                }
            }
        }
    }
    
    fun skipQueue(bookId: String) {
        val currentState = _uiState.value
        if (currentState is BookDetailUiState.Success) {
            viewModelScope.launch {
                try {
                    val response = queueService.skipQueue(bookId)
                    if (response.isSuccessful && response.body() != null) {
                        _uiState.value = currentState.copy(queueStatus = response.body())
                        _snackbarEvent.emit("Berhasil lompat antrean!")
                        // Refresh user points
                        val updatedUser = userRepository.refreshUser()
                        if (updatedUser != null) {
                            _userCoins.value = updatedUser.coinBalance
                        }
                        // Navigate to reader
                        _navigationEvent.emit("reader/$bookId?type=book")
                    } else {
                        val errorBody = response.errorBody()?.string()
                        if (errorBody?.contains("Biji Kopi tidak cukup") == true || errorBody?.contains("Koin tidak cukup") == true) {
                            _snackbarEvent.emit("Biji Kopi tidak cukup. Dibutuhkan 50 Biji Kopi.")
                        } else {
                            _snackbarEvent.emit("Gagal lompat antrean")
                        }
                    }
                } catch (e: Exception) {
                    _snackbarEvent.emit("Error: ${e.message}")
                }
            }
        }
    }

    fun toggleBookmark(bookId: String) {
        viewModelScope.launch {
            if (_isBookmarked.value && currentBookmarkItem != null) {
                // Delete
                try {
                    val response = contentService.deleteBookmark(currentBookmarkItem!!.id)
                    if (response.isSuccessful) {
                        _snackbarEvent.emit("Bookmark dihapus")
                        _isBookmarked.value = false
                        currentBookmarkItem = null
                    } else {
                        _snackbarEvent.emit("Gagal menghapus bookmark")
                    }
                } catch (e: Exception) {
                    _snackbarEvent.emit("Error: ${e.message}")
                }
            } else {
                // Add
                val currentProgress = _readingProgress.value
                val chapterId = if (currentProgress != null && currentProgress.currentChapter > 0) {
                     // We need chapter ID, but progress only has number. 
                     // We can try to find it in chapters list if loaded
                     val chapters = (_uiState.value as? BookDetailUiState.Success)?.chapters
                     chapters?.find { it.sequenceNumber == currentProgress.currentChapter }?.id ?: "ch_${currentProgress.currentChapter}"
                } else {
                     val chapters = (_uiState.value as? BookDetailUiState.Success)?.chapters
                     chapters?.firstOrNull()?.id ?: "ch_1"
                }
                
                try {
                    val response = contentService.createBookmark(
                        com.ujereading.app.data.model.BookmarkRequest(
                            bookId = bookId,
                            chapterId = chapterId,
                            position = 0,
                            text = "Book Detail Bookmark"
                        )
                    )
                    if (response.isSuccessful && response.body() != null) {
                        _snackbarEvent.emit("Ditambahkan ke Bookmark")
                        _isBookmarked.value = true
                        currentBookmarkItem = response.body()!!
                    } else {
                        _snackbarEvent.emit("Gagal menyimpan bookmark")
                    }
                } catch (e: Exception) {
                     _snackbarEvent.emit("Error: ${e.message}")
                }
            }
        }
    }
    
    // NEW: Toggle Wishlist
    fun toggleWishlist(bookId: String) {
        viewModelScope.launch {
            val newState = !_isInWishlist.value
            _isInWishlist.value = newState
            _snackbarEvent.emit(
                if (newState) "Ditambahkan ke Wishlist" else "Dihapus dari Wishlist"
            )
        }
    }
    
    // NEW: Follow/Unfollow Author
    fun toggleFollowAuthor(authorId: String) {
        viewModelScope.launch {
            val newState = !_isFollowingAuthor.value
            _isFollowingAuthor.value = newState
            val result = if (newState) {
                socialRepository.followAuthor(authorId)
            } else {
                socialRepository.unfollowAuthor(authorId)
            }
            if (result.isSuccess) {
                _snackbarEvent.emit(if (newState) "Mengikuti penulis" else "Berhenti mengikuti")
            } else {
                _isFollowingAuthor.value = !newState // Revert
            }
        }
    }
    
    // NEW: Submit Rating
    fun submitRating(bookId: String, rating: Int) {
        viewModelScope.launch {
            _userRating.value = rating
            try {
                val response = contentService.submitReview(
                    bookId, 
                    com.ujereading.app.data.model.ReviewRequest(rating.toFloat(), null)
                )
                if (response.isSuccessful) {
                     _snackbarEvent.emit("Rating $rating bintang disimpan")
                } else {
                     _snackbarEvent.emit("Gagal menyimpan rating")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Error: ${e.message}")
            }
        }
    }

    // Social Features
    private val _comments = MutableStateFlow<List<com.ujereading.app.data.model.Comment>>(emptyList())
    val comments: StateFlow<List<com.ujereading.app.data.model.Comment>> = _comments

    fun loadComments(bookId: String) {
        viewModelScope.launch {
            socialRepository.getComments(bookId).collect { 
                _comments.value = it 
            }
        }
    }

    // Deprecated, use comments StateFlow
    fun getComments(bookId: String): kotlinx.coroutines.flow.Flow<List<com.ujereading.app.data.model.Comment>> = comments

    fun postComment(bookId: String, content: String) {
        viewModelScope.launch {
            val result = socialRepository.postComment(bookId, "book", content)
            if (result.isSuccess) {
                 _snackbarEvent.emit("Komentar terkirim")
                 loadComments(bookId)
            } else {
                 _snackbarEvent.emit("Gagal mengirim komentar")
            }
        }
    }
    
    fun deleteComment(commentId: String) {
        viewModelScope.launch {
             val result = socialRepository.deleteComment(commentId)
             if (result.isSuccess) {
                 _snackbarEvent.emit("Komentar dihapus")
                 // Ideally we'd need the bookId here to refresh, or just filter locally
                 // Filtering locally for immediate UI update:
                 _comments.value = _comments.value.filter { it.id != commentId }
             } else {
                 _snackbarEvent.emit("Gagal menghapus komentar")
             }
        }
    }
    fun downloadBook(bookId: String) {
        viewModelScope.launch {
            bookRepository.downloadBook(bookId).collect { status ->
                _downloadStatus.value = status
                if (status is com.ujereading.app.data.repository.DownloadStatus.Completed) {
                    _snackbarEvent.emit("Buku berhasil diunduh")
                } else if (status is com.ujereading.app.data.repository.DownloadStatus.Error) {
                    _snackbarEvent.emit("Gagal mengunduh: ${status.message}")
                }
            }
        }
    }
    
    fun submitReport(bookId: String, reason: String, description: String) {
        viewModelScope.launch {
            try {
                val request = com.ujereading.app.data.network.ReportRequest(
                    reportable_type = "book",
                    reportable_id = bookId,
                    reason = reason,
                    description = description
                )
                val response = reportService.submitReport(request)
                if (response.isSuccessful) {
                    _snackbarEvent.emit("Laporan berhasil dikirim. Terima kasih.")
                } else {
                    _snackbarEvent.emit("Gagal mengirim laporan.")
                }
            } catch (e: Exception) {
                _snackbarEvent.emit("Error: ${e.message}")
            }
        }
    }
}

// Data classes
data class ReadingProgressInfo(
    val progress: Float,
    val currentChapter: Int,
    val lastReadAt: String?
)

data class AuthorInfo(
    val id: String,
    val name: String,
    val avatarUrl: String?,
    val bio: String?,
    val followerCount: Int,
    val bookCount: Int
)

sealed class BookDetailUiState {
    object Loading : BookDetailUiState()
    data class Success(
        val book: Book, 
        val chapters: List<Chapter>,
        val queueStatus: QueueStatusResponse? = null
    ) : BookDetailUiState()
    data class Error(val message: String) : BookDetailUiState()
}

