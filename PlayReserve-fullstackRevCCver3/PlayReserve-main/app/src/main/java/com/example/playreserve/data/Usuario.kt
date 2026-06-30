package com.example.playreserve.data


data class Usuario(
    val id: Long? = null,
    val nombre: String? = null,
    val correo: String,
    val password: String? = null,
    val rol: String? = null
)