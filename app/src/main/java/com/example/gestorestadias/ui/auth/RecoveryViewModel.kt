// app/src/main/java/com/example/gestorestadias/ui/auth/RecoveryViewModel.kt
package com.example.gestorestadias.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class RecoveryState {
    object Idle : RecoveryState()
    object Loading : RecoveryState()
    object Success : RecoveryState()
    data class Error(val message: String) : RecoveryState()
}

class RecoveryViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<RecoveryState>(RecoveryState.Idle)
    val uiState: StateFlow<RecoveryState> = _uiState

    fun sendEmail(email: String) {
        if (email.isBlank()) {
            _uiState.value = RecoveryState.Error("Ingresa un correo electrónico")
            return
        }

        _uiState.value = RecoveryState.Loading

        viewModelScope.launch {
            val result = repository.sendRecoveryEmail(email)
            result.fold(
                onSuccess = {
                    _uiState.value = RecoveryState.Success
                },
                onFailure = { error ->
                    _uiState.value = RecoveryState.Error(error.message ?: "Error desconocido")
                }
            )
        }
    }

    fun resetState() {
        _uiState.value = RecoveryState.Idle
    }
}