package com.example.cocinacapital

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.cocinacapital.data.room.AppDatabase
import com.example.cocinacapital.data.room.LocalEntity
import com.example.cocinacapital.data.room.TicketEntity
import com.example.cocinacapital.data.room.UsuarioEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

class MigracionCatalogoTest {
    @Test fun conservaCuentaTicketYLocalAlActualizarDesdeVersion8() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val nombre = "prueba-migracion-${UUID.randomUUID()}"
        val usuario = UsuarioEntity(id = 7, nombre = "Cliente", email = "cliente@example.org", saldo = 35000)
        val ticket = TicketEntity(id = 2, usuarioId = 7, localNombre = "Local", localDireccion = "Concón",
            codigoManual = "CC-1234-V", montoConsumo = 20000, montoTicket = 15000)
        val local = LocalEntity(id = 3, nombre = "Local", especialidad = "Pastas", direccion = "Concón",
            valorConsumo = 20000, valorConTicket = 15000, calificacion = 4.5, resenas = 1, comuna = "Concón")

        try {
            val original = Room.databaseBuilder(context, AppDatabase::class.java, nombre).build()
            try {
                original.usuarioDao().insertarUsuario(usuario)
                original.ticketDao().insertarTicket(ticket)
                original.localDao().insertar(local)
            } finally {
                original.close()
            }

            // Reconstruye solo la tabla que cambió, con las columnas de la versión anterior.
            SQLiteDatabase.openDatabase(context.getDatabasePath(nombre).path, null, SQLiteDatabase.OPEN_READWRITE).use { db ->
                db.execSQL("ALTER TABLE locales RENAME TO locales_v9")
                db.execSQL("""
                    CREATE TABLE locales (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        nombre TEXT NOT NULL, especialidad TEXT NOT NULL, direccion TEXT NOT NULL,
                        distanciaKm REAL NOT NULL, valorConsumo INTEGER NOT NULL,
                        valorConTicket INTEGER NOT NULL, calificacion REAL NOT NULL,
                        resenas INTEGER NOT NULL, imagenUrl TEXT NOT NULL, ranking TEXT NOT NULL,
                        horarioLimite TEXT NOT NULL, beneficioExtra TEXT NOT NULL,
                        horaValidaCanje TEXT NOT NULL, lat REAL NOT NULL, lon REAL NOT NULL
                    )
                """.trimIndent())
                db.execSQL("""
                    INSERT INTO locales SELECT id, nombre, especialidad, direccion, distanciaKm,
                        valorConsumo, valorConTicket, calificacion, resenas, imagenUrl, ranking,
                        horarioLimite, beneficioExtra, horaValidaCanje, lat, lon FROM locales_v9
                """.trimIndent())
                db.execSQL("DROP TABLE locales_v9")
                db.version = 8
            }

            val actualizada = Room.databaseBuilder(context, AppDatabase::class.java, nombre)
                .addMigrations(AppDatabase.MIGRATION_8_9).build()
            try {
                assertEquals(usuario, actualizada.usuarioDao().obtenerUsuarioPorEmail(usuario.email))
                assertEquals(listOf(ticket), actualizada.ticketDao().obtenerTicketsPorUsuario(usuario.id))
                assertEquals(listOf(local), actualizada.localDao().obtenerTodos())
            } finally {
                actualizada.close()
            }
        } finally {
            context.deleteDatabase(nombre)
        }
    }
}
