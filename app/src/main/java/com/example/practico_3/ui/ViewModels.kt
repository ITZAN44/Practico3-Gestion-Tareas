package com.example.practico_3.ui
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.practico_3.data.entidades.*
import com.example.practico_3.data.repositorios.*
import com.example.practico_3.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
class TareaViewModel(application: Application) : AndroidViewModel(application) {
    private val tareaDao = BaseDeDatos.getDatabase(application).tareaDao()
    private val etiquetaDao = BaseDeDatos.getDatabase(application).etiquetaDao()
    val repositorio = TareaRepositorio(tareaDao)
    val etiquetaRepositorio = EtiquetaRepositorio(etiquetaDao)
    val todasLasTareas = repositorio.todasLasTareas
    val todasLasEtiquetas = etiquetaRepositorio.todasLasEtiquetas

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
