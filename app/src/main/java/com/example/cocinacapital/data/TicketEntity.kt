package com.example.cocinacapital.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tickets")
data class TicketEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuarioId: Int = 0,
    val localNombre: String,
    val localDireccion: String,
    val codigoManual: String,
    val montoConsumo: Int,
    val montoTicket: Int,
    val tiempoRestante: String = "44:59",
    val estado: String = "Activo"
)
