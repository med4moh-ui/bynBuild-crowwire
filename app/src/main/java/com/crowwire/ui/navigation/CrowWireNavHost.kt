package com.crowwire.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.crowwire.ui.editor.EditorScreen
import com.crowwire.ui.export.ExportScreen
import com.crowwire.ui.flow.FlowScreen
import com.crowwire.ui.preview.PreviewScreen
import com.crowwire.ui.projects.ProjectsScreen
import com.crowwire.ui.wizard.WizardScreen

@Composable
fun CrowWireNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = ProjectsRoute) {
        composable<ProjectsRoute> {
            ProjectsScreen(
                onNewProject = { navController.navigate(WizardRoute) },
                onOpenProject = { id -> navController.navigate(EditorRoute(id)) }
            )
        }
        composable<WizardRoute> {
            WizardScreen(
                onBack = { navController.popBackStack() },
                onCreated = { id ->
                    navController.navigate(EditorRoute(id)) {
                        popUpTo<ProjectsRoute>()
                    }
                }
            )
        }
        composable<EditorRoute> { entry ->
            val route = entry.toRoute<EditorRoute>()
            EditorScreen(
                onBack = { navController.popBackStack() },
                onPreview = { navController.navigate(PreviewRoute(route.projectId)) },
                onFlow = { navController.navigate(FlowRoute(route.projectId)) },
                onExport = { navController.navigate(ExportRoute(route.projectId)) }
            )
        }
        composable<FlowRoute> { entry ->
            val route = entry.toRoute<FlowRoute>()
            FlowScreen(
                onBack = { navController.popBackStack() },
                onExport = { navController.navigate(ExportRoute(route.projectId)) }
            )
        }
        composable<PreviewRoute> {
            PreviewScreen(onClose = { navController.popBackStack() })
        }
        composable<ExportRoute> {
            ExportScreen(onBack = { navController.popBackStack() })
        }
    }
}
