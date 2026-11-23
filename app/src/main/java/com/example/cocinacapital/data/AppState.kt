package com.example.cocinacapital.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class AppState {
    companion object {
        val Saver = androidx.compose.runtime.saveable.mapSaver(
            save = { state: AppState -> mapOf(
                "radio" to state.radioFiltro, "personas" to state.personasFiltro,
                "especialidad" to state.especialidadFiltro, "ubicacion" to state.ubicacionActual,
                "permisoSolicitado" to state.notificacionEnviada
            ) },
            restore = { saved -> AppState().apply {
                radioFiltro = saved.getValue("radio") as Double
                personasFiltro = saved.getValue("personas") as Int
                especialidadFiltro = saved.getValue("especialidad") as String
                ubicacionActual = saved.getValue("ubicacion") as String
                notificacionEnviada = saved.getValue("permisoSolicitado") as Boolean
            } }
        )
    }

    var radioFiltro by mutableStateOf(2.0)
    var personasFiltro by mutableIntStateOf(4)
    var especialidadFiltro by mutableStateOf("Comida Italiana")
    var ubicacionActual by mutableStateOf("Viña del Mar, Centro")
    var notificacionEnviada by mutableStateOf(false)
}
