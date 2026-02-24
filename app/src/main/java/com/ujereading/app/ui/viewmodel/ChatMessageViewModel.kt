package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.model.ChatMessage
import com.ujereading.app.data.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessageState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChatMessageViewModel @Inject constructor(
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _messageState = MutableStateFlow(ChatMessageState())
    val messageState: StateFlow<ChatMessageState> = _messageState.asStateFlow()

    fun loadMessages(conversationId: Int) {
        viewModelScope.launch {
            _messageState.value = _messageState.value.copy(isLoading = true, error = null)
            
            chatRepository.getMessages(conversationId)
                .onSuccess { messages ->
                    _messageState.value = _messageState.value.copy(
                        messages = messages,
                        isLoading = false
                    )
                }
                .onFailure { e ->
                    _messageState.value = _messageState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Gagal memuat pesan"
                    )
                }
        }
    }

    fun sendMessage(conversationId: Int, content: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _messageState.value = _messageState.value.copy(isSending = true, error = null)
            
            chatRepository.sendMessage(conversationId, content)
                .onSuccess {
                    _messageState.value = _messageState.value.copy(isSending = false)
                    loadMessages(conversationId) // Reload messages after send
                    onSuccess()
                }
                .onFailure { e ->
                    _messageState.value = _messageState.value.copy(
                        isSending = false,
                        error = e.message ?: "Gagal mengirim pesan"
                    )
                }
        }
    }
}
