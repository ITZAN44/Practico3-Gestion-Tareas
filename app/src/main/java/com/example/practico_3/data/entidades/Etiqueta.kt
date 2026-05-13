package com.example.practico_3.data.entidades

import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.daos.*
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "etiquetas")
data class Etiqueta(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String
)

