package com.example.cocinacapital

import com.example.cocinacapital.utils.Validaciones
import org.junit.Assert.*
import org.junit.Test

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

}
