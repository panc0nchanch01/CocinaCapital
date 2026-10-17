package com.example.cocinacapital.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppState {
    var radioFiltro by mutableStateOf(2.0)
    var personasFiltro by mutableIntStateOf(4)
    var especialidadFiltro by mutableStateOf("Comida Italiana")
    var ubicacionActual by mutableStateOf("Viña del Mar, Centro")
    var notificacionEnviada by mutableStateOf(false)
}
