package com.example.studyflow

import com.example.studyflow.ui.theme.GradientTopAppBar
import androidx.compose.ui.res.stringResource
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import com.example.studyflow.domain.analytics.AnalyticsTracker
import com.example.studyflow.presentation.TasksState
import com.example.studyflow.presentation.HomeViewModel
import com.example.studyflow.ui.theme.StudyFlowTheme
import com.example.studyflow.domain.model.StudyTask
import com.example.studyflow.presentation.HomeRoute
import com.example.studyflow.presentation.auth.LoginRoute
import com.example.studyflow.presentation.auth.LoginViewModel
import com.example.studyflow.presentation.timer.TimerRoute
import com.example.studyflow.presentation.timer.TimerViewModel
import com.example.studyflow.presentation.previewTasks

object Spacing {
    val Small = 8.dp
    val Medium = 16.dp
    val Large = 24.dp
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.d("MainActivity", "onCreate")

        val isDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        enableEdgeToEdge(
            statusBarStyle = if (isDark) {
                SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
            } else {
                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
            }
        )

        setContent {
            StudyFlowTheme {
                StudyFlowApp()
            }
        }
    }

    override fun onStart() { super.onStart(); android.util.Log.d("MainActivity", "onStart") }
    override fun onResume() { super.onResume(); android.util.Log.d("MainActivity", "onResume") }
    override fun onPause() { android.util.Log.d("MainActivity", "onPause"); super.onPause() }
    override fun onStop() { android.util.Log.d("MainActivity", "onStop"); super.onStop() }
    override fun onDestroy() { android.util.Log.d("MainActivity", "onDestroy"); super.onDestroy() }
}

