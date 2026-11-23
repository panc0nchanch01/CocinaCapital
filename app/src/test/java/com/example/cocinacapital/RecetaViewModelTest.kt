package com.example.cocinacapital

import com.example.cocinacapital.data.remote.*
import com.example.cocinacapital.ui.views.RecetaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class RecetaViewModelTest {
    @Test fun muestraErrorYRecuperaSugerenciaAlReintentar() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            var falla = true
            val api = object : RecetasApi {
                override suspend fun sugerir(): Recetas {
                    if (falla) throw IOException()
                    return Recetas(listOf(Receta("Empanadas", "Chile")))
                }
            }
            val modelo = RecetaViewModel(CartaRepository(api))
            assertEquals("Buscando receta…", modelo.sugerencia)
            advanceUntilIdle()
            assertEquals("Receta no disponible", modelo.sugerencia)
            falla = false
            modelo.cargar()
            advanceUntilIdle()
            assertEquals("Empanadas · Chile", modelo.sugerencia)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
