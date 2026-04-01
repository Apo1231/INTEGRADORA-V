// 1. Ubicación: app/src/main/java/com/example/gestorestadias/domain/model/AuthModels.kt
package com.example.gestorestadias.domain.model

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val role: String,
    val userId: Long,
    val email: String
)

data class RecoverPasswordRequest(val email: String)
data class VerifyCodeRequest(val email: String, val code: String)
data class ResetPasswordRequest(val email: String, val code: String, val newPassword: String)