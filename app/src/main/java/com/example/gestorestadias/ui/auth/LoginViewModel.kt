package com.example.gestorestadias.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.core.network.LoginRequest
import com.example.gestorestadias.core.network.RetrofitClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    var email = MutableStateFlow("")
    var password = MutableStateFlow("")

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Estado para saber si la petición se está ejecutando
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun onLoginClick() {
        // Validación local rápida
        if (email.value.isBlank() || password.value.isBlank()) {
            _errorMessage.value = "Por favor, ingresa tu correo y contraseña."
            return
        }

        // Iniciamos la animación de carga
        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            // Simulamos que el internet está pensando por 1.5 segundos
            delay(1500)

            // --- VALIDACIÓN TEMPORAL HARDCODEADA ---
            if (email.value == "admin" && password.value == "1332") {
                _isLoading.value = false
                _loginSuccess.value = true
            } else {
                _isLoading.value = false
                _loginSuccess.value = false
                _errorMessage.value = "Las credenciales que ingresaste son incorrectas.\nInténtalo de nuevo."
            }

            // --- CÓDIGO REAL DE RETROFIT (Comentado temporalmente) ---
            /*
            try {
                val request = LoginRequest(email.value, password.value)
                val response = RetrofitClient.apiService.login(request)

                _isLoading.value = false
                _loginSuccess.value = true
            } catch (e: Exception) {
                _isLoading.value = false
                _loginSuccess.value = false
                _errorMessage.value = "Error de red o credenciales incorrectas."
                e.printStackTrace()
            }
            */
        }
    }
}