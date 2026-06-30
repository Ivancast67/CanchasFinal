package com.example.playreserve

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playreserve.data.Usuario
import com.example.playreserve.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    var correo by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var cargando by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var usuarioLogueado by mutableStateOf<Usuario?>(null)
        private set

    fun alCambiarCorreo(nuevoCorreo: String) {
        correo = nuevoCorreo
        mensajeError = null
    }

    fun alCambiarPassword(nuevaPassword: String) {
        password = nuevaPassword
        mensajeError = null
    }

    fun iniciarSesion(
        alLoginExitoso: (Usuario) -> Unit
    ) {
        if (correo.isBlank()) {
            mensajeError = "El correo es obligatorio."
            return
        }

        if (!correo.contains("@")) {
            mensajeError = "Ingrese un correo válido."
            return
        }

        if (password.isBlank()) {
            mensajeError = "La contraseña es obligatoria."
            return
        }

        cargando = true
        mensajeError = null

        viewModelScope.launch {
            try {
                val usuario = RetrofitInstance.api.login(
                    Usuario(
                        correo = correo.trim(),
                        password = password
                    )
                )

                usuarioLogueado = usuario
                alLoginExitoso(usuario)

            } catch (e: Exception) {
                mensajeError = "Correo o contraseña incorrectos."
            } finally {
                cargando = false
            }
        }
    }
}