package com.example.gestorestadias.ui.auth

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LoginViewModel : ViewModel() {

    var email = MutableStateFlow("")
    var password = MutableStateFlow("")

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Lógica temporal para la UI
    // Lógica temporal para la UI (Hardcodeado)
    fun onLoginClick() {
        if (email.value == "admin" && password.value == "123") {
            _errorMessage.value = null
            _loginSuccess.value = true
        } else {
            _errorMessage.value = "Las credenciales que ingresaste son incorrectas.\nIntentalo de nuevo"
        }
    }
}