package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.network.BedahKaryaSubmission
import com.ujereading.app.data.repository.BedahKaryaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TintaEmasUiState(
    val submissions: List<BedahKaryaSubmission> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSubmittingReview: Boolean = false,
    val reviewSuccessMessage: String? = null,
    val activeTab: String = "pending" // pending, reviewed, approved
)

@HiltViewModel
class TintaEmasViewModel @Inject constructor(
    private val repository: BedahKaryaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TintaEmasUiState())
    val uiState: StateFlow<TintaEmasUiState> = _uiState.asStateFlow()

    init {
        loadSubmissions()
    }

    fun setTab(tab: String) {
        _uiState.value = _uiState.value.copy(activeTab = tab)
        loadSubmissions(tab)
    }

    fun loadSubmissions(status: String = _uiState.value.activeTab) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repository.getTintaEmasSubmissions(status)
            result.onSuccess { submissions ->
                _uiState.value = _uiState.value.copy(
                    submissions = submissions,
                    isLoading = false
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Terjadi kesalahan memuat data."
                )
            }
        }
    }

    fun submitReview(id: Int, status: String, feedback: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSubmittingReview = true, reviewSuccessMessage = null, error = null)
            val result = repository.updateSubmissionStatus(id, status, feedback)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isSubmittingReview = false,
                    reviewSuccessMessage = "Status karya berhasil diperbarui."
                )
                loadSubmissions() // Refresh list
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isSubmittingReview = false,
                    error = error.message ?: "Gagal mengirim review."
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(reviewSuccessMessage = null, error = null)
    }
}
