package com.example.cocinacapital

import com.example.cocinacapital.utils.Validaciones
import com.example.cocinacapital.data.remote.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class LogicaTest {
    @Test fun limitesDeGrupo() {
        for (n in listOf(0, 21)) assertFalse(Validaciones.validarCantidadPersonas(n).exitoso)
        for (n in listOf(1, 20)) assertTrue(Validaciones.validarCantidadPersonas(n).exitoso)
    }

    @Test fun camposObligatorios() {
        assertTrue(Validaciones.validarNombre("Ana").exitoso)
        assertTrue(Validaciones.validarEspecialidad("Pastas").exitoso)
        assertNotNull(Validaciones.validarNombre(" ").mensajeError)
        assertNotNull(Validaciones.validarEspecialidad("").mensajeError)
    }

    @Test fun credenciales() {
        for (email in listOf("", "sin-arroba")) assertFalse(Validaciones.validarEmail(email).exitoso)
        assertTrue(Validaciones.validarEmail("  ana@demo.cl ").exitoso)
        for (clave in listOf(" ", "123")) assertFalse(Validaciones.validarContrasena(clave).exitoso)
        assertTrue(Validaciones.validarContrasena("1234").exitoso)
    }

    private fun repositorio(vararg recetas: Receta) = CartaRepository(object : RecetasApi {
        override suspend fun sugerir() = Recetas(recetas.toList())
    })

    @Test fun recetaConOrigenYSinOrigen() = runBlocking {
        assertEquals("Cazuela · Chile", repositorio(Receta("Cazuela", "Chile")).sugerencia())
        assertEquals("Cazuela", repositorio(Receta("Cazuela", null)).sugerencia())
    }

    @Test fun respuestaVaciaOIncompleta() = runBlocking {
        assertEquals("Sin recetas disponibles", repositorio().sugerencia())
        assertEquals("Sin recetas disponibles", repositorio(Receta(" ", "Chile")).sugerencia())
    }

    @Test(expected = IOException::class) fun fallaDeRedLlegaAlConsumidor() {
        runBlocking {
            CartaRepository(object : RecetasApi {
                override suspend fun sugerir(): Recetas = throw IOException()
            }).sugerencia()
        }
    }
}
