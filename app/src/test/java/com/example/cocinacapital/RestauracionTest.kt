package com.example.cocinacapital

import androidx.compose.runtime.saveable.SaverScope
import com.example.cocinacapital.data.AppState
import org.junit.Assert.*
import org.junit.Test

class RestauracionTest {
    @Test fun restauraPreferenciasYSolicitudDePermiso() {
        val antes = AppState().apply {
            radioFiltro = 8.5
            personasFiltro = 6
            especialidadFiltro = "Pastas"
            ubicacionActual = "Concón"
            notificacionEnviada = true
        }
        val guardado = with(AppState.Saver) { SaverScope { true }.save(antes) }
        val despues = requireNotNull(AppState.Saver.restore(requireNotNull(guardado)))
        assertEquals(8.5, despues.radioFiltro, 0.0)
        assertEquals(6, despues.personasFiltro)
        assertEquals("Pastas", despues.especialidadFiltro)
        assertEquals("Concón", despues.ubicacionActual)
        assertTrue(despues.notificacionEnviada)
    }
}