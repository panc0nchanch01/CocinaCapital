package com.example.cocinacapital.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [LocalEntity::class, UsuarioEntity::class, TicketEntity::class], version = 9, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun localDao(): LocalDao
    abstract fun usuarioDao(): UsuarioDao
    abstract fun ticketDao(): TicketDao

    companion object {
        internal val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE locales ADD COLUMN drawableResId INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE locales ADD COLUMN comuna TEXT NOT NULL DEFAULT 'Viña del Mar'")
                db.execSQL("""
                    UPDATE locales SET comuna = CASE
                        WHEN direccion LIKE '%Concón%' OR direccion LIKE '%Concon%' THEN 'Concón'
                        WHEN direccion LIKE '%Valparaíso%' OR direccion LIKE '%Valparaiso%' THEN 'Valparaíso'
                        ELSE 'Viña del Mar'
                    END
                """.trimIndent())
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cocina_capital_db"
                )
                    .addMigrations(MIGRATION_8_9)
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
