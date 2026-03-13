package com.example.gestorestadias.core.network

import retrofit2.http.Body
import retrofit2.http.POST

// Estas son las "Data Classes" que representan el JSON de Haziel.
// Por ahora las pondremos aquí, luego las moveremos a la carpeta "data/remote".
data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val token: String, val userId: Int, val role: String)

interface ApiService {

    // Aquí definimos la ruta exacta que Haziel programó en Spring Boot
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

}