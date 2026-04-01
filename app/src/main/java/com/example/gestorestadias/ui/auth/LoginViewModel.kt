package com.example.gestorestadias.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.core.utils.TokenManager // <-- IMPORTANTE
import com.example.gestorestadias.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {

    var email = MutableStateFlow("")
    var password = MutableStateFlow("")

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun onLoginClick() {
        // 1. Validación local rápida
        if (email.value.isBlank() || password.value.isBlank()) {
            _errorMessage.value = "Por favor, ingresa tu correo y contraseña."
            return
        }

        // 2. Iniciamos la animación de carga
        _isLoading.value = true
        _errorMessage.value = null

        // 3. Petición real al Backend de Haziel
        viewModelScope.launch {
            val result = repository.login(email.value.trim(), password.value.trim())

            result.fold(
                onSuccess = { response ->
                    _isLoading.value = false
                    // Validamos que el usuario tenga rol de Alumno
                    if (response.role == "STUDENT") {
                        // ¡GUARDAMOS EL TOKEN AQUÍ!
                        TokenManager.saveToken(response.token)
                        _loginSuccess.value = true
                    } else {
                        _loginSuccess.value = false
                        _errorMessage.value = "Acceso denegado. Esta app es solo para alumnos."
                    }
                },
                onFailure = { error ->
                    _isLoading.value = false
                    _loginSuccess.value = false
                    _errorMessage.value = error.message ?: "Error de red o credenciales incorrectas."
                }
            )
        }
    }
}