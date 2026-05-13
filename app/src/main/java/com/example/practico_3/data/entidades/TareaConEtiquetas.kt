package com.example.practico_3.data.entidades

import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.daos.*
import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
data class TareaConEtiquetas(
    @Embedded val tarea: Tarea,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = TareaEtiquetaCrossRef::class,
            parentColumn = "tareaId",
            entityColumn = "etiquetaId"
        )
    )
    val etiquetas: List<Etiqueta>
)

