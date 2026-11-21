package com.example.cocinacapital.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface LocalDao {
    @Insert
    suspend fun insertar(local: LocalEntity): Long

    @Insert
    suspend fun insertarTodos(locales: List<LocalEntity>)

    @Query("SELECT * FROM locales")
    suspend fun obtenerTodos(): List<LocalEntity>

    @Update
    suspend fun actualizarLocal(local: LocalEntity)
}
