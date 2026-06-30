package com.example.playreserve

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.playreserve.data.remote.RetrofitInstance

private val FondoVerde = Color(0xFF7FB79A)
private val CardOscura = Color(0xFF1F2937)
private val TextoSecundarioOscuro = Color(0xFFD1D5DB)
private val NaranjaBoton = Color(0xFFF59E0B)
private val VerdeEstado = Color(0xFF22C55E)
private val AmarilloEstado = Color(0xFFFACC15)
private val RojoEstado = Color(0xFFEF4444)

@Composable
fun CanchasScreen(
    alSeleccionarCancha: (Cancha) -> Unit,
    alVolver: () -> Unit
) {
    var canchas by remember { mutableStateOf<List<Cancha>>(emptyList()) }
    var cargando by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            canchas = RetrofitInstance.api.obtenerCanchas()
        } catch (e: Exception) {
            error = "No se pudieron cargar las canchas."
        } finally {
            cargando = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoVerde)
            .padding(20.dp)
    ) {
        Text(
            text = "Espacios deportivos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Reservá tu cancha favorita de forma rápida.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.9f)
        )

        Spacer(modifier = Modifier.height(20.dp))

        when {
            cargando -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.White)
                }
            }

            error != null -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text(
                            text = error ?: "",
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = alVolver,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Volver")
                        }
                    }
                }
            }

            canchas.isEmpty() -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Text("No hay canchas registradas por el momento.")

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = alVolver,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Volver")
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(canchas) { cancha ->
                        CanchaCard(
                            cancha = cancha,
                            alReservar = {
                                alSeleccionarCancha(cancha)
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedButton(
                    onClick = alVolver,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color.White
                    )
                ) {
                    Text("Volver al inicio")
                }
            }
        }
    }
}

@Composable
fun CanchaCard(
    cancha: Cancha,
    alReservar: () -> Unit
) {
    val estadoNormalizado = cancha.estado.uppercase()
    val disponible = estadoNormalizado == "DISPONIBLE"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = CardOscura
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Banda superior decorativa
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF374151))
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = cancha.tipo,
                        color = TextoSecundarioOscuro,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = cancha.nombre,
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    EstadoCanchaChip(estado = cancha.estado)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Precio",
                color = TextoSecundarioOscuro,
                style = MaterialTheme.typography.labelSmall
            )

            Text(
                text = "C$ ${cancha.precioPorHora} / hora",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = alReservar,
                enabled = disponible,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (disponible) NaranjaBoton else Color.Gray,
                    contentColor = Color.Black
                )
            ) {
                Text(
                    text = if (disponible) "Reservar" else "No disponible",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun EstadoCanchaChip(
    estado: String
) {
    val estadoNormalizado = estado.uppercase()

    val texto = when (estadoNormalizado) {
        "DISPONIBLE" -> "Disponible"
        "MANTENIMIENTO" -> "Mantenimiento"
        "OCUPADA" -> "Ocupada"
        else -> estado
    }

    val color = when (estadoNormalizado) {
        "DISPONIBLE" -> VerdeEstado
        "MANTENIMIENTO" -> AmarilloEstado
        "OCUPADA" -> RojoEstado
        else -> Color.LightGray
    }

    Surface(
        color = color,
        shape = CircleShape
    ) {
        Text(
            text = texto,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            color = Color.Black,
            fontWeight = FontWeight.SemiBold
        )
    }
}