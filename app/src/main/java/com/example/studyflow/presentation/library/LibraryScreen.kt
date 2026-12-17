package com.example.studyflow.presentation.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyflow.R
import com.example.studyflow.domain.model.SampleTask
import com.example.studyflow.presentation.components.AppCard
import com.example.studyflow.presentation.components.EmptyState
import com.example.studyflow.presentation.components.ErrorState
import com.example.studyflow.presentation.components.LoadingState
import com.example.studyflow.presentation.components.SubjectTag
import com.example.studyflow.ui.theme.Spacing
import com.example.studyflow.ui.theme.StudyFlowTheme

@Composable
fun LibraryRoute(viewModel: LibraryViewModel, onBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LibraryScreen(
        uiState = uiState,
        onBack = onBack,
        onRefresh = viewModel::refresh,
        onAdd = viewModel::onAdd,
        onMessageShown = viewModel::onMessageShown
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    uiState: LibraryUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onAdd: (SampleTask) -> Unit,
    onMessageShown: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = uiState.messageRes?.let { stringResource(it) }
    val colors = MaterialTheme.colorScheme

    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text(stringResource(R.string.library_title), style = MaterialTheme.typography.titleLarge) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.button_back))
                        }
                    },
                    actions = {
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Outlined.Refresh, contentDescription = stringResource(R.string.button_refresh))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background)
                )
                AnimatedVisibility(visible = uiState.isRefreshing) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = Spacing.ScreenHorizontal, vertical = Spacing.Small),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small)
        ) {
            item(key = "intro") {
                Text(
                    stringResource(R.string.library_intro),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = Spacing.XSmall)
                )
            }
            if (uiState.isOffline) {
                item(key = "offline") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.surfaceVariant, MaterialTheme.shapes.medium)
                            .padding(Spacing.Medium),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Outlined.CloudOff, contentDescription = null, tint = colors.onSurfaceVariant)
                        Text(stringResource(R.string.library_offline), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            when (val state = uiState.listState) {
                LibraryListState.Loading -> item(key = "loading") { LoadingState() }
                LibraryListState.Empty -> item(key = "empty") {
                    EmptyState(Icons.Outlined.Inbox, R.string.library_empty_title, R.string.library_empty_body)
                }
                is LibraryListState.Error -> item(key = "error") {
                    ErrorState(Icons.Outlined.WifiOff, state.messageRes, onRefresh)
                }
                is LibraryListState.Content -> items(state.samples, key = { it.id }) { sample ->
                    SampleCard(
                        sample = sample,
                        added = sample.id in uiState.addedIds,
                        onAdd = { onAdd(sample) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun SampleCard(sample: SampleTask, added: Boolean, onAdd: () -> Unit, modifier: Modifier = Modifier) {
    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(Spacing.Medium), verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small), verticalAlignment = Alignment.CenterVertically) {
                SubjectTag(sample.subject)
                Text(
                    pluralStringResource(R.plurals.due_in_days, sample.dueInDays, sample.dueInDays),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(sample.title, style = MaterialTheme.typography.titleMedium)
            if (sample.description.isNotBlank()) {
                Text(
                    sample.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (added) {
                FilledTonalButton(onClick = {}, enabled = false) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(stringResource(R.string.library_added), modifier = Modifier.padding(start = Spacing.Small))
                }
            } else {
                Button(onClick = onAdd) { Text(stringResource(R.string.library_add)) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LibraryPreview() {
    StudyFlowTheme {
        LibraryScreen(
            uiState = LibraryUiState(
                listState = LibraryListState.Content(
                    listOf(SampleTask(1, "Review Kotlin coroutines", "Programming", "Suspend functions and scopes.", "Medium", 2))
                ),
                isOffline = true
            ),
            onBack = {}, onRefresh = {}, onAdd = {}, onMessageShown = {}
        )
    }
}
