package com.example.gestorestadias.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class VerifyState {
    object Idle : VerifyState()
    object Loading : VerifyState()
    object Success : VerifyState()
    data class Error(val message: String) : VerifyState()
}

class VerifyCodeViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<VerifyState>(VerifyState.Idle)
    val uiState: StateFlow<VerifyState> = _uiState

    fun verifyCode(email: String, code: String) {
        if (code.length < 4) {
            _uiState.value = VerifyState.Error("Por favor, ingresa los 4 dígitos.")
            return
        }

        _uiState.value = VerifyState.Loading

        viewModelScope.launch {
            val result = repository.verifyCode(email, code)
            result.fold(
                onSuccess = {
                    _uiState.value = VerifyState.Success
                },
                onFailure = { error ->
                    _uiState.value = VerifyState.Error(error.message ?: "Código incorrecto")
                }
            )
        }
    }

    fun resetState() {
        _uiState.value = VerifyState.Idle
    }
}