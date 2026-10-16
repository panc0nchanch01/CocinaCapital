package com.example.cocinacapital.data.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "locales",
    indices = [Index(value = ["nombre"], unique = true)]
)
data class LocalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val especialidad: String,
    val direccion: String,
    val distanciaKm: Double,
    val valorConsumo: Int,
    val valorConTicket: Int,
    val calificacion: Double,
    val resenas: Int,
    val imagenUrl: String = "",
    val ranking: String = "1°",
    val horarioLimite: String = "Hasta 21:00 hrs",
    val beneficioExtra: String = "Torta de regalo o postre de cortesía incluido"
)