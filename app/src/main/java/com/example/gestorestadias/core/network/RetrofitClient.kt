package com.example.gestorestadias.core.network

import com.example.gestorestadias.core.utils.Constants
import com.example.gestorestadias.core.utils.TokenManager // <-- IMPORTANTE
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Interceptor mágico que inyecta el Token en cada petición
    private val authInterceptor = Interceptor { chain ->
        val requestBuilder = chain.request().newBuilder()
        val token = TokenManager.getToken()

        if (!token.isNullOrEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        chain.proceed(requestBuilder.build())
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor) // <-- Agregamos el interceptor aquí
        .addInterceptor(loggingInterceptor)
        .build()

    // AHORA SÍ: Construimos el motor y le decimos que use nuestras rutas de ApiService
    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java) // <--- ¡Esta es la línea mágica!
    }
}