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
 * VIEWMODEL DEL PANEL ADMIN
 * Demuestra la LECTURA de la base local (Room): cuenta cuantas reservas
 * se han guardado en el telefono.
 */
class AdminViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = Graph.repository(app)

    var reservasLocales by mutableStateOf(0)
        private set

    init {
        viewModelScope.launch {
            val lista = withContext(Dispatchers.IO) { repo.obtenerReservasLocales() }
            reservasLocales = lista.size
        }
    }
}
