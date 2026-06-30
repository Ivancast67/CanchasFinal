package com.example.playreserve.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * CREADOR DE RETROFIT (una sola instancia para toda la app)
 * Para los estudiantes: aqui configuramos la direccion del backend y el
 * convertidor (Gson) que transforma JSON <-> objetos Kotlin automaticamente.
 */
object RetrofitInstance {

    // 10.0.2.2 es la forma en que el EMULADOR de Android ve el "localhost"
    // de tu computadora, donde corre Spring Boot en el puerto 8080.
    private const val BASE_URL = "http://10.0.2.2:8080/"

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
