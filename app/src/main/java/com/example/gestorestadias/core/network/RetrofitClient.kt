package com.example.gestorestadias.core.network

import com.example.gestorestadias.core.utils.Constants
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // Usamos 'by lazy' para que la instancia de Retrofit se cree solo la primera vez que se necesite (Singleton)
    val instance: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}