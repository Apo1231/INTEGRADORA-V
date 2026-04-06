package com.example.gestorestadias.data.repository

import com.example.gestorestadias.core.network.ApiService
import com.example.gestorestadias.domain.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ActivityRepository(private val apiService: ApiService) {

    // Obtener resumen para la barra de progreso (Haziel ya filtra por "DELIVERED")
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

    // Obtener lista de actividades por estado ("PENDING" o "DELIVERED")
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

    // Detalle completo de la actividad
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

    // Marcar actividad como cumplida usando el estándar de Oracle
    suspend fun completeActivity(activityId: Long): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                // Sincronizado con Oracle Check Constraint y Backend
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

    // Comentarios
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
}