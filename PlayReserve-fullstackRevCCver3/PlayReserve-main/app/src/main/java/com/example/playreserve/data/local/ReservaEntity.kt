package com.example.playreserve.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ENTIDAD DE ROOM (una fila de la tabla local)
 * Para los estudiantes: @Entity le dice a Room que esta clase es una TABLA
 * de la base de datos local del telefono. Cada propiedad es una columna.
 */


@Entity(tableName = "reservas")
data class ReservaEntity(
    @PrimaryKey(autoGenerate = true)
    val idLocal: Int = 0,
    val nombreCancha: String,
    val fecha: String,
    val horario: String,
    val estado: String = "ACTIVA"
)