@Composable
fun StudyFlowApp() {
    val navController = rememberNavController()
    val homeViewModel: HomeViewModel = koinViewModel()
    val timerViewModel: TimerViewModel = koinViewModel()
    val loginViewModel: LoginViewModel = koinViewModel()
    val analytics: AnalyticsTracker = koinInject()
    val startDestination = remember {
        if (loginViewModel.uiState.value.isSignedIn) "home" else "login"
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LaunchedEffect(Unit) { analytics.logScreenView("login") }
            LoginRoute(
                viewModel = loginViewModel,
                onSignedIn = {
                    homeViewModel.onRetry()
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            LaunchedEffect(Unit) { analytics.logScreenView("home") }
            HomeRoute(
                viewModel = homeViewModel,
                onTaskClick = { taskId ->
                    navController.navigate("details/$taskId")
                },
                onProfileClick = {
                    navController.navigate("profile")
                },
                onTimerClick = {
                    navController.navigate("timer")
                }
            )
        }

        composable(
            route = "details/{taskId}",
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            LaunchedEffect(Unit) { analytics.logScreenView("task_details") }
            val uiState by homeViewModel.uiState.collectAsStateWithLifecycle()
            val taskId = backStackEntry.arguments?.getString("taskId").orEmpty()
            val task = (uiState.tasksState as? TasksState.Success)?.tasks?.firstOrNull { it.id == taskId }

            if (task != null) {
                DetailScreen(
                    task = task,
                    isFavorite = task.id in uiState.favoriteTaskIds,
                    onFavoriteClick = { homeViewModel.onFavouriteClick(task.id) },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }

        composable("timer") {
            LaunchedEffect(Unit) { analytics.logScreenView("timer") }
            TimerRoute(
                viewModel = timerViewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("profile") {
            LaunchedEffect(Unit) { analytics.logScreenView("profile") }
            ProfileScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSignOutClick = {
                    loginViewModel.onSignOut()
                    navController.navigate("login") {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    task: StudyTask,
    isFavorite: Boolean,
    onFavoriteClick: () -> Unit,
    onBackClick: () -> Unit
) {

    Scaffold(
        topBar = {
            GradientTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.detail_title)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
                    ) {
                        Text(
                            text = stringResource(R.string.icon_back),
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Spacing.Medium),
            verticalArrangement = Arrangement.spacedBy(
                Spacing.Medium
            )
        ) {

            Image(
                painter = painterResource(
                    id = R.drawable.study_flow_icon
                ),
                contentDescription = stringResource(R.string.detail_image_description),
                modifier = Modifier
                    .size(100.dp)
                    .align(Alignment.CenterHorizontally)
            )

            Text(
                text = task.title,
                style = MaterialTheme.typography.headlineMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            InfoRow(
                label = stringResource(R.string.label_subject),
                value = task.subject
            )

            InfoRow(
                label = stringResource(R.string.label_deadline),
                value = task.deadline
            )

            InfoRow(
                label = stringResource(R.string.label_priority),
                value = task.priority
            )

            Text(
                text = task.description,
                style = MaterialTheme.typography.bodyLarge
            )

            Button(
                onClick = onFavoriteClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isFavorite) {
                        stringResource(R.string.favorite_added)
                    } else {
                        stringResource(R.string.favorite_add)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBackClick: () -> Unit,
    onSignOutClick: () -> Unit
) {

    Scaffold(
        topBar = {
            GradientTopAppBar(
                title = {
                    Text(stringResource(R.string.profile_title))
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
                    ) {
                        Text(
                            text = stringResource(R.string.icon_back),
                            style = MaterialTheme.typography.headlineSmall
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Spacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                Spacing.Medium
            )
        ) {

            Image(
                painter = painterResource(
                    id = R.drawable.study_flow_icon
                ),
                contentDescription = stringResource(R.string.profile_image_description),
                modifier = Modifier.size(110.dp)
            )

            Text(
                text = stringResource(R.string.profile_name),
                style = MaterialTheme.typography.headlineMedium
            )

            SectionHeader(
                title = stringResource(R.string.section_statistics)
            )

            StatCard(
                title = stringResource(R.string.stat_completed),
                value = "12"
            )

            StatCard(
                title = stringResource(R.string.stat_in_progress),
                value = "5"
            )

            StatCard(
                title = stringResource(R.string.stat_subjects),
                value = "6"
            )

            Button(
                onClick = onSignOutClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.auth_sign_out))
            }
        }
    }
}

@Composable
fun TaskCard(
    task: StudyTask,
    onClick: () -> Unit,
    isFavorite: Boolean = false,
    onFavoriteClick: () -> Unit = {},
    onDoneChange: (Boolean) -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Column(
            modifier = Modifier.padding(Spacing.Medium)
        ) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = task.done,
                    onCheckedChange = onDoneChange
                )
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.done) TextDecoration.LineThrough else null,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(
                modifier = Modifier.height(
                    Spacing.Small
                )
            )

            Text(
                text = task.subject,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = stringResource(R.string.task_due, task.deadline),
                style = MaterialTheme.typography.bodyMedium
            )
            Row {
                TextButton(onClick = onFavoriteClick) {
                    Text(if (isFavorite) stringResource(R.string.task_favorite) else stringResource(R.string.task_add_favorite))
                }
                TextButton(onClick = onDeleteClick) {
                    Text(
                        text = stringResource(R.string.button_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryChip(
    category: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(category)
        }
    )
}

@Composable
fun SectionHeader(
    title: String
) {

    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(
            vertical = Spacing.Medium
        )
    )
}

@Composable
fun InfoRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun StatCard(
    title: String,
    value: String
) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Medium),
            horizontalArrangement =
                Arrangement.SpaceBetween,
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}

@Preview(
    showBackground = true
)
@Composable
fun DetailScreenPreview() {

    StudyFlowTheme {
        DetailScreen(
            task = previewTasks.first(),
            isFavorite = false,
            onFavoriteClick = {},
            onBackClick = {}
        )
    }
}

@Preview(
    showBackground = true
)
@Composable
fun ProfileScreenPreview() {

    StudyFlowTheme {
        ProfileScreen(
            onBackClick = {},
            onSignOutClick = {}
        )
    }
}
