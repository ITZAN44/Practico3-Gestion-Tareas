package com.example.practico_3.ui.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.practico_3.data.entidades.Etiqueta
import com.example.practico_3.data.entidades.TareaConEtiquetas
import com.example.practico_3.ui.viewmodels.CriterioOrdenamiento
import com.example.practico_3.ui.viewmodels.TareaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    viewModel: TareaViewModel,
    onNavigateToCreate: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onNavigateToEtiquetas: () -> Unit
) {
    val tareas by viewModel.tareasFiltradas.collectAsStateWithLifecycle(initialValue = emptyList())
    val etiquetas by viewModel.todasLasEtiquetas.collectAsStateWithLifecycle(initialValue = emptyList())

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreate) {
                Text("+", style = MaterialTheme.typography.headlineSmall)
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Mis Tareas", style = MaterialTheme.typography.headlineLarge)

                Button(onClick = onNavigateToEtiquetas) {
                    Text("Etiquetas")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = viewModel.consultaBusqueda,
                    onValueChange = { viewModel.updateConsultaBusqueda(it) },
                    label = { Text("Buscar por nombre") },
                    modifier = Modifier.weight(1f),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (viewModel.consultaBusqueda.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateConsultaBusqueda("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true
                )
                SeccionOrdenamiento(viewModel)
            }
            SeccionFiltros(viewModel, etiquetas)
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 80.dp) // Espacio para el FAB
            ) {
                items(tareas, key = { it.tarea.id }) { tareaConEtiquetas ->
                    TareaItem(
                        tareaConEtiquetas = tareaConEtiquetas,
                        onToggleCompletion = { viewModel.cambiarEstadoCompletado(tareaConEtiquetas.tarea) },
                        onDelete = { viewModel.eliminarTarea(tareaConEtiquetas.tarea) },
                        onClick = { onNavigateToDetail(tareaConEtiquetas.tarea.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun SeccionOrdenamiento(viewModel: TareaViewModel) {
    var showSortMenu by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { showSortMenu = true }) {
            Icon(Icons.Default.FilterList, contentDescription = "Ordenamiento")
        }
        DropdownMenu(
            expanded = showSortMenu,
            onDismissRequest = { showSortMenu = false }
        ) {
            Text(
                "Ordenar por",
                modifier = Modifier.padding(16.dp, 8.dp),
                style = MaterialTheme.typography.labelLarge
            )
            DropdownMenuItem(
                text = { Text("Título") },
                onClick = {
                    viewModel.actualizarOrdenamiento(CriterioOrdenamiento.TITULO)
                    showSortMenu = false
                },
                trailingIcon = { if (viewModel.criterioOrdenamiento == CriterioOrdenamiento.TITULO) Text("✓") }
            )
            DropdownMenuItem(
                text = { Text("Prioridad") },
                onClick = {
                    viewModel.actualizarOrdenamiento(CriterioOrdenamiento.PRIORIDAD)
                    showSortMenu = false
                },
                trailingIcon = { if (viewModel.criterioOrdenamiento == CriterioOrdenamiento.PRIORIDAD) Text("✓") }
            )
            DropdownMenuItem(
                text = { Text("Fecha Creación") },
                onClick = {
                    viewModel.actualizarOrdenamiento(CriterioOrdenamiento.FECHA_CREACION)
                    showSortMenu = false
                },
                trailingIcon = { if (viewModel.criterioOrdenamiento == CriterioOrdenamiento.FECHA_CREACION) Text("✓") }
            )
            DropdownMenuItem(
                text = { Text("Fecha Vencimiento") },
                onClick = {
                    viewModel.actualizarOrdenamiento(CriterioOrdenamiento.FECHA_VENCIMIENTO)
                    showSortMenu = false
                },
                trailingIcon = { if (viewModel.criterioOrdenamiento == CriterioOrdenamiento.FECHA_VENCIMIENTO) Text("✓") }
            )
        }
    }
}

@Composable
fun SeccionFiltros(viewModel: TareaViewModel, etiquetas: List<Etiqueta>) {
    var showEstadoMenu by remember { mutableStateOf(false) }
    var showPrioridadMenu by remember { mutableStateOf(false) }
    var showEtiquetaMenu by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "Filtrar por: ", style = MaterialTheme.typography.titleMedium)
        Box {
            OutlinedButton(onClick = { showEstadoMenu = true }) {
                Text("Estado")
            }
            DropdownMenu(
                expanded = showEstadoMenu,
                onDismissRequest = { showEstadoMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Todos") },
                    onClick = { viewModel.actualizarFiltroEstado(null); showEstadoMenu = false },
                    trailingIcon = { if (viewModel.filtroEstado == null) Text("✓") }
                )
                DropdownMenuItem(
                    text = { Text("Completadas") },
                    onClick = { viewModel.actualizarFiltroEstado(true); showEstadoMenu = false },
                    trailingIcon = { if (viewModel.filtroEstado == true) Text("✓") }
                )
                DropdownMenuItem(
                    text = { Text("Pendientes") },
                    onClick = { viewModel.actualizarFiltroEstado(false); showEstadoMenu = false },
                    trailingIcon = { if (viewModel.filtroEstado == false) Text("✓") }
                )
            }
        }
        Box {
            OutlinedButton(onClick = { showPrioridadMenu = true }) {
                Text("Prioridad")
            }
            DropdownMenu(
                expanded = showPrioridadMenu,
                onDismissRequest = { showPrioridadMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Todas") },
                    onClick = { viewModel.actualizarFiltroPrioridad(null); showPrioridadMenu = false },
                    trailingIcon = { if (viewModel.filtroPrioridad == null) Text("✓") }
                )
                DropdownMenuItem(
                    text = { Text("Alta") },
                    onClick = { viewModel.actualizarFiltroPrioridad(2); showPrioridadMenu = false },
                    trailingIcon = { if (viewModel.filtroPrioridad == 2) Text("✓") }
                )
                DropdownMenuItem(
                    text = { Text("Media") },
                    onClick = { viewModel.actualizarFiltroPrioridad(1); showPrioridadMenu = false },
                    trailingIcon = { if (viewModel.filtroPrioridad == 1) Text("✓") }
                )
                DropdownMenuItem(
                    text = { Text("Baja") },
                    onClick = { viewModel.actualizarFiltroPrioridad(0); showPrioridadMenu = false },
                    trailingIcon = { if (viewModel.filtroPrioridad == 0) Text("✓") }
                )
            }
        }
        Box {
            OutlinedButton(onClick = { showEtiquetaMenu = true }) {
                Text("Etiqueta")
            }
            DropdownMenu(
                expanded = showEtiquetaMenu,
                onDismissRequest = { showEtiquetaMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Todas") },
                    onClick = { viewModel.actualizarFiltroEtiqueta(null); showEtiquetaMenu = false },
                    trailingIcon = { if (viewModel.filtroEtiquetaId == null) Text("✓") }
                )
                etiquetas.forEach { etiqueta ->
                    DropdownMenuItem(
                        text = { Text(etiqueta.nombre) },
                        onClick = {
                            viewModel.actualizarFiltroEtiqueta(etiqueta.id); showEtiquetaMenu = false
                        },
                        trailingIcon = { if (viewModel.filtroEtiquetaId == etiqueta.id) Text("✓") }
                    )
                }
            }
        }
        IconButton(onClick = { viewModel.limpiarFiltros() }) {
            Icon(
                Icons.Default.Clear,
                contentDescription = "Limpiar filtros",
                tint = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
fun TareaItem(
    tareaConEtiquetas: TareaConEtiquetas,
    onToggleCompletion: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val colorPrioridad = when (tareaConEtiquetas.tarea.prioridad) {
        2 -> Color(0xFFE57373) // Rojo suave
        1 -> Color(0xFFFFB74D) // Naranja suave
        else -> Color(0xFF81C784) // Verde suave
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = tareaConEtiquetas.tarea.estaCompletada, onCheckedChange = { onToggleCompletion() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tareaConEtiquetas.tarea.titulo, style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (tareaConEtiquetas.tarea.estaCompletada) TextDecoration.LineThrough else null
                )
                if (tareaConEtiquetas.tarea.fechaVencimiento != null) {
                    val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                    val fechaStr = sdf.format(java.util.Date(tareaConEtiquetas.tarea.fechaVencimiento))
                    Text(
                        text = "Vence: $fechaStr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = colorPrioridad.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = "Prioridad: " + when (tareaConEtiquetas.tarea.prioridad) {
                            2 -> "Alta"
                            1 -> "Media"
                            else -> "Baja"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = colorPrioridad
                    )
                }
                if (tareaConEtiquetas.etiquetas.isNotEmpty()) {
                    Text(
                        text = "Etiquetas: " + tareaConEtiquetas.etiquetas.joinToString { it.nombre },
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = if (tareaConEtiquetas.tarea.estaCompletada)
                        MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = if (tareaConEtiquetas.tarea.estaCompletada) "Completada" else "Pendiente",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = if (tareaConEtiquetas.tarea.estaCompletada)
                            MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.error,
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
