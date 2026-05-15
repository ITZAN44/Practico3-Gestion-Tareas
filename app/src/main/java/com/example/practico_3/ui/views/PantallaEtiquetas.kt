package com.example.practico_3.ui.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.practico_3.ui.viewmodels.TareaViewModel

@Composable
fun PantallaEtiquetas(viewModel: TareaViewModel, onNavigateBack: () -> Unit) {
    val etiquetas by viewModel.todasLasEtiquetas.collectAsStateWithLifecycle(initialValue = emptyList())
    var nuevaEtiqueta by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Gestión de Etiquetas") },
                navigationIcon = {
                    Button(onClick = onNavigateBack, modifier = Modifier.padding(start = 8.dp)) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            // Crear nueva etiqueta
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = nuevaEtiqueta,
                    onValueChange = { nuevaEtiqueta = it },
                    label = { Text("Nombre de la etiqueta") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    if (nuevaEtiqueta.isNotBlank()) {
                        viewModel.agregarEtiqueta(nuevaEtiqueta)
                        nuevaEtiqueta = ""
                    }
                }) {
                    Text("Crear")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            // Lista global de etiquetas funcionales
            LazyColumn {
                items(etiquetas) { etiqueta ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(etiqueta.nombre, modifier = Modifier.weight(1f))
                        Button(
                            onClick = { viewModel.eliminarEtiqueta(etiqueta) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }
    }
}

