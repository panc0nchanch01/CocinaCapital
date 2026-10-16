package com.example.cocinacapital.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TicketDao {
    @Query("SELECT * FROM tickets ORDER BY id DESC")
    suspend fun obtenerTodos(): List<TicketEntity>

    @Query("SELECT * FROM tickets ORDER BY id DESC LIMIT 1")
    suspend fun obtenerUltimoTicket(): TicketEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTicket(ticket: TicketEntity)

    @Query("DELETE FROM tickets")
    suspend fun borrarTodosLosTickets()
}