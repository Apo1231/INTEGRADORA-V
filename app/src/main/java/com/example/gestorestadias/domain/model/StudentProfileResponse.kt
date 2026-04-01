package com.example.gestorestadias.domain.model

// Respuesta del servidor al consultar el perfil (puede tener campos nulos si no los ha llenado)
data class StudentProfileResponse(
    val userId: Long,
    val email: String,
    val role: String,
    val fullName: String?,
    val age: Int?,
    val phone: String?,
    val emergencyContactName: String?,
    val emergencyContactPhone: String?,
    val emergencyContactRelation: String?,
    val major: String?,
    val division: String?,
    val matricula: String?,
    val term: String?,
    val companyName: String?,
    val advisorName: String?
)

// Petición para actualizar solo los campos permitidos
data class UpdateProfileRequest(
    val fullName: String?,
    val age: Int?,
    val phone: String?,
    val emergencyContactName: String?,
    val emergencyContactPhone: String?,
    val emergencyContactRelation: String?,
    val major: String?,
    val division: String?,
    val matricula: String?,
    val term: String?,
    val companyName: String?
)