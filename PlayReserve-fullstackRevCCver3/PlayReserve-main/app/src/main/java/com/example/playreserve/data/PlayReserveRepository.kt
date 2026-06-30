package com.example.playreserve.data

import com.example.playreserve.Cancha
import com.example.playreserve.data.local.ReservaDao
import com.example.playreserve.data.local.ReservaEntity
import com.example.playreserve.data.remote.ApiService

/**
 * REPOSITORIO (el "intermediario" del patron MVVM)
 * Para los estudiantes: el ViewModel NO habla directo con la red ni con Room.
 * Le pide los datos al repositorio, y el repositorio decide de donde sacarlos:
 *   - canchas  -> de la API (Retrofit)
 *   - reservas -> las crea en la API y ademas las guarda localmente (Room)
 * Asi el origen de los datos queda en un solo lugar, ordenado y facil de cambiar.
 */


class PlayReserveRepository(
    private val api: ApiService,
    private val reservaDao: ReservaDao
) {

    suspend fun obtenerCanchas(): List<Cancha> {
        return api.obtenerCanchas()
    }

    suspend fun crearReserva(reserva: Reserva): Reserva {
        val creada = api.crearReserva(reserva)

        reservaDao.insertarReserva(
            ReservaEntity(
                nombreCancha = creada.nombreCancha,
                fecha = creada.fecha,
                horario = creada.horario
            )
        )

        return creada
    }

    suspend fun obtenerReservasLocales(): List<ReservaEntity> {
        return reservaDao.obtenerReservas()
    }

    suspend fun eliminarReservaLocal(reserva: ReservaEntity) {
        reservaDao.eliminarReserva(reserva)
    }
}