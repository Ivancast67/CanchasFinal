package com.example.playreserve


import androidx.navigation.navArgument
import com.example.playreserve.data.Reserva
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument

/**
 * NAVEGACIÓN CENTRALIZADA
 * Este archivo es el "mapa" de la aplicación.
 * Define qué pantallas existen y cómo se conectan entre sí.
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        // Pantalla Mis Reservas
        composable("mis_reservas") {
            MisReservasScreen(
                alVolver = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        // PANTALLA: LOGIN
        composable("login") {
            LoginScreen(
                alIniciarSesion = { usuario ->
                    if (usuario.rol == "ADMIN") {
                        navController.navigate("admin") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                },
                alClickEnRegistrar = {
                    navController.navigate("registro")
                }
            )
        }

        // PANTALLA: REGISTRO
        composable("registro") {
            RegistroScreen(
                alRegistroExitoso = {
                    navController.navigate("login") {
                        popUpTo("registro") { inclusive = true }
                    }
                },
                alVolverLogin = {
                    navController.popBackStack()
                }
            )
        }

        // PANTALLA: HOME CLIENTE
        composable("home") {
            HomeScreen(
                onVerCanchasClick = {
                    navController.navigate("canchas")
                },
                onMisReservasClick = {
                    navController.navigate("mis_reservas")
                },
                onCerrarSesionClick = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }
        //* PANTALLA: LISTADO DE CANCHAS
        composable("canchas") {
            CanchasScreen(
                alSeleccionarCancha = { cancha ->
                    val canchaCodificada = Uri.encode(cancha.nombre)
                    navController.navigate(
                        "reserva/$canchaCodificada/${cancha.precioPorHora}"
                    )
                },
                alVolver = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        /* PANTALLA: CONFIGURAR RESERVA desde el menú principal
        composable("reserva") {
            ReservaScreen(
                nombreCancha = "Cancha PlayReserve",
                alConfirmarReserva = {
                    navController.navigate("pago")
                }
            )
        }
        */
        // PANTALLA: CONFIGURAR RESERVA desde una cancha seleccionada
        composable(
            route = "reserva/{nombreCancha}/{precioPorHora}",
            arguments = listOf(
                navArgument("nombreCancha") { type = NavType.StringType },
                navArgument("precioPorHora") { type = NavType.FloatType }
            )
        ) { backStackEntry ->

            val nombreCancha = backStackEntry.arguments
                ?.getString("nombreCancha")
                ?: "Cancha PlayReserve"

            val precioPorHora = backStackEntry.arguments
                ?.getFloat("precioPorHora")
                ?.toDouble()
                ?: 0.0

            ReservaScreen(
                nombreCancha = nombreCancha,
                precioPorHora = precioPorHora,
                alConfirmarReserva = { fecha, horario ->
                    val canchaCodificada = Uri.encode(nombreCancha)
                    val fechaCodificada = Uri.encode(fecha)
                    val horarioCodificado = Uri.encode(horario)

                    navController.navigate(
                        "pago/$canchaCodificada/$fechaCodificada/$horarioCodificado/$precioPorHora"
                    )
                }
            )
        }

        // PANTALLA: PROCESAR PAGO
        composable(
            route = "pago/{nombreCancha}/{fecha}/{horario}/{precioPorHora}",
            arguments = listOf(
                navArgument("nombreCancha") { type = NavType.StringType },
                navArgument("fecha") { type = NavType.StringType },
                navArgument("horario") { type = NavType.StringType },
                navArgument("precioPorHora") { type = NavType.FloatType }
            )
        ) { backStackEntry ->

            val nombreCancha = backStackEntry.arguments?.getString("nombreCancha") ?: ""
            val fecha = backStackEntry.arguments?.getString("fecha") ?: ""
            val horario = backStackEntry.arguments?.getString("horario") ?: ""

            val precioPorHora = backStackEntry.arguments
                ?.getFloat("precioPorHora")
                ?.toDouble()
                ?: 0.0

            PagoScreen(
                nombreCancha = nombreCancha,
                fecha = fecha,
                horario = horario,
                precioPorHora = precioPorHora,
                alFinalizarTodo = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                alCancelar = {
                    navController.popBackStack()
                }
            )
        }

        // PANTALLA: ADMINISTRADOR
        composable("admin") {
            AdminScreen(
                onCerrarSesionClick = {
                    navController.navigate("login") {
                        popUpTo("admin") { inclusive = true }
                    }
                }
            )
        }
    }
}