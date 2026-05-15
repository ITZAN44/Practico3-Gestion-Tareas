package com.example.practico_3
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.practico_3.ui.views.FormularioTarea
import com.example.practico_3.ui.views.PantallaPrincipal
import com.example.practico_3.ui.views.PantallaEtiquetas
import com.example.practico_3.ui.viewmodels.TareaViewModel
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val viewModel: TareaViewModel = viewModel()
            NavHost(navController = navController, startDestination = "task_list") {
                composable("task_list") {
                    PantallaPrincipal(
                        viewModel = viewModel,
                        onNavigateToCreate = { navController.navigate("task_form") },
                        onNavigateToDetail = { taskId -> navController.navigate("task_form/$taskId") },
                        onNavigateToEtiquetas = { navController.navigate("labels_manage") }
                    )
                }
                composable("task_form") {
                    FormularioTarea(
                        viewModel = viewModel,
                        tareaId = null,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
                composable("task_form/{taskId}") { backStackEntry ->
                    val taskId = backStackEntry.arguments?.getString("taskId")?.toIntOrNull()
                    FormularioTarea(
                        viewModel = viewModel,
                        tareaId = taskId,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
                composable("labels_manage") {
                    PantallaEtiquetas(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
