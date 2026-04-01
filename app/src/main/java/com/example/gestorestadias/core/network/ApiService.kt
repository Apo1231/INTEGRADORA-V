package com.example.gestorestadias.core.network

import com.example.gestorestadias.domain.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    // --- MÓDULO AUTH ---
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/recover-password")
    suspend fun recoverPassword(@Body request: RecoverPasswordRequest): Response<Unit>

    @POST("auth/verify-code")
    suspend fun verifyCode(@Body request: VerifyCodeRequest): Response<Unit>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<Unit>

    // --- MÓDULO ACTIVIDADES ---
    @GET("activities/summary")
    suspend fun getActivitiesSummary(): Response<ActivitySummaryResponse>

    @GET("activities")
    suspend fun getActivitiesByStatus(@Query("status") status: String): Response<List<ActivityResponse>>

    @GET("activities/{id}")
    suspend fun getActivityDetail(@Path("id") id: Long): Response<ActivityDetailResponse>

    @PUT("activities/{id}/complete")
    suspend fun completeActivity(@Path("id") id: Long): Response<Unit>
}