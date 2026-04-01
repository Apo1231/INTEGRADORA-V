package com.example.gestorestadias.data.repository

import com.example.gestorestadias.core.network.ApiService
import com.example.gestorestadias.domain.model.LoginRequest
import com.example.gestorestadias.domain.model.LoginResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepository(private val apiService: ApiService) {

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    // Si el backend devuelve 401, caerá aquí
                    Result.failure(Exception("Credenciales incorrectas o error del servidor"))
                }
            } catch (e: Exception) {
                // Errores de red (ej. sin internet o servidor apagado)
                Result.failure(e)
            }
        }
    }
}