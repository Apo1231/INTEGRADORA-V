package com.example.gestorestadias.data.repository

import android.content.Context
import android.net.Uri
import com.example.gestorestadias.core.network.ApiService
import com.example.gestorestadias.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody

class ActivityRepository(private val apiService: ApiService) {

    suspend fun getSummary(): Result<ActivitySummaryResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getActivitiesSummary()
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Error al cargar el resumen: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getActivitiesByStatus(status: String): Result<List<ActivityResponse>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getActivitiesByStatus(status)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Error al cargar las actividades: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getActivityDetail(activityId: Long): Result<ActivityDetailResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getActivityDetail(activityId)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Error al cargar detalles"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun completeActivity(activityId: Long): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val requestBody = ActivityStatusRequest(status = "DELIVERED")
                val response = apiService.updateActivityStatus(activityId, requestBody)

                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("Error al completar: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getComments(activityId: Long): Result<List<CommentResponse>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getComments(activityId)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Error al cargar comentarios"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun addComment(activityId: Long, content: String): Result<CommentResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.addComment(activityId, CommentRequest(content))
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Error al enviar el comentario"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
// arquitectura modelo vista vista-modelo
    // --- NUEVO: OBTENER ARCHIVOS ADJUNTOS ---
    suspend fun getAttachments(activityId: Long): Result<List<AttachmentResponse>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getActivityAttachments(activityId)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Error al cargar archivos adjuntos"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun uploadFile(activityId: Long, fileUri: Uri, context: Context): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // 1. REVISAR EL TAMAÑO DEL ARCHIVO ANTES DE LEERLO (Límite: 10 MB)
                val fileDescriptor = context.contentResolver.openFileDescriptor(fileUri, "r")
                val fileSize = fileDescriptor?.statSize ?: 0L
                fileDescriptor?.close()

                val maxSizeBytes = 10 * 1024 * 1024 // 10 Megabytes
                if (fileSize > maxSizeBytes) {
                    // Si pesa más de 10MB, abortamos la misión y no crasheamos
                    return@withContext Result.failure(Exception("El archivo es demasiado grande. Límite: 10MB."))
                }

                // 2. SI EL TAMAÑO ES CORRECTO, PROCEDEMOS A LEERLO
                val inputStream = context.contentResolver.openInputStream(fileUri)
                val bytes = inputStream?.readBytes() ?: return@withContext Result.failure(Exception("No se pudo leer el archivo"))

                val requestFile = RequestBody.create("multipart/form-data".toMediaTypeOrNull(), bytes)
                val body = MultipartBody.Part.createFormData("file", "entrega_${activityId}.pdf", requestFile)

                val response = apiService.uploadActivityFile(activityId, body)

                if (response.isSuccessful) Result.success(Unit)
                else Result.failure(Exception("Error al subir: ${response.code()}"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}