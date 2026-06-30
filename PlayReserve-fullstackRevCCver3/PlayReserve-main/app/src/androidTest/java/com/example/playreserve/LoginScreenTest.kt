package com.example.playreserve

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.playreserve.ui.theme.PlayReserveTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * PRUEBAS DE LA PANTALLA DE LOGIN
 * Para los estudiantes: aqui probamos la UI sin tocar el telefono a mano.
 * Usamos:
 *   - onNodeWithText / onNodeWithTag  -> para ENCONTRAR elementos
 *   - performTextInput / performClick -> para SIMULAR al usuario
 *   - assertExists / assertIsDisplayed -> para COMPROBAR resultados
 */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun login_muestra_titulo_escribe_y_pulsa_boton() {
        var sesionIniciada = false

        composeRule.setContent {
            PlayReserveTheme {
                LoginScreen(
                    alIniciarSesion = { sesionIniciada = true },
                    alClickEnRegistrar = {}
                )
            }
        }

        // El titulo debe verse en pantalla
        composeRule.onNodeWithText("PlayReserve").assertIsDisplayed()

        // Los campos deben existir (los buscamos por su testTag)
        composeRule.onNodeWithTag("campo_correo").assertExists()
        composeRule.onNodeWithTag("campo_password").assertExists()

        // Simulamos que el usuario escribe
        composeRule.onNodeWithTag("campo_correo").performTextInput("ana@correo.com")
        composeRule.onNodeWithTag("campo_password").performTextInput("1234")

        // Simulamos el clic en "Iniciar sesion"
        composeRule.onNodeWithTag("boton_login").performClick()

        // Con correo valido y password de 4+ caracteres, debe iniciar sesion
        assertTrue(sesionIniciada)
    }
}
