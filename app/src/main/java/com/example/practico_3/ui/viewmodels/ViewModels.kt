package com.example.practico_3.ui.viewmodels

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.repositorios.*
import com.example.practico_3.data.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class CriterioOrdenamiento {
    TITULO, PRIORIDAD, FECHA_CREACION, FECHA_VENCIMIENTO
}

class TareaViewModel(application: Application) : AndroidViewModel(application) {
    private val tareaDao = BaseDeDatos.getDatabase(application).tareaDao()
    private val etiquetaDao = BaseDeDatos.getDatabase(application).etiquetaDao()
    val repositorio = TareaRepositorio(tareaDao)
    val etiquetaRepositorio = EtiquetaRepositorio(etiquetaDao)
    
    val todasLasEtiquetas = etiquetaRepositorio.todasLasEtiquetas

    var consultaBusqueda by mutableStateOf("")
        private set
    var filtroEstado by mutableStateOf<Boolean?>(null) // null = Todos, true = Completadas, false = Pendientes
        private set
    var filtroPrioridad by mutableStateOf<Int?>(null) // null = Todas, 0=Baja, 1=Media, 2=Alta
        private set
    var filtroEtiquetaId by mutableStateOf<Int?>(null) // null = Todas
        private set
    var criterioOrdenamiento by mutableStateOf(CriterioOrdenamiento.FECHA_CREACION)
        private set
    fun updateConsultaBusqueda(query: String) {
        consultaBusqueda = query
    }
    fun actualizarFiltroEstado(estado: Boolean?) {
        filtroEstado = estado
    }
    fun actualizarFiltroPrioridad(prioridad: Int?) {
        filtroPrioridad = prioridad
    }
    fun actualizarFiltroEtiqueta(etiquetaId: Int?) {
        filtroEtiquetaId = etiquetaId
    }
    fun actualizarOrdenamiento(criterio: CriterioOrdenamiento) {
        criterioOrdenamiento = criterio
    }

    fun limpiarFiltros() {
        consultaBusqueda = ""
        filtroEstado = null
        filtroPrioridad = null
        filtroEtiquetaId = null
        criterioOrdenamiento = CriterioOrdenamiento.FECHA_CREACION
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val tareasFiltradas = snapshotFlow { 
        FilterState(consultaBusqueda, filtroEstado, filtroPrioridad, filtroEtiquetaId, criterioOrdenamiento) 
    }.flatMapLatest { filters ->
        repositorio.obtenerTareasFiltradas(
            filters.query,
            filters.estado,
            filters.prioridad,
            filters.etiquetaId,
            filters.orden.name
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todasLasTareas = repositorio.todasLasTareas

    fun obtenerTarea(id: Int) = repositorio.obtenerTareaPorId(id)

    fun agregarTarea(titulo: String, descripcion: String?, fechaVencimiento: Long?, prioridad: Int, etiquetasIds: List<Int> = emptyList()) = viewModelScope.launch {
        val tarea = Tarea(titulo = titulo, descripcion = descripcion, fechaVencimiento = fechaVencimiento, prioridad = prioridad)
        val id = repositorio.insertar(tarea)
        etiquetasIds.forEach { etiquetaId ->
            repositorio.agregarEtiquetaATarea(id.toInt(), etiquetaId)
        }
    }

    fun actualizarTarea(tarea: Tarea) = viewModelScope.launch { repositorio.actualizar(tarea) }
    fun eliminarTarea(tarea: Tarea) = viewModelScope.launch { repositorio.eliminar(tarea) }
    
    fun cambiarEstadoCompletado(tarea: Tarea) = viewModelScope.launch {
        repositorio.actualizar(tarea.copy(estaCompletada = !tarea.estaCompletada))
    }
    fun agregarEtiquetaATarea(tareaId: Int, etiquetaId: Int) = viewModelScope.launch {
        repositorio.agregarEtiquetaATarea(tareaId, etiquetaId)
    }
    fun removerEtiquetaDeTarea(tareaId: Int, etiquetaId: Int) = viewModelScope.launch {
        repositorio.removerEtiquetaDeTarea(tareaId, etiquetaId)
    }
    fun sincronizarEtiquetasDeTarea(tareaId: Int, etiquetasNuevasIds: List<Int>) = viewModelScope.launch {
        val tareaConEtiquetas = repositorio.obtenerTareaPorId(tareaId).first()
        val actualesIds = tareaConEtiquetas.etiquetas.map { it.id }
        
        actualesIds.forEach { id ->
            if (id !in etiquetasNuevasIds) {
                repositorio.removerEtiquetaDeTarea(tareaId, id)
            }
        }
        
        etiquetasNuevasIds.forEach { id ->
            if (id !in actualesIds) {
                repositorio.agregarEtiquetaATarea(tareaId, id)
            }
        }
    }
    fun agregarEtiqueta(nombre: String) = viewModelScope.launch {
        etiquetaRepositorio.insertar(Etiqueta(nombre = nombre))
    }
    fun eliminarEtiqueta(etiqueta: Etiqueta) = viewModelScope.launch {
        etiquetaRepositorio.eliminar(etiqueta)
    }
}

data class FilterState(
    val query: String,
    val estado: Boolean?,
    val prioridad: Int?,
    val etiquetaId: Int?,
    val orden: CriterioOrdenamiento
)
