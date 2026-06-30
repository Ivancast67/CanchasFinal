package com.example.playreserve

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReservaScreen(
    nombreCancha: String,
    precioPorHora: Double,
    alConfirmarReserva: (String, String) -> Unit
) {

    val locale = remember { Locale.getDefault() }

    val formatoVisible = remember {
        SimpleDateFormat("dd/MM/yyyy", locale)
    }

    val formatoApi = remember {
        SimpleDateFormat("yyyy-MM-dd", locale)
    }

    val fechasDisponibles = remember {
        (0..7).map { dias ->
            Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, dias)
            }
        }
    }

    val horariosDisponibles = listOf(
        "08:00",
        "09:00",
        "10:00",
        "11:00",
        "12:00",
        "13:00",
        "14:00",
        "15:00",
        "16:00",
        "17:00",
        "18:00",
        "19:00",
        "20:00",
        "21:00"
    )
    Text("Precio por hora: C$${String.format(Locale.US, "%.2f", precioPorHora)}")
    var fechaSeleccionada by remember { mutableStateOf<Calendar?>(null) }
    var horarioSeleccionado by remember { mutableStateOf<String?>(null) }
    var menuHorarioAbierto by remember { mutableStateOf(false) }

    val formularioValido = fechaSeleccionada != null && horarioSeleccionado != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Configura tu reserva",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Cancha seleccionada: $nombreCancha",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Seleccioná una fecha",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(10.dp))

        fechasDisponibles.forEach { fecha ->
            val seleccionada =
                fechaSeleccionada?.get(Calendar.DAY_OF_YEAR) == fecha.get(Calendar.DAY_OF_YEAR) &&
                        fechaSeleccionada?.get(Calendar.YEAR) == fecha.get(Calendar.YEAR)

            OutlinedButton(
                onClick = {
                    fechaSeleccionada = fecha
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                colors = if (seleccionada) {
                    ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                } else {
                    ButtonDefaults.outlinedButtonColors()
                }
            ) {
                Text(formatoVisible.format(fecha.time))
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Seleccioná un horario",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(10.dp))

        ExposedDropdownMenuBox(
            expanded = menuHorarioAbierto,
            onExpandedChange = {
                menuHorarioAbierto = !menuHorarioAbierto
            }
        ) {
            OutlinedTextField(
                value = horarioSeleccionado ?: "",
                onValueChange = {},
                readOnly = true,
                label = { Text("Horario") },
                placeholder = { Text("Seleccioná un horario") },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = menuHorarioAbierto,
                onDismissRequest = {
                    menuHorarioAbierto = false
                }
            ) {
                horariosDisponibles.forEach { horario ->
                    DropdownMenuItem(
                        text = { Text(horario) },
                        onClick = {
                            horarioSeleccionado = horario
                            menuHorarioAbierto = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                val fechaParaApi = formatoApi.format(fechaSeleccionada!!.time)
                val horarioParaApi = horarioSeleccionado!!

                alConfirmarReserva(fechaParaApi, horarioParaApi)
            },
            enabled = formularioValido,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continuar al pago")
        }
    }
}