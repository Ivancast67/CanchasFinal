package com.example.playreserve

/**
 * CLASE DE DATOS (Data Class)
 * Para los estudiantes: esta clase es como una "ficha" con la informacion de una cancha.
 * Se usa en dos lados a la vez: la respuesta JSON de la API y lo que muestra la pantalla.
 * Los nombres de las propiedades coinciden con los campos del backend para que
 * Retrofit/Gson las conviertan automaticamente, sin codigo extra.
 */



data class Cancha(
    val id: Long? = null,
    val nombre: String,
    val tipo: String = "General",
    val precioPorHora: Double = 0.0,
    val estado: String = "DISPONIBLE"
)