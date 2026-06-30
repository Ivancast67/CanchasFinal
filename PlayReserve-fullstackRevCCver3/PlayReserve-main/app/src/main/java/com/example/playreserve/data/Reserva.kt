package com.example.playreserve.data

/**
 * MODELO DE RED (DTO)
 * Para los estudiantes: esta clase representa una reserva tal como viaja
 * por la API (en formato JSON) entre la app y el backend Spring Boot.
 * 'id' es nulo cuando creamos una reserva nueva (el backend le asigna uno).
 */




data class Reserva(
    val id: Long? = null,
    val nombreCancha: String,
    val fecha: String,
    val horario: String,
    val estado: String? = "ACTIVA"
)