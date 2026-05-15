package com.example.practico_3.ui.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.FlowRow
import com.example.practico_3.ui.viewmodels.TareaViewModel
import kotlinx.coroutines.flow.flowOf
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioTarea(viewModel: TareaViewModel, tareaId: Int? = null, onNavigateBack: () -> Unit) {
    val tareaConEtiquetas by (if (tareaId != null) viewModel.obtenerTarea(tareaId) else flowOf(null))
        .collectAsStateWithLifecycle(initialValue = null)

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var prioridad by remember { mutableIntStateOf(1) }
    var fechaVencimiento by remember { mutableStateOf("") }
    var mostrarError by remember { mutableStateOf(false) }

    // Para gestionar etiquetas locales en el formulario
    val todasLasEtiquetas by viewModel.todasLasEtiquetas.collectAsStateWithLifecycle(initialValue = emptyList())
    val etiquetasSeleccionadas = remember { mutableStateListOf<Int>() }

    var isDataLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(tareaConEtiquetas) {
        if (!isDataLoaded && tareaConEtiquetas != null) {
            tareaConEtiquetas?.tarea?.let {
                titulo = it.titulo
                descripcion = it.descripcion ?: ""
                prioridad = it.prioridad
                fechaVencimiento = it.fechaVencimiento?.let { f ->
                    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                    sdf.format(Date(f))
                } ?: ""
                
                // Cargar etiquetas actuales de la tarea
                etiquetasSeleccionadas.clear()
                tareaConEtiquetas?.etiquetas?.map { e -> e.id }?.let { ids ->
                    etiquetasSeleccionadas.addAll(ids)
                }
                isDataLoaded = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TextField(
            value = titulo,
            onValueChange = {
                titulo = it
                mostrarError = false
            },
            label = { Text("Titulo (Obligatorio)") },
            modifier = Modifier.fillMaxWidth(),
            isError = mostrarError
        )
        if (mostrarError) {
            Text("El título es obligatorio.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = descripcion, 
            onValueChange = { descripcion = it }, 
            label = { Text("Descripcion (opcional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        TextField(
            value = fechaVencimiento,
            onValueChange = { fechaVencimiento = it },
            label = { Text("Fecha de Vencimiento (dia/mes/año) opcional") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Text("Prioridad", style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            FilterChip(
                selected = prioridad == 0,
                onClick = { prioridad = 0 },
                label = { Text("Baja") }
            )
            FilterChip(
                selected = prioridad == 1,
                onClick = { prioridad = 1 },
                label = { Text("Media") }
            )
            FilterChip(
                selected = prioridad == 2,
                onClick = { prioridad = 2 },
                label = { Text("Alta") }
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        if (tareaId != null && tareaConEtiquetas != null) {
            val fechaCreacionStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(
                Date(tareaConEtiquetas!!.tarea.fechaCreacion)
            )
            Text("Creada el: $fechaCreacionStr", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // --- PUNTO 3: Asociación de Etiquetas ---
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))
        Text("Asociar Etiquetas", style = MaterialTheme.typography.titleMedium)

        if (todasLasEtiquetas.isEmpty()) {
            Text(
                "No hay etiquetas creadas. Puedes gestionarlas en la pantalla de Etiquetas.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary
            )
        } else {
            // Usamos FlowRow para que las etiquetas se acomoden automáticamente
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                todasLasEtiquetas.forEach { etiqueta ->
                    FilterChip(
                        selected = etiquetasSeleccionadas.contains(etiqueta.id),
                        onClick = {
                            if (etiquetasSeleccionadas.contains(etiqueta.id)) {
                                etiquetasSeleccionadas.remove(etiqueta.id)
                            } else {
                                etiquetasSeleccionadas.add(etiqueta.id)
                            }
                        },
                        label = { Text(etiqueta.nombre) }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        // --- FIN PUNTO 3 ---

        Button(
            onClick = {
                if (titulo.isBlank()) {
                    mostrarError = true
                } else {
                    val fechaLong = try {
                        if (fechaVencimiento.isNotBlank()) {
                            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(fechaVencimiento)?.time
                        } else null
                    } catch (e: Exception) {
                        null
                    }

                    if (tareaId != null && tareaConEtiquetas != null) {
                        // Actualizar tarea
                        viewModel.actualizarTarea(
                            tareaConEtiquetas!!.tarea.copy(
                                titulo = titulo,
                                descripcion = descripcion.takeIf { it.isNotBlank() },
                                prioridad = prioridad,
                                fechaVencimiento = fechaLong
                            )
                        )
                        // Sincronizar etiquetas (esto es más simple si borramos y re-insertamos en el Repo, 
                        // pero aquí lo haremos manual o ajustando el repo)
                        // Para simplificar, vamos a añadir los métodos necesarios al ViewModel o Repo
                        viewModel.sincronizarEtiquetasDeTarea(tareaId, etiquetasSeleccionadas.toList())
                    } else {
                        // Crear nueva tarea con etiquetas
                        viewModel.agregarTarea(titulo, descripcion.takeIf { it.isNotBlank() }, fechaLong, prioridad, etiquetasSeleccionadas.toList())
                    }
                    onNavigateBack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (tareaId != null) "Actualizar Tarea" else "Guardar Tarea")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onNavigateBack, modifier = Modifier.fillMaxWidth()) {
            Text("Cancelar")
        }
    }
}

