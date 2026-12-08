package com.example.studyflow.presentation.auth

import com.example.studyflow.ui.theme.GradientTopAppBar
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studyflow.R
import com.example.studyflow.Spacing
import com.example.studyflow.ui.theme.StudyFlowTheme

@Composable
fun LoginRoute(
    viewModel: LoginViewModel,
    onSignedIn: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onSignedIn() }

    LaunchedEffect(uiState.isSignedIn) {
        if (!uiState.isSignedIn) return@LaunchedEffect
        val needsPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needsPermission) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onSignedIn()
        }
    }

    LoginScreen(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSignInClick = viewModel::onSignIn,
        onCreateAccountClick = viewModel::onCreateAccount
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSignInClick: () -> Unit,
    onCreateAccountClick: () -> Unit
) {
    Scaffold(
        topBar = {
            GradientTopAppBar(title = { Text(stringResource(R.string.login_title)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Spacing.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium)
        ) {
            Image(
                painter = painterResource(R.drawable.study_flow_icon),
                contentDescription = stringResource(R.string.logo_description),
                modifier = Modifier
                    .padding(vertical = Spacing.Large)
                    .size(112.dp)
            )
            OutlinedTextField(
                value = uiState.email,
                onValueChange = onEmailChange,
                label = { Text(stringResource(R.string.auth_email)) },
                singleLine = true,
                enabled = !uiState.isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = { Text(stringResource(R.string.auth_password)) },
                singleLine = true,
                enabled = !uiState.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onSignInClick,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.auth_sign_in))
            }
            OutlinedButton(
                onClick = onCreateAccountClick,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.auth_create_account))
            }

            if (uiState.isLoading) {
                CircularProgressIndicator()
            }

            if (uiState.errorRes != null) {
                Text(
                    text = stringResource(uiState.errorRes),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {
    StudyFlowTheme {
        LoginScreen(
            uiState = LoginUiState(),
            onEmailChange = {}, onPasswordChange = {},
            onSignInClick = {}, onCreateAccountClick = {}
        )
    }
}

@Preview(name = "Loading", showBackground = true)
@Composable
fun LoginLoadingPreview() {
    StudyFlowTheme {
        LoginScreen(
            uiState = LoginUiState(email = "student@kbtu.kz", isLoading = true),
            onEmailChange = {}, onPasswordChange = {},
            onSignInClick = {}, onCreateAccountClick = {}
        )
    }
}

@Preview(name = "Error", showBackground = true)
@Composable
fun LoginErrorPreview() {
    StudyFlowTheme {
        LoginScreen(
            uiState = LoginUiState(errorRes = R.string.auth_error_wrong_credentials),
            onEmailChange = {}, onPasswordChange = {},
            onSignInClick = {}, onCreateAccountClick = {}
        )
    }
}
