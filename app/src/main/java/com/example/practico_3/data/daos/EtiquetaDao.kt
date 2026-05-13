package com.example.practico_3.data.daos

import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.daos.*
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao
interface EtiquetaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertEtiqueta(etiqueta: Etiqueta): Long
    @Delete
    fun deleteEtiqueta(etiqueta: Etiqueta): Int
    @Query("SELECT * FROM etiquetas")
    fun getAllEtiquetas(): Flow<List<Etiqueta>>
}

