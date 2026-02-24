package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.local.UserPreferences
import com.ujereading.app.data.model.LoginRequest
import com.ujereading.app.data.model.User
import com.ujereading.app.data.network.AuthService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val authRepository: com.ujereading.app.data.repository.AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState
    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.login(LoginRequest(email, pass))
            result.fold(
                onSuccess = { authResponse ->
                    val token = authResponse.actualToken
                    if (token != null) {
                        userPreferences.saveAuthToken(token)
                        authResponse.user?.let { user ->
                            userPreferences.saveUser(user.id, user.displayName, user.email)
                        }
                        _uiState.value = AuthUiState.Success(authResponse.user)
                    } else {
                        _uiState.value = AuthUiState.Error("Token tidak ditemukan")
                    }
                },
                onFailure = { e ->
                    // Parse error message (NetworkHelper already parsed it)
                    _uiState.value = AuthUiState.Error(e.message ?: "Login gagal")
                }
            )
        }
    }

    fun register(name: String, email: String, pass: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val request = com.ujereading.app.data.model.RegisterRequest(
                name = name, 
                email = email, 
                password = pass, 
                passwordConfirmation = pass
            )
            val result = authRepository.register(request)
            result.fold(
                onSuccess = { authResponse ->
                    val token = authResponse.actualToken
                    if (token != null) {
                        userPreferences.saveAuthToken(token)
                        authResponse.user?.let { user ->
                            userPreferences.saveUser(user.id, user.displayName, user.email)
                        }
                        _uiState.value = AuthUiState.Success(authResponse.user)
                    } else {
                        _uiState.value = AuthUiState.Error("Token tidak ditemukan")
                    }
                },
                onFailure = { e ->
                     _uiState.value = AuthUiState.Error(e.message ?: "Registrasi gagal")
                }
            )
        }
    }
    fun socialLogin(provider: String, token: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val result = authRepository.socialLogin(provider, token)
            result.fold(
                onSuccess = { authResponse ->
                    val newToken = authResponse.actualToken
                    if (newToken != null) {
                        userPreferences.saveAuthToken(newToken)
                        authResponse.user?.let { user ->
                            userPreferences.saveUser(user.id, user.displayName, user.email)
                        }
                        _uiState.value = AuthUiState.Success(authResponse.user)
                    } else {
                        _uiState.value = AuthUiState.Error("Token tidak ditemukan")
                    }
                },
                onFailure = { e ->
                    _uiState.value = AuthUiState.Error(e.message ?: "Login sosial gagal")
                }
            )
        }
    }
// ...
    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            userPreferences.clearAll()
            _uiState.value = AuthUiState.Idle
            onComplete()
        }
    }

    fun changePassword(current: String, new: String, confirm: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val request = com.ujereading.app.data.model.ChangePasswordRequest(current, new, confirm)
            val result = authRepository.changePassword(request)
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { onError(it.message ?: "Gagal mengubah password") }
            )
        }
    }

    fun forgotPassword(email: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val request = com.ujereading.app.data.model.ForgotPasswordRequest(email)
            val result = authRepository.forgotPassword(request)
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { onError(it.message ?: "Gagal reset password") }
            )
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val user: User?) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}
