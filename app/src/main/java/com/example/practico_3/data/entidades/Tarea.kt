package com.example.practico_3.data.entidades

import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.daos.*
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "tareas")
data class Tarea(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val descripcion: String? = null,
    @ColumnInfo(name = "fecha_vencimiento") val fechaVencimiento: Long? = null,
    val prioridad: Int = 0, // 0: Baja, 1: Media, 2: Alta
    @ColumnInfo(name = "esta_completada") val estaCompletada: Boolean = false,
    @ColumnInfo(name = "fecha_creacion") val fechaCreacion: Long = System.currentTimeMillis()
)

