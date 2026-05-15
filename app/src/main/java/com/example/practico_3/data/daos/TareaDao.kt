package com.example.practico_3.data.daos

import com.example.practico_3.data.entidades.*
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
    @Transaction
    @Query("SELECT * FROM tareas WHERE prioridad = :prioridadId")
    fun getTareaByPrioridad(prioridadId: Int): Flow<TareaConEtiquetas>
    @Transaction
    @Query("SELECT * FROM tareas WHERE esta_completada = :flag")
    fun getTareaByEstado(flag: Boolean): Flow<TareaConEtiquetas>

    @Transaction
    @Query("""
        SELECT * FROM tareas 
        WHERE (:query = '' OR titulo LIKE '%' || :query || '%')
        AND (:estado IS NULL OR esta_completada = :estado)
        AND (:prioridad IS NULL OR prioridad = :prioridad)
        AND (:etiquetaId IS NULL OR id IN (SELECT tareaId FROM tarea_etiqueta_cross_ref WHERE etiquetaId = :etiquetaId))
        ORDER BY 
            CASE WHEN :orden = 'TITULO' THEN titulo END ASC,
            CASE WHEN :orden = 'PRIORIDAD' THEN prioridad END DESC,
            CASE WHEN :orden = 'FECHA_CREACION' THEN fecha_creacion END DESC,
            CASE WHEN :orden = 'FECHA_VENCIMIENTO' THEN CASE WHEN fecha_vencimiento IS NULL THEN 1 ELSE 0 END END ASC,
            CASE WHEN :orden = 'FECHA_VENCIMIENTO' THEN fecha_vencimiento END ASC,
            id ASC
    """)
    fun getTareasFiltradas(
        query: String,
        estado: Boolean?,
        prioridad: Int?,
        etiquetaId: Int?,
        orden: String
    ): Flow<List<TareaConEtiquetas>>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertTareaEtiquetaCrossRef(crossRef: TareaEtiquetaCrossRef): Long
    @Delete
    fun deleteTareaEtiquetaCrossRef(crossRef: TareaEtiquetaCrossRef): Int
}

