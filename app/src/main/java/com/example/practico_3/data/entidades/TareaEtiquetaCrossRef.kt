package com.example.practico_3.data.entidades

import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.daos.*
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "tarea_etiqueta_cross_ref",
    primaryKeys = ["tareaId", "etiquetaId"],
    foreignKeys = [
        ForeignKey(
            entity = Tarea::class,
            parentColumns = ["id"],
            childColumns = ["tareaId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Etiqueta::class,
            parentColumns = ["id"],
            childColumns = ["etiquetaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tareaId"), Index("etiquetaId")]
)
data class TareaEtiquetaCrossRef(
    val tareaId: Int,
    val etiquetaId: Int
)

