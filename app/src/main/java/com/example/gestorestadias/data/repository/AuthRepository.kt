package com.example.gestorestadias.data.repository

import com.example.gestorestadias.core.network.ApiService
import com.example.gestorestadias.domain.model.LoginRequest
import com.example.gestorestadias.domain.model.LoginResponse
import com.example.gestorestadias.domain.model.RecoverPasswordRequest
import com.example.gestorestadias.domain.model.ResetPasswordRequest
import com.example.gestorestadias.domain.model.VerifyCodeRequest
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

    suspend fun sendRecoveryEmail(email: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // Llama al endpoint que enviaste en tu ApiService
                val response = apiService.recoverPassword(RecoverPasswordRequest(email))
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Error al enviar el correo. Verifica que esté registrado."))
                }
            } catch (e: Exception) {
                Result.failure(Exception("Error de conexión con el servidor: ${e.message}"))
            }
        }
    }
    suspend fun verifyCode(email: String, code: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // Llama al endpoint de tu ApiService
                val response = apiService.verifyCode(VerifyCodeRequest(email, code))
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Código incorrecto o expirado."))
                }
            } catch (e: Exception) {
                Result.failure(Exception("Error de conexión: ${e.message}"))
            }
        }
    }
    suspend fun resetPassword(email: String, code: String, newPassword: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.resetPassword(
                    ResetPasswordRequest(
                        email,
                        code,
                        newPassword
                    )
                )
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("No se pudo restablecer la contraseña. El código podría haber expirado."))
                }
            } catch (e: Exception) {
                Result.failure(Exception("Error de conexión: ${e.message}"))
            }
        }
    }
}