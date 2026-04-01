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

    // 1. Interceptor de Logs (Para ver en el Logcat qué está pasando)
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // 2. Interceptor de Autorización (El que pega el Token automáticamente)
    private val authInterceptor = Interceptor { chain ->
        val requestBuilder = chain.request().newBuilder()
        val token = TokenManager.getToken()

        // Si hay un token, lo pegamos en el header de la petición
        if (!token.isNullOrEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        chain.proceed(requestBuilder.build())
    }

    // 3. Cliente OkHttp configurado con tiempos de espera y los interceptores
    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)    // Pegamos el Token
        .addInterceptor(loggingInterceptor) // Mostramos logs
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    // 4. El motor de Retrofit (Usando la BASE_URL de tus constantes)
    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}