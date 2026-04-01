package com.example.gestorestadias.data.repository

import com.example.gestorestadias.core.network.ApiService
import com.example.gestorestadias.domain.model.StudentProfileResponse
import com.example.gestorestadias.domain.model.UpdateProfileRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProfileRepository(private val apiService: ApiService) {

    suspend fun getMyProfile(): Result<StudentProfileResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getMyProfile()
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Error al obtener el perfil: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun updateProfile(request: UpdateProfileRequest): Result<StudentProfileResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateProfile(request)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("Error al actualizar el perfil"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}