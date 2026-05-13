package com.example.practico_3.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.practico_3.data.entidades.TareaConEtiquetas

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(viewModel: TareaViewModel, onNavigateToCreate: () -> Unit, onNavigateToDetail: (Int) -> Unit, onNavigateToEtiquetas: () -> Unit) {
    val tareas by viewModel.todasLasTareas.collectAsStateWithLifecycle(initialValue = emptyList())
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Tareas") },
                actions = {
                    Button(onClick = onNavigateToEtiquetas) {
                        Text("Etiquetas")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreate) {
                Text("+")
            }
        }
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            items(tareas) { tareaConEtiquetas ->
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

@Composable
fun TareaItem(tareaConEtiquetas: TareaConEtiquetas, onToggleCompletion: () -> Unit, onDelete: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = tareaConEtiquetas.tarea.estaCompletada, onCheckedChange = { onToggleCompletion() })
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = tareaConEtiquetas.tarea.titulo, style = MaterialTheme.typography.titleMedium)
                Text(text = "Prioridad: " + when(tareaConEtiquetas.tarea.prioridad) { 2 -> "Alta"; 1 -> "Media"; else -> "Baja" }, style = MaterialTheme.typography.bodySmall)
                if (tareaConEtiquetas.etiquetas.isNotEmpty()) {
                    Text(text = "Etiquetas: " + tareaConEtiquetas.etiquetas.joinToString { it.nombre }, style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(onClick = onDelete) {
                Text("X")
            }
        }
    }
}
