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

data class BedahKaryaUiState(
    val submissions: List<BedahKaryaSubmission> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val isTintaEmas: Boolean = false
)

@HiltViewModel
class BedahKaryaViewModel @Inject constructor(
    private val repository: BedahKaryaRepository,
    private val userService: com.ujereading.app.data.network.UserService
) : ViewModel() {

    private val _uiState = MutableStateFlow(BedahKaryaUiState())
    val uiState: StateFlow<BedahKaryaUiState> = _uiState.asStateFlow()

    init {
        loadSubmissions()
        checkUserRole()
    }

    private fun checkUserRole() {
        viewModelScope.launch {
            try {
                val response = userService.getCurrentUser()
                if (response.isSuccessful) {
                    val user = response.body()?.data
                    _uiState.value = _uiState.value.copy(
                        isTintaEmas = user?.isTintaEmas ?: false
                    )
                }
            } catch (_: Exception) { }
        }
    }

    fun loadSubmissions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = repository.getSubmissions()
            result.onSuccess { submissions ->
                _uiState.value = BedahKaryaUiState(submissions = submissions, isLoading = false)
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = error.message ?: "Terjadi kesalahan"
                )
            }
        }
    }
}
