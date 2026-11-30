package com.example.cocinacapital.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "locales")
data class LocalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val especialidad: String,
    val direccion: String,
    val distanciaKm: Double = 1.0,
    val valorConsumo: Int,
    val valorConTicket: Int,
    val calificacion: Double,
    val resenas: Int,
    val imagenUrl: String = "",
    val ranking: String = "1°",
    val horarioLimite: String = "Hasta 21:00 hrs",
    val beneficioExtra: String = "Torta de regalo o postre de cortesía incluido",
    val horaValidaCanje: String = "12:00 - 20:00 hrs",
    val lat: Double = -33.0245,
    val lon: Double = -71.5518,
    val drawableResId: Int = 0,
    val comuna: String = "Viña del Mar"
)

internal fun comunaDesdeDireccion(direccion: String): String = when {
    direccion.contains("Concón", true) || direccion.contains("Concon", true) -> "Concón"
    direccion.contains("Valparaíso", true) || direccion.contains("Valparaiso", true) -> "Valparaíso"
    else -> "Viña del Mar"
}
