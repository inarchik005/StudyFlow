package com.example.studyflow.presentation.timer

import com.example.studyflow.ui.theme.GradientTopAppBar
import com.example.studyflow.R
import androidx.compose.ui.res.stringResource
import android.Manifest
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyflow.Spacing
import com.example.studyflow.ui.theme.StudyFlowTheme

@Composable
fun TimerRoute(
    viewModel: TimerViewModel,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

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
            val needsRequest = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !uiState.notificationsAllowed
            if (needsRequest) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onStart()
            }
        },
        onPauseClick = viewModel::onPause,
        onResetClick = viewModel::onReset,
        onOpenSettingsClick = {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            context.startActivity(intent)
        },
        onDismissError = viewModel::onErrorShown,
        onBackClick = onBackClick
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
    onOpenSettingsClick: () -> Unit,
    onDismissError: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            GradientTopAppBar(
                title = { Text(stringResource(R.string.timer_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Text(text = stringResource(R.string.icon_back), style = MaterialTheme.typography.headlineSmall)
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.Large)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                items(uiState.durations) { seconds ->
                    FilterChip(
                        selected = uiState.selectedSeconds == seconds,
                        onClick = { onDurationSelected(seconds) },
                        enabled = !uiState.isRunning,
                        label = { Text(durationLabel(seconds)) }
                    )
                }
            }

            Text(
                text = formatTime(uiState.remainingSeconds),
                style = MaterialTheme.typography.displayLarge
            )

            LinearProgressIndicator(
                progress = {
                    if (uiState.selectedSeconds == 0) 0f
                    else uiState.remainingSeconds.toFloat() / uiState.selectedSeconds
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.isFinished) {
                Text(
                    text = stringResource(R.string.timer_finished),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
                if (uiState.isRunning) {
                    Button(onClick = onPauseClick) { Text(stringResource(R.string.button_pause)) }
                } else {
                    Button(onClick = onStartClick) { Text(stringResource(R.string.button_start)) }
                }
                OutlinedButton(onClick = onResetClick) { Text(stringResource(R.string.button_reset)) }
            }

            if (uiState.errorMessageRes != null) {
                PermissionErrorCard(
                    message = stringResource(uiState.errorMessageRes),
                    onOpenSettingsClick = onOpenSettingsClick,
                    onDismiss = onDismissError
                )
            }
        }
    }
}

@Composable
fun PermissionErrorCard(
    message: String,
    onOpenSettingsClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(Spacing.Medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = TextAlign.Start
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                TextButton(onClick = onOpenSettingsClick) { Text(stringResource(R.string.button_open_settings)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.button_ok)) }
            }
        }
    }
}

private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Composable
private fun durationLabel(seconds: Int): String {
    return if (seconds < 60) {
        stringResource(R.string.timer_seconds, seconds)
    } else {
        stringResource(R.string.timer_minutes, seconds / 60)
    }
}

@Composable
private fun TimerPreview(uiState: TimerUiState) {
    StudyFlowTheme {
        TimerScreen(
            uiState = uiState,
            onDurationSelected = {}, onStartClick = {}, onPauseClick = {}, onResetClick = {},
            onOpenSettingsClick = {}, onDismissError = {}, onBackClick = {}
        )
    }
}

@Preview(name = "Timer idle", showBackground = true)
@Composable
fun TimerIdlePreview() {
    TimerPreview(TimerUiState())
}

@Preview(name = "Timer running dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun TimerRunningPreview() {
    TimerPreview(TimerUiState(remainingSeconds = 14 * 60 + 5, isRunning = true))
}

@Preview(name = "Permission denied", showBackground = true)
@Composable
fun TimerDeniedPreview() {
    TimerPreview(
        TimerUiState(
            remainingSeconds = 0,
            isFinished = true,
            notificationsAllowed = false,
            errorMessageRes = R.string.timer_permission_denied
        )
    )
}
