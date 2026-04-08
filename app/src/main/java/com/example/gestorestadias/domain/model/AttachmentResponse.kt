package com.example.gestorestadias.domain.model

data class AttachmentResponse(
    val attachmentId: Long,
    val activityId: Long,
    val fileUrl: String,
    val fileType: String,
    val fileName: String?,
    val createdAt: String
)