package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.network.ApiClient
import com.ujereading.app.ui.screens.VerificationUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VerificationViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<VerificationUiState>(VerificationUiState.Idle)
    val uiState: StateFlow<VerificationUiState> = _uiState

    private val _snackbarEvent = MutableSharedFlow<String>()
    val snackbarEvent = _snackbarEvent.asSharedFlow()

    fun submitVerification(
        creatorType: String,
        institution: String,
        background: String,
        specialty: String?
    ) {
        viewModelScope.launch {
            _uiState.value = VerificationUiState.Loading
            try {
                val body = mapOf(
                    "creator_type" to creatorType,
                    "institution" to institution,
                    "background" to background,
                    "specialty" to (specialty ?: "")
                )
                val response = ApiClient.userService.requestVerification(body)
                if (response.isSuccessful) {
                    _uiState.value = VerificationUiState.Success
                    _snackbarEvent.emit("Pengajuan berhasil dikirim!")
                } else {
                    val errorBody = response.errorBody()?.string()
                    val message = when {
                        errorBody?.contains("pending") == true -> "Pengajuan Anda masih dalam proses review"
                        errorBody?.contains("approved") == true -> "Anda sudah terverifikasi"
                        else -> "Gagal mengirim pengajuan"
                    }
                    _uiState.value = VerificationUiState.Error(message)
                    _snackbarEvent.emit(message)
                }
            } catch (e: Exception) {
                _uiState.value = VerificationUiState.Error(e.message ?: "Unknown error")
                _snackbarEvent.emit("Error: ${e.message}")
            }
        }
    }
}
