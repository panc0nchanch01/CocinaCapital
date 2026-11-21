package com.example.cocinacapital.utils

import java.text.NumberFormat
import java.util.Locale

object FormatoUtils {

    fun formatearPrecioCLP(monto: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("es", "CL"))
        return "$${formatter.format(monto)}"
    }

    fun formatearDireccionLimpia(direccion: String, comuna: String): String {
        val dir = direccion.trim()
        val com = comuna.trim()
        if (com.isNotBlank() && dir.contains(com, ignoreCase = true)) {
            return dir
        }
        return if (com.isNotBlank()) "$dir, $com" else dir
    }

    fun formatearDistancia(distanciaKm: Double): String {
        return if (distanciaKm < 0.1) {
            "a menos de 100 m"
        } else {
            val distFormateada = String.format(Locale.US, "%.1f", distanciaKm)
            "a $distFormateada km"
        }
    }
}