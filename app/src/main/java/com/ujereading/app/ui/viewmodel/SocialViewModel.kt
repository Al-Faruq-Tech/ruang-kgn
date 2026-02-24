package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.model.ConversationItem
import com.ujereading.app.data.model.FeedPost
import com.ujereading.app.data.repository.ChatRepository
import com.ujereading.app.data.repository.FeedRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SocialFeedState(
    val posts: List<FeedPost> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentPage: Int = 1,
    val hasMore: Boolean = true
)

data class SocialChatState(
    val conversations: List<ConversationItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SocialViewModel @Inject constructor(
    private val feedRepository: FeedRepository,
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _feedState = MutableStateFlow(SocialFeedState())
    val feedState: StateFlow<SocialFeedState> = _feedState.asStateFlow()

    private val _chatState = MutableStateFlow(SocialChatState())
    val chatState: StateFlow<SocialChatState> = _chatState.asStateFlow()

    fun loadFeed(refresh: Boolean = false) {
        if (_feedState.value.isLoading) return
        
        viewModelScope.launch {
            val page = if (refresh) 1 else _feedState.value.currentPage
            
            _feedState.value = _feedState.value.copy(
                isLoading = true, 
                error = null,
                posts = if (refresh) emptyList() else _feedState.value.posts
            )
            
            feedRepository.getFeed(page)
                .onSuccess { response ->
                    val newPosts = if (refresh) response.data else _feedState.value.posts + response.data
                    _feedState.value = _feedState.value.copy(
                        posts = newPosts,
                        isLoading = false,
                        currentPage = response.meta.currentPage,
                        hasMore = response.meta.hasMore
                    )
                }
                .onFailure { e ->
                    _feedState.value = _feedState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Terjadi kesalahan"
                    )
                }
        }
    }

    fun loadMoreFeed() {
        if (_feedState.value.hasMore && !_feedState.value.isLoading) {
            _feedState.value = _feedState.value.copy(currentPage = _feedState.value.currentPage + 1)
            loadFeed()
        }
    }

    fun likePost(postId: Int) {
        viewModelScope.launch {
            feedRepository.likePost(postId).onSuccess { response ->
                // Update local state
                val updatedPosts = _feedState.value.posts.map { post ->
                    if (post.id == postId) {
                        post.copy(likesCount = response.likesCount)
                    } else post
                }
                _feedState.value = _feedState.value.copy(posts = updatedPosts)
            }
        }
    }
    
    fun createPost(content: String, type: String? = null, referenceId: Int? = null, onSuccess: () -> Unit) {
        viewModelScope.launch {
            feedRepository.createPost(content, type, referenceId)
                .onSuccess {
                    loadFeed(refresh = true)
                    onSuccess()
                }
        }
    }

    fun loadConversations() {
        viewModelScope.launch {
            _chatState.value = _chatState.value.copy(isLoading = true, error = null)
            
            chatRepository.getConversations()
                .onSuccess { conversations ->
                    _chatState.value = _chatState.value.copy(
                        conversations = conversations,
                        isLoading = false
                    )
                }
                .onFailure { e ->
                    _chatState.value = _chatState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Terjadi kesalahan"
                    )
                }
        }
    }
}
