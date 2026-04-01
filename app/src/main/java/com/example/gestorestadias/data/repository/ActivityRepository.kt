package com.example.gestorestadias.data.repository

import com.example.gestorestadias.core.network.ApiService
import com.example.gestorestadias.domain.model.ActivityDetailResponse
import com.example.gestorestadias.domain.model.ActivityResponse
import com.example.gestorestadias.domain.model.ActivitySummaryResponse
import com.example.gestorestadias.domain.model.CommentRequest
import com.example.gestorestadias.domain.model.CommentResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ActivityRepository(private val apiService: ApiService) {

    // Obtener resumen (para la barra circular de progreso)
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

    // Obtener el detalle de una actividad específica
    suspend fun getActivityDetail(activityId: Long): Result<ActivityDetailResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getActivityDetail(activityId)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Error al cargar detalles de actividad"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // Marcar actividad como entregada
    suspend fun completeActivity(activityId: Long): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.completeActivity(activityId)
                if (response.isSuccessful) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception("No se pudo completar la actividad"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    // Obtener la lista de comentarios de una actividad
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

    // Agregar un nuevo comentario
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