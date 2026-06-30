package com.example.playreserve

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.playreserve.data.Reserva
import com.example.playreserve.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onCerrarSesionClick: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var canchas by remember { mutableStateOf<List<Cancha>>(emptyList()) }
    var reservas by remember { mutableStateOf<List<Reserva>>(emptyList()) }

    var cargandoInicial by remember { mutableStateOf(true) }
    var procesandoAccion by remember { mutableStateOf(false) }

    var mensaje by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    var mostrarFormularioCancha by remember { mutableStateOf(false) }
    var canchaEditando by remember { mutableStateOf<Cancha?>(null) }

    suspend fun cargarDatosInterno() {
        try {
            val canchasServidor = RetrofitInstance.api.obtenerCanchas()
            val reservasServidor = RetrofitInstance.api.obtenerReservas()

            canchas = canchasServidor

            reservas = reservasServidor.sortedWith(
                compareBy<Reserva> {
                    val estado = it.estado?.ifBlank { "ACTIVA" } ?: "ACTIVA"
                    when {
                        estado.equals("ACTIVA", ignoreCase = true) -> 0
                        estado.equals("CANCELADA", ignoreCase = true) -> 1
                        else -> 2
                    }
                }.thenBy { it.fecha }
                    .thenBy { it.horario }
            )

            error = null

        } catch (e: Exception) {
            Log.e("ADMIN_ERROR", "Error cargando datos: ${e.message}", e)
            error = "No se pudieron cargar los datos del administrador."
        }
    }

    LaunchedEffect(Unit) {
        cargandoInicial = true
        cargarDatosInterno()
        cargandoInicial = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Panel administrador",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onCerrarSesionClick,
            enabled = !procesandoAccion,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar sesión")
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (procesandoAccion) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Procesando acción...",
                style = MaterialTheme.typography.bodySmall
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        mensaje?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (cargandoInicial) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
                CircularProgressIndicator()
            }
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                AdminResumen(
                    totalCanchas = canchas.size,
                    totalReservas = reservas.size,
                    disponibles = canchas.count {
                        it.estado.equals("DISPONIBLE", ignoreCase = true)
                    },
                    mantenimiento = canchas.count {
                        it.estado.equals("MANTENIMIENTO", ignoreCase = true)
                    },
                    ocupadas = canchas.count {
                        it.estado.equals("OCUPADA", ignoreCase = true)
                    },
                    reservasActivas = reservas.count {
                        val estado = it.estado?.ifBlank { "ACTIVA" } ?: "ACTIVA"
                        estado.equals("ACTIVA", ignoreCase = true)
                    },
                    reservasCanceladas = reservas.count {
                        val estado = it.estado?.ifBlank { "ACTIVA" } ?: "ACTIVA"
                        estado.equals("CANCELADA", ignoreCase = true)
                    }
                )
            }

            item {
                Button(
                    onClick = {
                        canchaEditando = null
                        mostrarFormularioCancha = true
                        mensaje = null
                        error = null
                    },
                    enabled = !procesandoAccion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agregar nueva cancha")
                }
            }

            if (mostrarFormularioCancha) {
                item {
                    FormularioCancha(
                        canchaInicial = canchaEditando,
                        accionesHabilitadas = !procesandoAccion,
                        onCancelar = {
                            mostrarFormularioCancha = false
                            canchaEditando = null
                        },
                        onGuardar = { cancha ->
                            scope.launch {
                                procesandoAccion = true
                                mensaje = null
                                error = null

                                try {
                                    val id = canchaEditando?.id

                                    if (id == null) {
                                        RetrofitInstance.api.crearCancha(cancha)
                                        mensaje = "Cancha agregada correctamente."
                                    } else {
                                        RetrofitInstance.api.actualizarCancha(id, cancha)
                                        mensaje = "Cancha actualizada correctamente."
                                    }

                                    mostrarFormularioCancha = false
                                    canchaEditando = null
                                    cargarDatosInterno()

                                } catch (e: Exception) {
                                    Log.e("ADMIN_CANCHA", "Error guardando cancha: ${e.message}", e)
                                    error = "No se pudo guardar la cancha."
                                } finally {
                                    procesandoAccion = false
                                }
                            }
                        }
                    )
                }
            }

            item {
                Text(
                    text = "Gestión de canchas",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (canchas.isEmpty()) {
                item {
                    Text("No hay canchas registradas.")
                }
            } else {
                items(canchas) { cancha ->
                    AdminCanchaCard(
                        cancha = cancha,
                        accionesHabilitadas = !procesandoAccion,
                        onEditar = {
                            canchaEditando = cancha
                            mostrarFormularioCancha = true
                            mensaje = null
                            error = null
                        },
                        onCambiarEstado = { nuevoEstado ->
                            scope.launch {
                                procesandoAccion = true
                                mensaje = null
                                error = null

                                try {
                                    val id = cancha.id

                                    if (id == null) {
                                        error = "No se puede actualizar esta cancha porque no tiene ID."
                                        return@launch
                                    }

                                    val canchaActualizada = cancha.copy(
                                        estado = nuevoEstado
                                    )

                                    RetrofitInstance.api.actualizarCancha(id, canchaActualizada)

                                    mensaje = "Estado actualizado a $nuevoEstado."
                                    cargarDatosInterno()

                                } catch (e: Exception) {
                                    Log.e("ADMIN_CANCHA", "Error cambiando estado: ${e.message}", e)
                                    error = "No se pudo cambiar el estado de la cancha."
                                } finally {
                                    procesandoAccion = false
                                }
                            }
                        },
                        onEliminar = {
                            scope.launch {
                                procesandoAccion = true
                                mensaje = null
                                error = null

                                try {
                                    val id = cancha.id

                                    if (id == null) {
                                        error = "No se puede eliminar esta cancha porque no tiene ID."
                                        return@launch
                                    }

                                    RetrofitInstance.api.eliminarCancha(id)

                                    mensaje = "Cancha eliminada correctamente."
                                    cargarDatosInterno()

                                } catch (e: Exception) {
                                    Log.e("ADMIN_CANCHA", "Error eliminando cancha: ${e.message}", e)
                                    error = "No se pudo eliminar la cancha. Puede tener reservas asociadas."
                                } finally {
                                    procesandoAccion = false
                                }
                            }
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                Text(
                    text = "Gestión de reservas",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            if (reservas.isEmpty()) {
                item {
                    Text("No hay reservas registradas.")
                }
            } else {
                items(reservas) { reserva ->
                    AdminReservaCard(
                        reserva = reserva,
                        accionesHabilitadas = !procesandoAccion,
                        onCancelarReserva = {
                            scope.launch {
                                procesandoAccion = true
                                mensaje = null
                                error = null

                                try {
                                    val id = reserva.id

                                    if (id == null) {
                                        error = "No se puede cancelar esta reserva porque no tiene ID."
                                        return@launch
                                    }

                                    Log.e("ADMIN_CANCELAR", "Intentando cancelar reserva con ID: $id")

                                    RetrofitInstance.api.cancelarReserva(id)

                                    mensaje = "Reserva cancelada correctamente."
                                    cargarDatosInterno()

                                } catch (e: Exception) {
                                    Log.e("ADMIN_CANCELAR", "Error cancelando reserva: ${e.message}", e)
                                    error = "No se pudo cancelar la reserva."
                                } finally {
                                    procesandoAccion = false
                                }
                            }
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun AdminResumen(
    totalCanchas: Int,
    totalReservas: Int,
    disponibles: Int,
    mantenimiento: Int,
    ocupadas: Int,
    reservasActivas: Int,
    reservasCanceladas: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Resumen general",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text("Total de canchas: $totalCanchas")
            Text("Canchas disponibles: $disponibles")
            Text("Canchas en mantenimiento: $mantenimiento")
            Text("Canchas ocupadas: $ocupadas")
            Text("Total de reservas: $totalReservas")
            Text("Reservas activas: $reservasActivas")
            Text("Reservas canceladas: $reservasCanceladas")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioCancha(
    canchaInicial: Cancha?,
    accionesHabilitadas: Boolean,
    onCancelar: () -> Unit,
    onGuardar: (Cancha) -> Unit
) {
    var nombre by remember(canchaInicial) {
        mutableStateOf(canchaInicial?.nombre ?: "")
    }

    var tipo by remember(canchaInicial) {
        mutableStateOf(canchaInicial?.tipo ?: "")
    }

    var precio by remember(canchaInicial) {
        mutableStateOf(canchaInicial?.precioPorHora?.toString() ?: "")
    }

    var estado by remember(canchaInicial) {
        mutableStateOf(canchaInicial?.estado ?: "DISPONIBLE")
    }

    var menuEstadoAbierto by remember { mutableStateOf(false) }

    val estados = listOf("DISPONIBLE", "MANTENIMIENTO", "OCUPADA")
    val precioNumerico = precio.toDoubleOrNull()

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = if (canchaInicial == null) "Agregar cancha" else "Editar cancha",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                enabled = accionesHabilitadas,
                label = { Text("Nombre de la cancha") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = tipo,
                onValueChange = { tipo = it },
                enabled = accionesHabilitadas,
                label = { Text("Tipo") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = precio,
                onValueChange = { nuevoValor ->
                    precio = nuevoValor.filter { it.isDigit() || it == '.' }
                },
                enabled = accionesHabilitadas,
                label = { Text("Precio por hora") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            ExposedDropdownMenuBox(
                expanded = menuEstadoAbierto,
                onExpandedChange = {
                    if (accionesHabilitadas) {
                        menuEstadoAbierto = !menuEstadoAbierto
                    }
                }
            ) {
                OutlinedTextField(
                    value = estado,
                    onValueChange = {},
                    enabled = accionesHabilitadas,
                    readOnly = true,
                    label = { Text("Estado") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = menuEstadoAbierto
                        )
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = menuEstadoAbierto,
                    onDismissRequest = {
                        menuEstadoAbierto = false
                    }
                ) {
                    estados.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = {
                                estado = opcion
                                menuEstadoAbierto = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (
                        nombre.isNotBlank() &&
                        tipo.isNotBlank() &&
                        precioNumerico != null &&
                        precioNumerico > 0
                    ) {
                        onGuardar(
                            Cancha(
                                id = canchaInicial?.id,
                                nombre = nombre,
                                tipo = tipo,
                                precioPorHora = precioNumerico,
                                estado = estado
                            )
                        )
                    }
                },
                enabled = accionesHabilitadas &&
                        nombre.isNotBlank() &&
                        tipo.isNotBlank() &&
                        precioNumerico != null &&
                        precioNumerico > 0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = onCancelar,
                enabled = accionesHabilitadas,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }
}

@Composable
fun AdminCanchaCard(
    cancha: Cancha,
    accionesHabilitadas: Boolean,
    onEditar: () -> Unit,
    onCambiarEstado: (String) -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = cancha.nombre,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text("Tipo: ${cancha.tipo}")
            Text("Precio: C$${cancha.precioPorHora}")
            Text("Estado: ${cancha.estado}")

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEditar,
                    enabled = accionesHabilitadas,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Editar")
                }

                OutlinedButton(
                    onClick = onEliminar,
                    enabled = accionesHabilitadas,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Eliminar")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Cambiar estado:",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onCambiarEstado("DISPONIBLE") },
                    enabled = accionesHabilitadas &&
                            !cancha.estado.equals("DISPONIBLE", ignoreCase = true),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Disp.")
                }

                OutlinedButton(
                    onClick = { onCambiarEstado("MANTENIMIENTO") },
                    enabled = accionesHabilitadas &&
                            !cancha.estado.equals("MANTENIMIENTO", ignoreCase = true),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Mant.")
                }

                OutlinedButton(
                    onClick = { onCambiarEstado("OCUPADA") },
                    enabled = accionesHabilitadas &&
                            !cancha.estado.equals("OCUPADA", ignoreCase = true),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ocup.")
                }
            }
        }
    }
}

@Composable
fun AdminReservaCard(
    reserva: Reserva,
    accionesHabilitadas: Boolean,
    onCancelarReserva: () -> Unit
) {
    val estadoNormalizado = reserva.estado?.ifBlank { "ACTIVA" } ?: "ACTIVA"
    val activa = estadoNormalizado.equals("ACTIVA", ignoreCase = true)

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

            Spacer(modifier = Modifier.height(4.dp))

            Text("Fecha: ${reserva.fecha}")
            Text("Horario: ${reserva.horario}")
            Text("Estado: $estadoNormalizado")

            Spacer(modifier = Modifier.height(12.dp))

            if (activa) {
                OutlinedButton(
                    onClick = onCancelarReserva,
                    enabled = accionesHabilitadas,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancelar reserva")
                }
            } else {
                Text("Reserva cancelada")
            }
        }
    }
}