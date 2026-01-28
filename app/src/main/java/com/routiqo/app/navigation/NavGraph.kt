package com.routiqo.app.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.routiqo.app.data.model.Task
import com.routiqo.app.data.repository.TaskRepositoryImpl
import com.routiqo.app.ui.screens.addtask.AddTaskScreen
import com.routiqo.app.ui.screens.addtask.AddTaskViewModel
import com.routiqo.app.ui.screens.edittask.EditTaskScreen
import com.routiqo.app.ui.screens.edittask.EditTaskViewModel
import com.routiqo.app.ui.screens.settings.SettingsScreen
import com.routiqo.app.ui.screens.weekly.WeeklySheetScreen
import com.routiqo.app.ui.screens.weekly.WeeklySheetViewModel
import com.routiqo.app.ui.theme.ThemeMode

/**
 * Main navigation graph for the app.
 */
@Composable
fun NavGraph(
    navController: NavHostController,
    currentThemeMode: ThemeMode,
    onThemeModeChange: (ThemeMode) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { TaskRepositoryImpl(context) }

    // Store the task to edit temporarily
    val taskToEdit = remember { mutableMapOf<String, Task>() }

    NavHost(
        navController = navController,
        startDestination = Screen.WeeklySheet.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(300)
            )
        }
    ) {
        composable(route = Screen.WeeklySheet.route) {
            val viewModel: WeeklySheetViewModel = viewModel(
                factory = WeeklySheetViewModel.Factory(repository)
            )
            WeeklySheetScreen(
                viewModel = viewModel,
                onAddTaskClick = {
                    navController.navigate(Screen.AddTask.route)
                },
                onEditTaskClick = { task ->
                    taskToEdit[task.id] = task
                    navController.navigate(Screen.EditTask.createRoute(task.id))
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(route = Screen.AddTask.route) {
            val viewModel: AddTaskViewModel = viewModel(
                factory = AddTaskViewModel.Factory(repository, context)
            )
            AddTaskScreen(
                viewModel = viewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.EditTask.route,
            arguments = listOf(navArgument("taskId") { type = NavType.StringType })
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId") ?: return@composable
            val task = taskToEdit[taskId] ?: return@composable
            
            val viewModel: EditTaskViewModel = viewModel(
                factory = EditTaskViewModel.Factory(repository, context)
            )
            EditTaskScreen(
                viewModel = viewModel,
                task = task,
                onNavigateBack = {
                    taskToEdit.remove(taskId)
                    navController.popBackStack()
                }
            )
        }

        composable(route = Screen.Settings.route) {
            SettingsScreen(
                currentThemeMode = currentThemeMode,
                onThemeModeChange = onThemeModeChange,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
