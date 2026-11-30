package com.example.cocinacapital

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.cocinacapital.ui.views.WelcomeScreen
import com.example.cocinacapital.ui.views.AuthScreen
import androidx.compose.runtime.*
import org.junit.Rule
import org.junit.Test

class AccesoTest {
    @get:Rule val pantalla = createAndroidComposeRule<ComponentActivity>()

    @Test fun avanzarDesdeBienvenidaAlFormulario() {
        pantalla.setContent {
            var acceso by remember { mutableStateOf(false) }
            if (acceso) AuthScreen(onAuthSuccess = {})
            else WelcomeScreen(onAccederClick = { acceso = true })
        }
        pantalla.onNodeWithText("Acceder").performClick()
        pantalla.onNodeWithText("Correo Electrónico").assertIsDisplayed()
        pantalla.onNodeWithText("Contraseña").assertIsDisplayed()
    }
}