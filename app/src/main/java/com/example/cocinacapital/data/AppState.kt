package com.example.cocinacapital.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppState {
    var radioFiltro by mutableDoubleStateOf(5.0) // Radio por defecto en km (1 a 10 km)
    var comunaFiltro by mutableStateOf("Todas") // Comuna: Todas, Concón, Viña del Mar, Valparaíso
    var personasFiltro by mutableIntStateOf(4)
    var especialidadFiltro by mutableStateOf("")
    var ubicacionActual by mutableStateOf("Viña del Mar, Centro")
    var userLat by mutableDoubleStateOf(-33.0153) // Respaldo por defecto Viña del Mar: -33.0153
    var userLon by mutableDoubleStateOf(-71.5500) // Respaldo por defecto Viña del Mar: -71.5500
    var notificacionEnviada by mutableStateOf(false)
}