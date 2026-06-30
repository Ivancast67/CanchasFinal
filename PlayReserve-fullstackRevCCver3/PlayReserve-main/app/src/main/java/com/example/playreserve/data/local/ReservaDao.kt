package com.example.playreserve.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ReservaDao {

    @Insert
    suspend fun insertarReserva(reserva: ReservaEntity)

    @Query("SELECT * FROM reservas ORDER BY idLocal DESC")
    suspend fun obtenerReservas(): List<ReservaEntity>

    @Delete
    suspend fun eliminarReserva(reserva: ReservaEntity)

    @Query("""
    UPDATE reservas 
    SET estado = :estado 
    WHERE nombreCancha = :nombreCancha 
    AND fecha = :fecha 
    AND horario = :horario
""")
    suspend fun actualizarEstadoReserva(
        nombreCancha: String,
        fecha: String,
        horario: String,
        estado: String
    )
}