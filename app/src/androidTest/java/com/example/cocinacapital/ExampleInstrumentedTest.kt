package com.example.cocinacapital

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cocinacapital.data.room.*
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleInstrumentedTest {
    @Test fun historialRoomSeparaUsuarios() = runBlocking {
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(contexto, AppDatabase::class.java).build()
        try {
            val ticket = TicketEntity(usuarioId = 1, localNombre = "Local de prueba",
                localDireccion = "Centro", codigoManual = "CC-1234-V", montoConsumo = 1000, montoTicket = 500)
            db.ticketDao().insertarTicket(ticket)
            db.ticketDao().insertarTicket(ticket.copy(usuarioId = 2, codigoManual = "CC-5678-V"))
            assertEquals(listOf("CC-1234-V"), db.ticketDao().obtenerTicketsPorUsuario(1).map { it.codigoManual })
            assertEquals(2, db.ticketDao().obtenerTodos().size)
        } finally { db.close() }
    }
}