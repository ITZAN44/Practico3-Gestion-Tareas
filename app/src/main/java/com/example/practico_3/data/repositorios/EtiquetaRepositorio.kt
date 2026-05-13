package com.example.practico_3.data.repositorios

import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.daos.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
class EtiquetaRepositorio(private val etiquetaDao: EtiquetaDao) {
    val todasLasEtiquetas: Flow<List<Etiqueta>> = etiquetaDao.getAllEtiquetas()
    suspend fun insertar(etiqueta: Etiqueta) = withContext(Dispatchers.IO) {
        etiquetaDao.insertEtiqueta(etiqueta)
    }
    suspend fun eliminar(etiqueta: Etiqueta) = withContext(Dispatchers.IO) {
        etiquetaDao.deleteEtiqueta(etiqueta)
    }
}

