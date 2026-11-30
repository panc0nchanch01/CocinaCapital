package com.example.cocinacapital.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppState {
    companion object {
        val Saver = androidx.compose.runtime.saveable.mapSaver(
            save = { state: AppState -> mapOf(
                "radio" to state.radioFiltro, "personas" to state.personasFiltro,
                "especialidad" to state.especialidadFiltro, "ubicacion" to state.ubicacionActual,
                "permisoSolicitado" to state.notificacionEnviada,
                "comuna" to state.comunaFiltro, "lat" to state.userLat, "lon" to state.userLon
            ) },
            restore = { saved -> AppState().apply {
                radioFiltro = saved.getValue("radio") as Double
                personasFiltro = saved.getValue("personas") as Int
                especialidadFiltro = saved.getValue("especialidad") as String
                ubicacionActual = saved.getValue("ubicacion") as String
                notificacionEnviada = saved.getValue("permisoSolicitado") as Boolean
                comunaFiltro = saved["comuna"] as? String ?: "Todas"
                userLat = saved["lat"] as? Double ?: userLat
                userLon = saved["lon"] as? Double ?: userLon
            } }
        )
    }

    var radioFiltro by mutableDoubleStateOf(5.0)
    var comunaFiltro by mutableStateOf("Todas")
    var personasFiltro by mutableIntStateOf(4)
    var especialidadFiltro by mutableStateOf("")
    var ubicacionActual by mutableStateOf("Viña del Mar, Centro")
    var userLat by mutableDoubleStateOf(-33.0153) // Respaldo por defecto Viña del Mar: -33.0153
    var userLon by mutableDoubleStateOf(-71.5500) // Respaldo por defecto Viña del Mar: -71.5500
    var notificacionEnviada by mutableStateOf(false)
}
