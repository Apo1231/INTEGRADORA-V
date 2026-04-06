package com.example.gestorestadias.core.network

import com.example.gestorestadias.core.utils.Constants
import com.example.gestorestadias.core.utils.TokenManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        // LOG PARA QA: Verás esto en la pestaña "Run" de Android Studio
        if (path.contains("/auth/")) {
            println("DEBUG_AUTH: Ruta pública detectada ($path). No se enviará Token.")
            return@Interceptor chain.proceed(originalRequest)
        }

        val token = TokenManager.getToken()
        val requestBuilder = originalRequest.newBuilder()

        if (!token.isNullOrEmpty()) {
            println("DEBUG_AUTH: Ruta privada ($path). Enviando Token.")
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        chain.proceed(requestBuilder.build())
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}