package com.example.cocinacapital

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.cocinacapital.navigation.Navigation
import com.example.cocinacapital.ui.theme.CocinaCapitalTheme
import com.example.cocinacapital.utils.OsmdroidHelper

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configuración de OSMdroid antes de instanciar MapView (evita error 403)
        OsmdroidHelper.configurarOsmdroid(applicationContext)

        enableEdgeToEdge()
        setContent {
            CocinaCapitalTheme {
                Navigation()
            }
        }
    }
}