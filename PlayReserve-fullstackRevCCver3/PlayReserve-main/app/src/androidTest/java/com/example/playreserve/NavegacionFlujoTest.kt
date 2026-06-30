package com.example.playreserve

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.playreserve.ui.theme.PlayReserveTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * PRUEBAS DE FLUJO DE NAVEGACION
 * Para los estudiantes: cargamos toda la app (AppNavigation) y comprobamos
 * que al pulsar botones la app cambia a la pantalla correcta.
 * Nota: estas pruebas NO necesitan el backend encendido; validan la navegacion,
 * por eso solo comprobamos textos y botones de cada pantalla.
 */
@RunWith(AndroidJUnit4::class)
class NavegacionFlujoTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Before
    fun montarApp() {
        composeRule.setContent {
            PlayReserveTheme {
                AppNavigation()
            }
        }
    }

    // Helper: inicia sesion para llegar a la pantalla Home
    private fun iniciarSesion() {
        composeRule.onNodeWithTag("campo_correo").performTextInput("ana@correo.com")
        composeRule.onNodeWithTag("campo_password").performTextInput("1234")
        composeRule.onNodeWithTag("boton_login").performClick()
    }

    @Test
    fun flujo_login_lleva_a_home() {
        // Arrancamos en Login
        composeRule.onNodeWithText("PlayReserve").assertIsDisplayed()
        iniciarSesion()
        // Despues del login debemos ver la pantalla Home
        composeRule.onNodeWithText("Bienvenido a PlayReserve").assertIsDisplayed()
    }

    @Test
    fun flujo_home_a_canchas_y_regreso() {
        iniciarSesion()
        composeRule.onNodeWithText("Ver canchas disponibles").performClick()
        composeRule.onNodeWithText("Canchas Disponibles").assertIsDisplayed()
        // Volvemos al inicio usando el boton de la barra inferior (por testTag)
        composeRule.onNodeWithTag("boton_volver_canchas").performClick()
        composeRule.onNodeWithText("Bienvenido a PlayReserve").assertIsDisplayed()
    }

    @Test
    fun flujo_home_a_reserva() {
        iniciarSesion()
        composeRule.onNodeWithText("Crear reserva").performClick()
        composeRule.onNodeWithText("Configura tu Reserva").assertIsDisplayed()
        // El campo de fecha debe existir en la pantalla de reserva
        composeRule.onNodeWithTag("campo_fecha").assertExists()
    }

    @Test
    fun flujo_home_a_admin_y_regreso() {
        iniciarSesion()
        composeRule.onNodeWithText("Panel administrador").performClick()
        composeRule.onNodeWithText("Cerrar Panel y Volver").assertIsDisplayed()
        composeRule.onNodeWithText("Cerrar Panel y Volver").performClick()
        composeRule.onNodeWithText("Bienvenido a PlayReserve").assertIsDisplayed()
    }
}
