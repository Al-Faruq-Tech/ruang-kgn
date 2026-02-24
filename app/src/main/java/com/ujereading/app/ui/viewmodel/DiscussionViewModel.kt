package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.network.*
import com.ujereading.app.data.repository.DiscussionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DiscussionListState(
    val rooms: List<DiscussionRoom> = emptyList(),
    val selectedRoom: RoomBasic? = null,
    val threads: List<ThreadItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasMore: Boolean = true,
    val currentPage: Int = 1
)

data class ThreadDetailState(
    val thread: ThreadDetail? = null,
    val replies: List<ReplyItem> = emptyList(),
    val isLoading: Boolean = false,
    val isReplying: Boolean = false,
    val error: String? = null,
    val replySuccess: Boolean = false
)

@HiltViewModel
class DiscussionViewModel @Inject constructor(
    private val discussionRepository: DiscussionRepository
) : ViewModel() {

    private val _listState = MutableStateFlow(DiscussionListState())
    val listState: StateFlow<DiscussionListState> = _listState.asStateFlow()

    private val _threadState = MutableStateFlow(ThreadDetailState())
    val threadState: StateFlow<ThreadDetailState> = _threadState.asStateFlow()

    fun loadRooms() {
        viewModelScope.launch {
            _listState.value = _listState.value.copy(isLoading = true, error = null)
            discussionRepository.getRooms()
                .onSuccess { rooms ->
                    _listState.value = _listState.value.copy(
                        rooms = rooms,
                        isLoading = false
                    )
                }
                .onFailure { e ->
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
        }
    }

    fun loadThreads(roomId: Int, refresh: Boolean = false) {
        viewModelScope.launch {
            val page = if (refresh) 1 else _listState.value.currentPage
            _listState.value = _listState.value.copy(isLoading = true, error = null)
            
            discussionRepository.getThreads(roomId, page)
                .onSuccess { response ->
                    val newThreads = if (refresh) response.data else _listState.value.threads + response.data
                    _listState.value = _listState.value.copy(
                        selectedRoom = response.room,
                        threads = newThreads,
                        isLoading = false,
                        currentPage = response.meta.currentPage,
                        hasMore = response.meta.currentPage < response.meta.lastPage
                    )
                }
                .onFailure { e ->
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
        }
    }

    fun loadMoreThreads(roomId: Int) {
        if (_listState.value.hasMore && !_listState.value.isLoading) {
            _listState.value = _listState.value.copy(currentPage = _listState.value.currentPage + 1)
            loadThreads(roomId)
        }
    }

    fun loadThread(threadId: Int) {
        viewModelScope.launch {
            _threadState.value = _threadState.value.copy(isLoading = true, error = null)
            discussionRepository.getThread(threadId)
                .onSuccess { response ->
                    _threadState.value = _threadState.value.copy(
                        thread = response.data,
                        replies = response.replies,
                        isLoading = false
                    )
                }
                .onFailure { e ->
                    _threadState.value = _threadState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
        }
    }

    fun createThread(roomId: Int, title: String, content: String, onSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            _listState.value = _listState.value.copy(isLoading = true)
            discussionRepository.createThread(roomId, title, content)
                .onSuccess { response ->
                    _listState.value = _listState.value.copy(isLoading = false)
                    onSuccess(response.data.id)
                }
                .onFailure { e ->
                    _listState.value = _listState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
        }
    }

    fun reply(threadId: Int, content: String, parentId: Int? = null) {
        viewModelScope.launch {
            _threadState.value = _threadState.value.copy(isReplying = true, error = null)
            discussionRepository.reply(threadId, content, parentId)
                .onSuccess {
                    _threadState.value = _threadState.value.copy(
                        isReplying = false,
                        replySuccess = true
                    )
                    loadThread(threadId) // Reload to get new reply
                }
                .onFailure { e ->
                    _threadState.value = _threadState.value.copy(
                        isReplying = false,
                        error = e.message
                    )
                }
        }
    }

    fun react(type: String, id: Int, reaction: String) {
        viewModelScope.launch {
            discussionRepository.react(type, id, reaction)
        }
    }

    fun clearReplySuccess() {
        _threadState.value = _threadState.value.copy(replySuccess = false)
    }

    fun clearError() {
        _listState.value = _listState.value.copy(error = null)
        _threadState.value = _threadState.value.copy(error = null)
    }
}
