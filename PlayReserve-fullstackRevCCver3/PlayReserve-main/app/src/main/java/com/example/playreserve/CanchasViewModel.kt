package com.example.playreserve

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.playreserve.data.Graph
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ESTADO de la pantalla de canchas.
 * Para los estudiantes: agrupamos en una sola "foto" todo lo que la pantalla
 * necesita saber: si esta cargando, la lista, o si hubo un error.
 */
data class CanchasUiState(
    val cargando: Boolean = false,
    val canchas: List<Cancha> = emptyList(),
    val error: String? = null
)

/**
 * VIEWMODEL DE CANCHAS (MVVM)
 * Usa AndroidViewModel para tener acceso al Context y construir el repositorio.
 * Pide las canchas al backend cuando se crea la pantalla.
 */
class CanchasViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Graph.repository(app)

    var estado by mutableStateOf(CanchasUiState())
        private set

    init {
        cargarCanchas()
    }

    fun cargarCanchas() {
        estado = estado.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                val lista = withContext(Dispatchers.IO) { repo.obtenerCanchas() }
                estado = estado.copy(cargando = false, canchas = lista)
            } catch (e: Exception) {
                estado = estado.copy(
                    cargando = false,
                    error = "No se pudieron cargar las canchas. ¿Esta encendido el backend?"
                )
            }
        }
    }
}
