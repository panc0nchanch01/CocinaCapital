package com.example.cocinacapital.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locales")
data class LocalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val especialidad: String,
    val direccion: String,
    val distanciaKm: Double,
    val valorConsumo: Int,
    val valorConTicket: Int,
    val calificacion: Double,
    val resenas: Int
)