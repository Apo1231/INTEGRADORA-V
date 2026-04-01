package com.example.gestorestadias.domain.model

// Modelo para la barra de progreso general
data class ActivitySummaryResponse(
    val completed: Int,
    val total: Int
)

// Modelo para la lista de tarjetas (Home y Entregadas)
data class ActivityResponse(
    val id: Long,
    val title: String,
    val dueDate: String, // Vendrá en formato ISO (ej. 2026-03-12T23:59:00Z)
    val status: String   // "PENDING", "DELIVERED", "LATE"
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