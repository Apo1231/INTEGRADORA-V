package com.example.gestorestadias.domain.model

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
    val companyName: String?, // <--- IMPORTANTE
    val advisorName: String?   // <--- IMPORTANTE
)