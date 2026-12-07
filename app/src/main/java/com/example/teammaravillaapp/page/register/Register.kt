package com.example.teammaravillaapp.page.register

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teammaravillaapp.ui.events.UiEvent
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun Register(
    onBackToLogin: () -> Unit,
    onRegistered: () -> Unit,
    onUiEvent: (UiEvent) -> Unit,
    vm: RegisterViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(vm) { vm.events.collect(onUiEvent) }

    RegisterContent(
        uiState = uiState,
        onUsernameChange = vm::onUsernameChange,
        onEmailChange = vm::onEmailChange,
        onPasswordChange = vm::onPasswordChange,
        onRememberMeChange = vm::onRememberMeChange,
        onRegister = { vm.onRegisterClick(onRegistered) },
        onBackToLogin = onBackToLogin
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewRegister_Empty() {
    TeamMaravillaAppTheme {
        RegisterContent(
            uiState = RegisterUiState(),
            onUsernameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onRegister = {},
            onBackToLogin = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewRegister_Loading() {
    TeamMaravillaAppTheme {
        RegisterContent(
            uiState = RegisterUiState(
                username = "cris",
                email = "cris@correo.com",
                password = "1234",
                isLoading = true
            ),
            onUsernameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onRegister = {},
            onBackToLogin = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewRegister_ReadyEnabled() {
    TeamMaravillaAppTheme {
        RegisterContent(
            uiState = RegisterUiState(
                username = "cris",
                email = "cris@correo.com",
                password = "1234",
                rememberMe = true,
                isLoading = false
            ),
            onUsernameChange = {},
            onEmailChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onRegister = {},
            onBackToLogin = {}
        )
    }
}