package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.model.Book
import com.ujereading.app.data.model.UserLibraryItem
import com.ujereading.app.data.network.ContentService
import com.ujereading.app.data.network.UserService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.ujereading.app.util.DateHelper.parseDate

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val bookRepository: com.ujereading.app.data.repository.BookRepository,
    private val userRepository: com.ujereading.app.data.repository.UserRepository,
    private val notificationRepository: com.ujereading.app.data.repository.NotificationRepository,
    private val contentService: ContentService,
    private val userService: UserService,
    private val userPreferences: com.ujereading.app.data.local.UserPreferences
) : ViewModel() {
    
    companion object {
        private const val WEEKLY_GOAL_CHAPTERS = 5 // Renamed from BOOKS
        private const val PROGRESS_PER_CHAPTER = 20 // 100% / 5 chapters
        
        private val DEFAULT_ARTICLES = listOf(
            ArticleItem("a1", "Tips Membaca Cepat", "Tingkatkan kecepatan baca Anda...", "3 min"),
            ArticleItem("a2", "Manfaat Membaca", "Membaca baik untuk otak...", "5 min")
        )
    }
    
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState



    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount

    init {
        loadHomeData()
        viewModelScope.launch {
            notificationRepository.getUnreadCount().collect { count ->
                _unreadCount.value = count
            }
        }
    }

    fun loadHomeData(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) _isRefreshing.value = true else _uiState.value = HomeUiState.Loading
            try {
                // 1. Fetch API Data (Feed & Library)
                val feedDeferred = async { bookRepository.getHomeFeed(forceRefresh = isRefresh) }
                val libraryDeferred = async { contentService.getUserLibrary() }
                
                val feedResult = feedDeferred.await()
                val libraryResult = libraryDeferred.await()
                
                // 2. Trigger a background refresh of user data (fire and forget)
                launch { userRepository.refreshUser() }

                // 3. Get user data once (not collecting continuously)
                val userData = userRepository.getUser("me").first()
                     
                // Helper to calculate currently reading
                // Fixed: Only show books that are NOT finished (progress < 1.0f)
                val currentlyReading = if (libraryResult.isSuccessful && libraryResult.body() != null) {
                    libraryResult.body()!!
                        .filter { 
                            (it.status == "READING" || it.status == "BORROWED") && 
                            it.status != "HISTORY" &&
                            it.progress < 1.0f && 
                            it.progress > 0f 
                        }
                        .maxByOrNull { it.lastReadAt ?: "" }
                } else null

                feedResult.fold(
                    onSuccess = { exploreResp ->
                        val trendingBooks = exploreResp.trending.map { it.toBook() }
                        val allBooks = (exploreResp.featured + exploreResp.trending + exploreResp.serials + exploreResp.articles + exploreResp.posts)
                            .distinctBy { it.id }
                            .map { it.toBook() }
                        
                        val communityPosts = allBooks.take(5)
                        
                        // Generate reading tips articles
                        val readingArticles = if (exploreResp.articles.isNotEmpty()) {
                            exploreResp.articles.take(3).map {
                                ArticleItem(
                                    id = it.id,
                                    title = it.title,
                                    excerpt = it.synopsis?.take(80)?.plus("...") ?: "Baca selengkapnya...",
                                    readTime = "${(it.pageCount ?: 5)} min",
                                    imageUrl = it.coverUrl
                                )
                            }
                        } else {
                            DEFAULT_ARTICLES
                        }
                        
                        _uiState.value = HomeUiState.Success(
                            trending = trendingBooks.take(10),
                            currentlyReading = currentlyReading,
                            communityPosts = communityPosts,
                            userName = userData?.name ?: "User",
                            coinBalance = userData?.coinBalance ?: 0,
                            userAvatarUrl = userData?.avatarUrl,
                            currentStreak = userData?.currentStreak ?: 0,
                            streakStatus = "new", // Not stored in local DB entity properly yet, default to new
                            chaptersReadThisWeek = userData?.weeklyChaptersRead ?: 0,
                            minutesReadThisWeek = userData?.weeklyReadingMinutes ?: 0,
                            hoursReadThisWeek = (userData?.weeklyReadingMinutes ?: 0) / 60f,
                            weeklyProgressPercent = minOf(100, (userData?.weeklyChaptersRead ?: 0) * PROGRESS_PER_CHAPTER),
                            weeklyTargetChapters = WEEKLY_GOAL_CHAPTERS,
                            articles = readingArticles
                        )
                    },
                    onFailure = { e ->
                        if (_uiState.value is HomeUiState.Loading) {
                            _uiState.value = HomeUiState.Error(e.message ?: "Gagal memuat data")
                        }
                    }
                )

            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "Tidak dapat terhubung ke server")
            } finally {
                _isRefreshing.value = false
            }
        }
    }

}



sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(
        val trending: List<Book>,
        val currentlyReading: UserLibraryItem?,
        val communityPosts: List<Book>,
        val userName: String,
        val coinBalance: Int = 0,
        // borrowQuota removed
        val userAvatarUrl: String? = null,
        // Reading stats for weekly progress
        val currentStreak: Int = 0,
        val streakStatus: String = "new", // active, pending, frozen, broken
        val chaptersReadThisWeek: Int = 0,
        val minutesReadThisWeek: Int = 0,
        val hoursReadThisWeek: Float = 0f,
        val weeklyProgressPercent: Int = 0,
        val weeklyTargetChapters: Int = 5,
        // Latest articles
        val articles: List<ArticleItem> = emptyList()
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

data class ArticleItem(
    val id: String,
    val title: String,
    val excerpt: String,
    val readTime: String,
    val imageUrl: String? = null
)
