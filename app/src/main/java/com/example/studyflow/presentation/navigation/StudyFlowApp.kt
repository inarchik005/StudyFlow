package com.example.studyflow.presentation.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studyflow.R
import com.example.studyflow.presentation.auth.LoginRoute
import com.example.studyflow.presentation.detail.TaskDetailRoute
import com.example.studyflow.presentation.detail.TaskDetailViewModel
import com.example.studyflow.presentation.library.LibraryRoute
import com.example.studyflow.presentation.profile.ProfileRoute
import com.example.studyflow.presentation.tasks.TasksRoute
import com.example.studyflow.presentation.timer.TimerRoute
import com.example.studyflow.presentation.timer.TimerViewModel
import org.koin.androidx.compose.koinViewModel

object Routes {
    const val LOGIN = "login"
    const val TASKS = "tasks"
    const val FOCUS = "focus"
    const val PROFILE = "profile"
    const val LIBRARY = "library"
    const val DETAIL = "details/{${TaskDetailViewModel.TASK_ID_ARG}}"
    fun detail(taskId: String) = "details/$taskId"
}

private data class Tab(val route: String, @StringRes val labelRes: Int, val icon: ImageVector)

private val tabs = listOf(
    Tab(Routes.TASKS, R.string.tab_tasks, Icons.Outlined.TaskAlt),
    Tab(Routes.FOCUS, R.string.tab_focus, Icons.Outlined.Timer),
    Tab(Routes.PROFILE, R.string.tab_profile, Icons.Outlined.Person)
)

@Composable
fun StudyFlowApp(isSignedIn: Boolean) {
    val navController = rememberNavController()
    val timerViewModel: TimerViewModel = koinViewModel()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { navController.openTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.labelRes)) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (isSignedIn) Routes.TASKS else Routes.LOGIN,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.LOGIN) {
                LoginRoute(
                    viewModel = koinViewModel(),
                    onSignedIn = {
                        navController.navigate(Routes.TASKS) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.TASKS) {
                TasksRoute(
                    viewModel = koinViewModel(),
                    onTaskClick = { taskId -> navController.navigate(Routes.detail(taskId)) },
                    onLibraryClick = { navController.navigate(Routes.LIBRARY) }
                )
            }
            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument(TaskDetailViewModel.TASK_ID_ARG) { type = NavType.StringType })
            ) {
                TaskDetailRoute(
                    viewModel = koinViewModel(),
                    onBack = { navController.popBackStack() },
                    onFocusClick = { title ->
                        timerViewModel.onTaskSelected(title)
                        navController.openTab(Routes.FOCUS)
                    }
                )
            }
            composable(Routes.FOCUS) {
                TimerRoute(viewModel = timerViewModel)
            }
            composable(Routes.PROFILE) {
                ProfileRoute(
                    viewModel = koinViewModel(),
                    onLibraryClick = { navController.navigate(Routes.LIBRARY) },
                    onSignedOut = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
            composable(Routes.LIBRARY) {
                LibraryRoute(viewModel = koinViewModel(), onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun NavHostController.openTab(route: String) {
    navigate(route) {
        popUpTo(Routes.TASKS) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
