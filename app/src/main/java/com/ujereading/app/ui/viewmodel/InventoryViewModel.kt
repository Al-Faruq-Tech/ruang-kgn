package com.ujereading.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ujereading.app.data.model.InventoryResponse
import com.ujereading.app.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class InventoryUiState {
    object Loading : InventoryUiState()
    data class Success(val inventory: InventoryResponse) : InventoryUiState()
    data class Error(val message: String) : InventoryUiState()
}

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<InventoryUiState>(InventoryUiState.Loading)
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    init {
        loadInventory()
    }

    fun loadInventory() {
        viewModelScope.launch {
            _uiState.value = InventoryUiState.Loading
            userRepository.getInventory()
                .fold(
                    onSuccess = { inventory ->
                         _uiState.value = InventoryUiState.Success(inventory)
                    },
                    onFailure = {
                        _uiState.value = InventoryUiState.Error(it.message ?: "Gagal memuat inventaris")
                    }
                )
        }
    }
}
