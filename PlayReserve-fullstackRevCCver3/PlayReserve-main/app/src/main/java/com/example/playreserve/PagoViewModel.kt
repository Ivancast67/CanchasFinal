package com.example.playreserve

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * VIEWMODEL PARA PROCESAR EL PAGO
 * Para los estudiantes: Aquí manejamos la lógica de "reglas de negocio" (Business Logic).
 */
class PagoViewModel : ViewModel() {

    var metodoPago by mutableStateOf("")
        private set

    var montoIngresado by mutableStateOf("")
        private set

    var mensajeResultado by mutableStateOf("")
        private set

    fun alCambiarMetodo(nuevoMetodo: String) {
        metodoPago = nuevoMetodo
    }

    fun alCambiarMonto(nuevoMonto: String) {
        // Didáctico: Solo aceptamos números (dígitos)
        if (nuevoMonto.all { it.isDigit() }) {
            montoIngresado = nuevoMonto
        }
    }

    /**
     * Valida el pago y devuelve true si es exitoso.
     */
    fun procesarPago(): Boolean {
        val monto = montoIngresado.toIntOrNull() ?: 0
        val senaMinima = 300

        return when {
            metodoPago.isBlank() -> {
                mensajeResultado = "Por favor, elige un método de pago."
                false
            }
            monto < senaMinima -> {
                mensajeResultado = "El monto es insuficiente. Mínimo C$ $senaMinima."
                false
            }
            else -> {
                mensajeResultado = "¡Pago procesado con éxito!"
                true
            }
        }
    }
}
