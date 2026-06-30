package com.example.playreserve



import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.playreserve.data.Usuario
import com.example.playreserve.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

@Composable
fun RegistroScreen(
    alRegistroExitoso: () -> Unit,
    alVolverLogin: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Crear cuenta", style = MaterialTheme.typography.headlineLarge)
        Text("Registrate para reservar tus canchas.")

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre completo") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmarPassword,
            onValueChange = { confirmarPassword = it },
            label = { Text("Confirmar contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        mensajeError?.let { error ->
            Spacer(modifier = Modifier.height(12.dp))
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                mensajeError = null

                when {
                    nombre.isBlank() -> mensajeError = "El nombre es obligatorio."
                    correo.isBlank() -> mensajeError = "El correo es obligatorio."
                    !correo.contains("@") -> mensajeError = "Ingrese un correo válido."
                    password.length < 4 -> mensajeError = "La contraseña debe tener al menos 4 caracteres."
                    password != confirmarPassword -> mensajeError = "Las contraseñas no coinciden."
                    else -> {
                        cargando = true

                        scope.launch {
                            try {
                                RetrofitInstance.api.registrarUsuario(
                                    Usuario(
                                        nombre = nombre.trim(),
                                        correo = correo.trim(),
                                        password = password,
                                        rol = "CLIENTE"
                                    )
                                )

                                alRegistroExitoso()

                            } catch (e: Exception) {
                                mensajeError = "No se pudo registrar. Puede que el correo ya exista."
                            } finally {
                                cargando = false
                            }
                        }
                    }
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (cargando) "Registrando..." else "Registrarme")
        }

        TextButton(
            onClick = alVolverLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ya tengo cuenta. Iniciar sesión")
        }
    }
}