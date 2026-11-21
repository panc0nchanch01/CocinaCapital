package com.example.cocinacapital.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val email: String,
    val contrasena: String = "",
    val telefono: String = "+56 9 1234 5678",
    val ticketsActivos: Int = 0,
    val sesionActiva: Boolean = false,
    val saldo: Int = 50000,
    val esAdmin: Boolean = false
)
