package com.example.playreserve

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.example.playreserve.data.local.AppDatabase
import com.example.playreserve.data.local.ReservaEntity
import com.example.playreserve.data.remote.RetrofitInstance

@Composable
fun MisReservasScreen(
    alVolver: () -> Unit
) {
    val context = LocalContext.current

    val database = remember {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "playreserve_local_db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    var reservas by remember { mutableStateOf<List<ReservaEntity>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            val reservasLocales = database.reservaDao().obtenerReservas()
            val reservasBackend = RetrofitInstance.api.obtenerReservas()

            reservasLocales.forEach { reservaLocal ->
                val reservaServidor = reservasBackend.find { reservaBackend ->
                    reservaBackend.nombreCancha == reservaLocal.nombreCancha &&
                            reservaBackend.fecha == reservaLocal.fecha &&
                            reservaBackend.horario == reservaLocal.horario
                }

                if (reservaServidor != null) {
                    val estadoServidor = reservaServidor.estado ?: "ACTIVA"

                    database.reservaDao().actualizarEstadoReserva(
                        nombreCancha = reservaLocal.nombreCancha,
                        fecha = reservaLocal.fecha,
                        horario = reservaLocal.horario,
                        estado = estadoServidor
                    )
                }
            }

            reservas = database.reservaDao().obtenerReservas()

        } catch (e: Exception) {
            Log.e("MIS_RESERVAS", "Error sincronizando reservas: ${e.message}", e)

            try {
                reservas = database.reservaDao().obtenerReservas()
            } catch (roomError: Exception) {
                error = "No se pudieron cargar las reservas locales."
            }

        } finally {
            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text = "Mis reservas",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Historial guardado en este dispositivo.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            when {
                cargando -> {
                    CircularProgressIndicator()
                }

                error != null -> {
                    Text(
                        text = error ?: "",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                reservas.isEmpty() -> {
                    Text("Todavía no hay reservas guardadas en este dispositivo.")
                }

                else -> {
                    reservas.forEach { reserva ->
                        ReservaLocalCard(reserva = reserva)

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = alVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al inicio")
        }
    }
}

@Composable
fun ReservaLocalCard(
    reserva: ReservaEntity
) {
    val estadoNormalizado = reserva.estado.ifBlank { "ACTIVA" }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = reserva.nombreCancha,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("Fecha: ${reserva.fecha}")
            Text("Horario: ${reserva.horario}")
            Text("Estado: $estadoNormalizado")

            if (estadoNormalizado.equals("CANCELADA", ignoreCase = true)) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Esta reserva fue cancelada por administración.",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}