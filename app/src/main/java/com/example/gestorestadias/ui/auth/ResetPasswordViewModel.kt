package com.example.gestorestadias.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ResetPasswordViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<VerifyState>(VerifyState.Idle)
    val uiState: StateFlow<VerifyState> = _uiState

    fun resetPassword(email: String, code: String, newPw: String) {
        _uiState.value = VerifyState.Loading
        viewModelScope.launch {
            val result = repository.resetPassword(email, code, newPw)
            result.fold(
                onSuccess = { _uiState.value = VerifyState.Success },
                onFailure = { error -> _uiState.value = VerifyState.Error(error.message ?: "Error al cambiar contraseña") }
            )
        }
    }

    fun resetState() { _uiState.value = VerifyState.Idle }
}