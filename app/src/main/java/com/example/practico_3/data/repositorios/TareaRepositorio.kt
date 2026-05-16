package com.example.practico_3.data.repositorios

import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.daos.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
class TareaRepositorio(private val tareaDao: TareaDao) {
    suspend fun insertar(tarea: Tarea): Long = withContext(Dispatchers.IO) {
        tareaDao.insertTarea(tarea)
    }
    suspend fun actualizar(tarea: Tarea) = withContext(Dispatchers.IO) {
        tareaDao.updateTarea(tarea)
    }
    suspend fun eliminar(tarea: Tarea) = withContext(Dispatchers.IO) {
        tareaDao.deleteTarea(tarea)
    }
    fun obtenerTareaPorId(id: Int): Flow<TareaConEtiquetas> {
        return tareaDao.getTareaById(id)
    }
    fun obtenerTareasFiltradas(query: String, estado: Boolean?, prioridad: Int?, etiquetaId: Int?, orden: String): Flow<List<TareaConEtiquetas>> {
        return tareaDao.getTareasFiltradas(query, estado, prioridad, etiquetaId, orden)
    }
    suspend fun agregarEtiquetaATarea(tareaId: Int, etiquetaId: Int) = withContext(Dispatchers.IO) {
        tareaDao.insertTareaEtiquetaCrossRef(TareaEtiquetaCrossRef(tareaId, etiquetaId))
    }
    suspend fun removerEtiquetaDeTarea(tareaId: Int, etiquetaId: Int) = withContext(Dispatchers.IO) {
        tareaDao.deleteTareaEtiquetaCrossRef(TareaEtiquetaCrossRef(tareaId, etiquetaId))
    }
}

