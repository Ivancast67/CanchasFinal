package com.example.playreserve
import com.example.playreserve.data.Usuario

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * PANTALLA DE LOGIN (La Interfaz de Usuario)
 * Para los estudiantes: esta funcion @Composable es la "cara" de la app.
 * No decide NADA, solo le pide al ViewModel que guarde los cambios y ejecute acciones.
 * Los .testTag(...) sirven para que las pruebas automatizadas encuentren cada elemento.
 */
@Composable
fun LoginScreen(
    alIniciarSesion: (Usuario) -> Unit,
    alClickEnRegistrar: () -> Unit,
    miViewModel: LoginViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("PlayReserve", style = MaterialTheme.typography.headlineLarge)
        Text("Reserva tus canchas de forma rapida")

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = miViewModel.correo,
            onValueChange = { miViewModel.alCambiarCorreo(it) },
            label = { Text("Correo electronico") },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("campo_correo")
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = miViewModel.password,
            onValueChange = { miViewModel.alCambiarPassword(it) },
            label = { Text("Contrasena") },
            // Oculta la contrasena con puntitos
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("campo_password")
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                miViewModel.iniciarSesion { usuario ->
                    alIniciarSesion(usuario)
                }
            },
            enabled = !miViewModel.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("boton_login")
        ) {
            Text(if (miViewModel.cargando) "Iniciando..." else "Iniciar sesion")
        }

        miViewModel.mensajeError?.let { error ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        TextButton(
            onClick = alClickEnRegistrar,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("¿No tienes cuenta? Registrate aqui")
        }
    }
}
