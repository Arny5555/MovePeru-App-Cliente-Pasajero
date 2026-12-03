package com.example.moveperu.data.remote

import com.example.moveperu.data.remote.api.ApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente HTTP Retrofit conectado a la API REST en Render (Node.js + Neon PostgreSQL)
 * o al entorno local de desarrollo (10.0.2.2:3000 para emulador Android).
 * Sin credenciales ni cadenas de conexión de base de datos en el repositorio.
 */
object RetrofitClient {
    // URL configurable en Render (producción) o http://10.0.2.2:3000/api/ (emulador Android)
    const val BASE_URL = "https://moveperu-api-node.onrender.com/api/"

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
