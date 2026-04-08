package com.example.gestorestadias.core.network

import com.example.gestorestadias.domain.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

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

    // Actualización de estado: id en la URL y status en el cuerpo JSON
    @PUT("activities/{id}/status")
    suspend fun updateActivityStatus(
        @Path("id") id: Long,
        @Body request: ActivityStatusRequest
    ): Response<Unit>

    // --- MÓDULO PERFIL ---
    @GET("profiles/me")
    suspend fun getMyProfile(): Response<StudentProfileResponse>

    @PUT("profiles")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<StudentProfileResponse>

    // --- MÓDULO COMENTARIOS ---
    @GET("activities/{activityId}/comments")
    suspend fun getComments(@Path("activityId") activityId: Long): Response<List<CommentResponse>>

    @POST("activities/{activityId}/comments")
    suspend fun addComment(
        @Path("activityId") activityId: Long,
        @Body request: CommentRequest
    ): Response<CommentResponse>

    // --- MÓDULO ARCHIVOS (ATTACHMENTS) ---

    // CORREGIDO: Le quitamos el "api/" para que respete tu Base URL automática
    @Multipart
    @POST("activities/{id}/upload")
    suspend fun uploadActivityFile(
        @Path("id") id: Long,
        @Part file: MultipartBody.Part
    ): Response<Unit>

    // NUEVO: Para que tu app pueda descargar la lista de archivos subidos
    @GET("activities/{activityId}/attachments")
    suspend fun getActivityAttachments(
        @Path("activityId") activityId: Long
    ): Response<List<AttachmentResponse>>
}