package com.example.cocinacapital

import com.example.cocinacapital.data.room.*
import com.example.cocinacapital.domain.Beneficios
import org.junit.Assert.*
import org.junit.Test

class BeneficiosTest {
    private val cliente = UsuarioEntity(id = 7, nombre = "Ana", email = "ana@example.org", saldo = 10000)
    private val local = LocalEntity(nombre = "Local", especialidad = "Pizza", direccion = "Centro",
        valorConsumo = 18000, valorConTicket = 10000, calificacion = 4.5, resenas = 14)

    @Test fun compraConSaldoExactoGeneraTicketDelUsuario() {
        val (actualizado, ticket) = Beneficios.comprar(cliente, local)
        assertEquals(0, actualizado.saldo)
        assertEquals(1, actualizado.ticketsActivos)
        assertEquals(cliente.id, ticket.usuarioId)
        assertEquals(local.nombre, ticket.localNombre)
        assertEquals(local.valorConTicket, ticket.montoTicket)
        assertTrue(ticket.codigoManual.matches(Regex("CC-[0-9]{4}-V")))
    }

    @Test fun fondosInsuficientesYPreciosInvalidos() {
        for (precio in listOf(10001, 0, -1)) {
            assertThrows(IllegalArgumentException::class.java) {
                Beneficios.comprar(cliente, local.copy(valorConTicket = precio))
            }
        }
    }

    @Test fun radioInclusivoYEspecialidadEnAmbosSentidos() {
        for (filtro in listOf("", "Todas", "piz", "Pizza y pastas")) {
            assertTrue(Beneficios.incluir(2.0, 2.0, "Pizza", filtro))
        }
        assertFalse(Beneficios.incluir(2.1, 2.0, "Pizza", ""))
        assertFalse(Beneficios.incluir(1.0, 2.0, "Pizza", "Sushi"))
    }
}
