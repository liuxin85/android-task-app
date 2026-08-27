package com.example.demo.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private const val TASK_LIST_ROUTE = "task_list"
private const val ADD_TASK_ROUTE = "add_task"

@Composable
fun TaskApp() {
    val viewModel: TaskViewModel = hiltViewModel()
    val tasks by viewModel.tasks.collectAsState()
    val importState by viewModel.importState.collectAsState()
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = TASK_LIST_ROUTE) {
        composable(TASK_LIST_ROUTE) {
            TaskListScreen(
                tasks = tasks,
                importState = importState,
                onAddClick = { navController.navigate(ADD_TASK_ROUTE) },
                onImportClick = viewModel::importSampleTasks,
                onTaskCheckedChange = viewModel::toggleTask,
                onDeleteConfirmed = viewModel::deleteTask,
            )
        }
        composable(ADD_TASK_ROUTE) {
            AddTaskScreen(
                onNavigateBack = navController::popBackStack,
                onSaveTask = { title ->
                    viewModel.addTask(title)
                    navController.popBackStack()
                },
            )
        }
    }
}
