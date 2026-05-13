package com.example.practico_3.data

import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.daos.*
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities = [Tarea::class, Etiqueta::class, TareaEtiquetaCrossRef::class], version = 1, exportSchema = false)
abstract class BaseDeDatos : RoomDatabase() {
    abstract fun tareaDao(): TareaDao
    abstract fun etiquetaDao(): EtiquetaDao
    companion object {
        @Volatile
        private var INSTANCE: BaseDeDatos? = null
        fun getDatabase(context: Context): BaseDeDatos {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BaseDeDatos::class.java,
                    "base_de_datos_tareas"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

