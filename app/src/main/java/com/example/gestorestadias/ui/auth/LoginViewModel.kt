package com.example.gestorestadias.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gestorestadias.core.network.LoginRequest
import com.example.gestorestadias.core.network.RetrofitClient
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
        // Validación local rápida antes de ir al servidor
        if (email.value.isBlank() || password.value.isBlank()) {
            _errorMessage.value = "Por favor, ingresa tu correo y contraseña."
            return
        }

        // Iniciamos la llamada a la red
        _isLoading.value = true
        _errorMessage.value = null

        // viewModelScope nos permite hacer llamadas a la red sin congelar la pantalla
        viewModelScope.launch {
            try {
                // 1. Armamos la petición
                val request = LoginRequest(email.value, password.value)

                // 2. La enviamos usando nuestra tubería de Retrofit
                val response = RetrofitClient.apiService.login(request)
                // 3. Si llega aquí sin explotar, el servidor contestó HTTP 200 OK.
                // TODO: Aquí en el futuro guardaremos el "response.token" en el celular (SharedPreferences)

                _isLoading.value = false
                _loginSuccess.value = true

            } catch (e: Exception) {
                // Si entra aquí, hubo un error (Servidor apagado, contraseña incorrecta - HTTP 401, no hay internet, etc.)
                _isLoading.value = false
                _loginSuccess.value = false
                _errorMessage.value = "Las credenciales que ingresaste son incorrectas.\nInténtalo de nuevo."

                // Imprimimos el error real en la consola de Android Studio para nosotros
                e.printStackTrace()
            }
        }
    }
}