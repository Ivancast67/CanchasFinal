package com.example.playreserve

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.example.playreserve.data.Reserva
import com.example.playreserve.data.local.AppDatabase
import com.example.playreserve.data.local.ReservaEntity
import com.example.playreserve.data.remote.RetrofitInstance
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagoScreen(
    nombreCancha: String,
    fecha: String,
    horario: String,
    precioPorHora: Double,
    alFinalizarTodo: () -> Unit,
    alCancelar: () -> Unit
) {
    var metodoPago by remember { mutableStateOf("") }
    var montoSena by remember { mutableStateOf("") }
    var menuMetodoAbierto by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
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

    val metodosPago = listOf("Efectivo", "Tarjeta", "Transferencia")

    val montoNumerico = montoSena.toDoubleOrNull()
    val senaMinima = precioPorHora * 0.10

    val formularioValido =
        metodoPago.isNotBlank() &&
                montoNumerico != null &&
                montoNumerico >= senaMinima

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Completar pago",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Revisá los datos antes de confirmar.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Resumen de reserva",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Cancha: $nombreCancha")
                Text("Fecha: $fecha")
                Text("Horario: $horario")
                Text("Precio por hora: C$${String.format(Locale.US, "%.2f", precioPorHora)}")
                Text("Seña mínima: C$${String.format(Locale.US, "%.2f", senaMinima)}")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        ExposedDropdownMenuBox(
            expanded = menuMetodoAbierto,
            onExpandedChange = {
                menuMetodoAbierto = !menuMetodoAbierto
            }
        ) {
            OutlinedTextField(
                value = metodoPago,
                onValueChange = {},
                readOnly = true,
                label = { Text("Método de pago") },
                placeholder = { Text("Seleccioná un método") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = menuMetodoAbierto
                    )
                },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = menuMetodoAbierto,
                onDismissRequest = {
                    menuMetodoAbierto = false
                }
            ) {
                metodosPago.forEach { metodo ->
                    DropdownMenuItem(
                        text = { Text(metodo) },
                        onClick = {
                            metodoPago = metodo
                            menuMetodoAbierto = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = montoSena,
            onValueChange = { nuevoValor ->
                montoSena = nuevoValor.filter { it.isDigit() || it == '.' }
            },
            label = { Text("Monto de la seña (C$)") },
            placeholder = {
                Text("Mínimo C$${String.format(Locale.US, "%.2f", senaMinima)}")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            modifier = Modifier.fillMaxWidth()
        )

        mensajeError?.let { error ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (metodoPago.isBlank()) {
                    mensajeError = "Seleccioná un método de pago."
                    return@Button
                }

                if (montoNumerico == null) {
                    mensajeError = "Ingresá un monto válido."
                    return@Button
                }

                if (montoNumerico < senaMinima) {
                    mensajeError =
                        "La seña mínima para esta cancha es C$${String.format(Locale.US, "%.2f", senaMinima)}."
                    return@Button
                }

                cargando = true
                mensajeError = null

                scope.launch {
                    try {
                        val reserva = Reserva(
                            nombreCancha = nombreCancha,
                            fecha = fecha,
                            horario = horario,
                            estado = "ACTIVA"
                        )

                        val reservaCreada = RetrofitInstance.api.crearReserva(reserva)

                        try {
                            database.reservaDao().insertarReserva(
                                ReservaEntity(
                                    nombreCancha = reservaCreada.nombreCancha,
                                    fecha = reservaCreada.fecha,
                                    horario = reservaCreada.horario,
                                    estado = reservaCreada.estado ?: "ACTIVA"
                                )
                            )

                            Log.e("ROOM_OK", "Reserva guardada localmente en Room.")

                        } catch (e: Exception) {
                            Log.e("ROOM_ERROR", "Error guardando reserva en Room: ${e.message}", e)
                        }

                        alFinalizarTodo()

                    } catch (e: HttpException) {
                        Log.e("PAGO_ERROR", "Código HTTP: ${e.code()}")
                        Log.e("PAGO_ERROR", "Error body: ${e.response()?.errorBody()?.string()}")

                        mensajeError = when (e.code()) {
                            409 -> "Ya existe una reserva activa para esta cancha en esa fecha y horario."
                            400 -> "Los datos de la reserva no son válidos."
                            500 -> "Error interno del servidor."
                            else -> "Error al crear la reserva. Código: ${e.code()}"
                        }

                    } catch (e: Exception) {
                        Log.e("PAGO_ERROR", "Error general: ${e.message}", e)
                        mensajeError = "No se pudo conectar con el servidor."

                    } finally {
                        cargando = false
                    }
                }
            },
            enabled = formularioValido && !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (cargando) "Confirmando..." else "Confirmar pago")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = alCancelar,
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver a la reserva")
        }
    }
}