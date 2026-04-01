package com.example.gestorestadias.core.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// --- MODELOS DE AUTH ---
data class LoginRequest(val email: String, val password: String)
data class LoginResponse(val token: String, val userId: Int, val role: String)

// --- MODELOS DE ACTIVIDADES (Lo que esperamos que Haziel nos mande) ---
// Nota: Le ponemos campos opcionales (?) por si el servidor a veces no los manda
data class ActividadResponse(
    val id: Int,
    val titulo: String,
    val fechaEntrega: String,
    val estado: String // "PENDIENTE", "ENTREGADA", "SIN_ENTREGAR"
)

interface ApiService {

    // 1. Iniciar sesión
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // 2. Obtener todas las actividades del alumno (Suponiendo que le mandamos el ID del alumno)
    @GET("actividades/alumno/{id}")
    suspend fun getActividades(@Path("id") alumnoId: Int): List<ActividadResponse>

    // 3. Marcar una actividad como entregada (Subir archivo)
    // Usaremos un PUT o POST dependiendo de cómo lo haga Haziel
    @PUT("actividades/{id}/entregar")
    suspend fun entregarActividad(@Path("id") actividadId: Int): ActividadResponse
}