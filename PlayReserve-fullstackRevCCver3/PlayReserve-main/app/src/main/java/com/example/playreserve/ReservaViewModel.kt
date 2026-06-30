package com.example.playreserve

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.playreserve.data.Graph
import com.example.playreserve.data.Reserva
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * VIEWMODEL PARA GESTIONAR UNA RESERVA (MVVM)
 * Guarda lo que el usuario escribe y, al confirmar, crea la reserva en el
 * backend (Retrofit) y la guarda localmente (Room), todo desde el repositorio.
 */
class ReservaViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Graph.repository(app)

    var fechaSeleccionada by mutableStateOf("")
        private set
    var horarioSeleccionado by mutableStateOf("")
        private set
    var mensaje by mutableStateOf("")
        private set
    var guardando by mutableStateOf(false)
        private set

    fun alCambiarFecha(nuevaFecha: String) { fechaSeleccionada = nuevaFecha }
    fun alCambiarHorario(nuevoHorario: String) { horarioSeleccionado = nuevoHorario }

    fun esValidaLaReserva(): Boolean =
        fechaSeleccionada.isNotBlank() && horarioSeleccionado.isNotBlank()

    /**
     * Crea la reserva y, si todo sale bien, ejecuta [alTerminar] (para navegar al pago).
     */
    fun confirmarReserva(nombreCancha: String, alTerminar: () -> Unit) {
        if (!esValidaLaReserva()) return
        guardando = true
        mensaje = ""
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repo.crearReserva(
                        Reserva(
                            nombreCancha = nombreCancha,
                            fecha = fechaSeleccionada,
                            horario = horarioSeleccionado
                        )
                    )
                }
                guardando = false
                alTerminar()
            } catch (e: Exception) {
                guardando = false
                mensaje = "No se pudo guardar la reserva. ¿Esta encendido el backend?"
            }
        }
    }
}
