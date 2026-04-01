// 3. Ubicación: app/src/main/java/com/example/gestorestadias/core/network/ApiService.kt
package com.example.gestorestadias.domain.model

import com.example.gestorestadias.domain.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/recover-password")
    suspend fun recoverPassword(@Body request: RecoverPasswordRequest): Response<Unit>

    @POST("auth/verify-code")
    suspend fun verifyCode(@Body request: VerifyCodeRequest): Response<Unit>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<Unit>
    
    // Los endpoints de perfil y actividades requerirán el Token en el header.
}