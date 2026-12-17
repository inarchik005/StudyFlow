package com.example.studyflow.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyflow.R
import com.example.studyflow.domain.model.TaskStats
import com.example.studyflow.domain.model.ThemeMode
import com.example.studyflow.presentation.components.AppCard
import com.example.studyflow.presentation.components.SectionLabel
import com.example.studyflow.presentation.components.StatTile
import com.example.studyflow.ui.theme.Spacing
import com.example.studyflow.ui.theme.StudyFlowTheme

@Composable
fun ProfileRoute(
    viewModel: ProfileViewModel,
    onLibraryClick: () -> Unit,
    onSignedOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.isSignedOut) {
        if (uiState.isSignedOut) onSignedOut()
    }
    ProfileScreen(
        uiState = uiState,
        onThemeSelected = viewModel::onThemeSelected,
        onNameSave = viewModel::onNameSave,
        onLibraryClick = onLibraryClick,
        onSignOut = viewModel::onSignOut,
        onMessageShown = viewModel::onMessageShown
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onThemeSelected: (ThemeMode) -> Unit,
    onNameSave: (String) -> Unit,
    onLibraryClick: () -> Unit,
    onSignOut: () -> Unit,
    onMessageShown: () -> Unit
) {
    var showNameDialog by rememberSaveable { mutableStateOf(false) }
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
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.headlineMedium) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.ScreenHorizontal, vertical = Spacing.Small),
            verticalArrangement = Arrangement.spacedBy(Spacing.Large)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
                Box(
                    modifier = Modifier.size(64.dp).background(colors.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials(uiState.name, uiState.email),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onPrimaryContainer
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = uiState.name ?: stringResource(R.string.profile_no_name),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(uiState.email, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                }
                IconButton(onClick = { showNameDialog = true }) {
                    Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.profile_edit_name))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(uiState.stats.done.toString(), stringResource(R.string.stat_done), Modifier.weight(1f))
                StatTile(uiState.stats.toDo.toString(), stringResource(R.string.stat_to_do), Modifier.weight(1f))
                StatTile(
                    uiState.stats.overdue.toString(),
                    stringResource(R.string.stat_overdue),
                    Modifier.weight(1f),
                    valueColor = if (uiState.stats.overdue > 0) colors.error else colors.onSurface
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                SectionLabel(stringResource(R.string.section_appearance))
                val modes = listOf(
                    ThemeMode.SYSTEM to R.string.theme_system,
                    ThemeMode.LIGHT to R.string.theme_light,
                    ThemeMode.DARK to R.string.theme_dark
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { index, (mode, labelRes) ->
                        SegmentedButton(
                            selected = uiState.themeMode == mode,
                            onClick = { onThemeSelected(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size)
                        ) {
                            Text(stringResource(labelRes))
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
                SectionLabel(stringResource(R.string.section_library))
                AppCard(modifier = Modifier.clickable(onClick = onLibraryClick)) {
                    Row(
                        modifier = Modifier.padding(horizontal = Spacing.Medium, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(36.dp).background(colors.background, MaterialTheme.shapes.small),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.CloudDownload, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.library_title), style = MaterialTheme.typography.titleMedium)
                            Text(
                                stringResource(R.string.library_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = colors.outline)
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.Small))
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = colors.error)
                Text(
                    stringResource(R.string.auth_sign_out),
                    color = colors.error,
                    modifier = Modifier.padding(start = Spacing.Small)
                )
            }
        }
    }

    if (showNameDialog) {
        NameDialog(
            initialName = uiState.name.orEmpty(),
            onSave = {
                onNameSave(it)
                showNameDialog = false
            },
            onDismiss = { showNameDialog = false }
        )
    }
}

@Composable
private fun NameDialog(initialName: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_edit_name)) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.auth_name)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(name) }, enabled = name.isNotBlank()) { Text(stringResource(R.string.button_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.button_cancel)) }
        }
    )
}

private fun initials(name: String?, email: String): String {
    val source = name?.takeIf { it.isNotBlank() } ?: email
    return source.split(' ', '_', '.', '@')
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "?" }
}

@Preview(showBackground = true)
@Composable
fun ProfilePreview() {
    StudyFlowTheme {
        ProfileScreen(
            uiState = ProfileUiState(name = "Inara Assylzhanova", email = "student@kbtu.kz", stats = TaskStats(12, 5, 1, 2)),
            onThemeSelected = {}, onNameSave = {}, onLibraryClick = {}, onSignOut = {}, onMessageShown = {}
        )
    }
}
