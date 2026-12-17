package com.example.studyflow.presentation.timer

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyflow.R
import com.example.studyflow.presentation.components.AppCard
import com.example.studyflow.ui.theme.Spacing
import com.example.studyflow.ui.theme.StudyFlowTheme

@Composable
fun TimerRoute(viewModel: TimerViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) { viewModel.onScreenShown() }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted)
        viewModel.onStart()
    }

    TimerScreen(
        uiState = uiState,
        onDurationSelected = viewModel::onDurationSelected,
        onStartClick = {
            val needsRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !uiState.notificationsAllowed
            if (needsRequest) permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) else viewModel.onStart()
        },
        onPauseClick = viewModel::onPause,
        onResetClick = viewModel::onReset,
        onClearTask = viewModel::onClearTask,
        onOpenSettingsClick = {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            context.startActivity(intent)
        },
        onDismissError = viewModel::onErrorShown
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    uiState: TimerUiState,
    onDurationSelected: (Int) -> Unit,
    onStartClick: () -> Unit,
    onPauseClick: () -> Unit,
    onResetClick: () -> Unit,
    onClearTask: () -> Unit,
    onOpenSettingsClick: () -> Unit,
    onDismissError: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(stringResource(R.string.timer_title), style = MaterialTheme.typography.headlineMedium)
                        Text(
                            stringResource(R.string.timer_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.ScreenHorizontal, vertical = Spacing.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.Large)
        ) {
            if (uiState.taskTitle != null) {
                AppCard {
                    Row(
                        modifier = Modifier.padding(start = Spacing.Medium),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.taskTitle,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onClearTask) {
                            Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.timer_clear_task))
                        }
                    }
                }
            }

            Box(modifier = Modifier.size(240.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { uiState.progress },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 12.dp,
                    trackColor = colors.outlineVariant,
                    strokeCap = StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formatTime(uiState.remainingSeconds), style = MaterialTheme.typography.displayLarge)
                    Text(
                        text = durationLabel(uiState.selectedSeconds),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                items(uiState.durations, key = { it }) { seconds ->
                    FilterChip(
                        selected = uiState.selectedSeconds == seconds,
                        onClick = { onDurationSelected(seconds) },
                        enabled = !uiState.isRunning,
                        label = { Text(durationLabel(seconds)) }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
                FilledTonalIconButton(onClick = onResetClick, modifier = Modifier.size(52.dp)) {
                    Icon(Icons.Outlined.Replay, contentDescription = stringResource(R.string.button_reset))
                }
                Button(
                    onClick = if (uiState.isRunning) onPauseClick else onStartClick,
                    modifier = Modifier.height(56.dp),
                    shape = MaterialTheme.shapes.extraLarge
                ) {
                    Icon(
                        imageVector = if (uiState.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null
                    )
                    Text(
                        text = stringResource(if (uiState.isRunning) R.string.button_pause else R.string.button_start),
                        modifier = Modifier.padding(start = Spacing.Small, end = Spacing.Small)
                    )
                }
            }

            AnimatedVisibility(visible = uiState.isFinished) {
                Text(
                    stringResource(R.string.timer_finished),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.primary
                )
            }

            Text(
                stringResource(R.string.timer_hint),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            AnimatedVisibility(visible = uiState.errorMessageRes != null) {
                PermissionErrorCard(
                    message = uiState.errorMessageRes?.let { stringResource(it) }.orEmpty(),
                    onOpenSettingsClick = onOpenSettingsClick,
                    onDismiss = onDismissError
                )
            }
        }
    }
}

@Composable
private fun PermissionErrorCard(message: String, onOpenSettingsClick: () -> Unit, onDismiss: () -> Unit) {
    AppCard {
        Column(modifier = Modifier.padding(Spacing.Medium), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                TextButton(onClick = onOpenSettingsClick) { Text(stringResource(R.string.button_open_settings)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.button_ok)) }
            }
        }
    }
}

private fun formatTime(totalSeconds: Int): String = "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)

@Composable
private fun durationLabel(seconds: Int): String =
    if (seconds < 60) stringResource(R.string.timer_seconds, seconds) else stringResource(R.string.timer_minutes, seconds / 60)

@Preview(showBackground = true)
@Composable
fun TimerPreview() {
    StudyFlowTheme {
        TimerScreen(
            uiState = TimerUiState(remainingSeconds = 18 * 60 + 42, isRunning = true, taskTitle = "Android final presentation"),
            onDurationSelected = {}, onStartClick = {}, onPauseClick = {}, onResetClick = {},
            onClearTask = {}, onOpenSettingsClick = {}, onDismissError = {}
        )
    }
}

@Preview(showBackground = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun TimerDarkPreview() {
    StudyFlowTheme(darkTheme = true) {
        TimerScreen(
            uiState = TimerUiState(),
            onDurationSelected = {}, onStartClick = {}, onPauseClick = {}, onResetClick = {},
            onClearTask = {}, onOpenSettingsClick = {}, onDismissError = {}
        )
    }
}
