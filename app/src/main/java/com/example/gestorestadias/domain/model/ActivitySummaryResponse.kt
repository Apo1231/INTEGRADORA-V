package com.example.gestorestadias.domain.model
import com.google.gson.annotations.SerializedName // <- Agrega esta importación hasta arriba
// Modelo para la barra de progreso general
data class ActivitySummaryResponse(
    val completed: Int,
    val total: Int
)

// Modelo para la lista de tarjetas (Home y Entregadas)
data class ActivityResponse(
    @SerializedName("activityId") // <- ESTO ES LO QUE ARREGLA EL ID 0
    val id: Long,
    val title: String,
    val dueDate: String,
    val status: String
)

// Modelo para el detalle completo (cuando haces clic en una actividad)
data class ActivityDetailResponse(
    val id: Long,
    val title: String,
    val description: String?,
    val dueDate: String,
    val status: String
    // Nota: Más adelante agregaremos las listas de comentarios y adjuntos aquí
)

data class CommentRequest(
    val content: String
)

data class CommentResponse(
    val id: Long,
    val content: String,
    val authorId: Long,
    val createdAt: String
)