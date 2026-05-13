package com.example.practico_3.data.daos

import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.daos.*
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao
interface TareaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTarea(tarea: Tarea): Long
    @Update
    fun updateTarea(tarea: Tarea): Int
    @Delete
    fun deleteTarea(tarea: Tarea): Int
    @Transaction
    @Query("SELECT * FROM tareas")
    fun getAllTareas(): Flow<List<TareaConEtiquetas>>
    @Transaction
    @Query("SELECT * FROM tareas WHERE id = :tareaId")
    fun getTareaById(tareaId: Int): Flow<TareaConEtiquetas>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertTareaEtiquetaCrossRef(crossRef: TareaEtiquetaCrossRef): Long
    @Delete
    fun deleteTareaEtiquetaCrossRef(crossRef: TareaEtiquetaCrossRef): Int
}

