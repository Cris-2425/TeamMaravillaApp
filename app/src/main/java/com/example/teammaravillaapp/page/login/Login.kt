package com.example.teammaravillaapp.page.login

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.teammaravillaapp.ui.events.UiEvent
import com.example.teammaravillaapp.ui.theme.TeamMaravillaAppTheme

@Composable
fun Login(
    onGoRegister: () -> Unit,
    onLoggedIn: () -> Unit,
    onUiEvent: (UiEvent) -> Unit,
    vm: LoginViewModel = hiltViewModel()
) {
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(vm) { vm.events.collect(onUiEvent) }

    LoginContent(
        uiState = uiState,
        onUsernameChange = vm::onEmailChange,
        onPasswordChange = vm::onPasswordChange,
        onRememberMeChange = vm::onRememberMeChange,
        onLogin = { vm.onLoginClick(onLoggedIn) },
        onGoRegister = onGoRegister
    )
}

@Preview(showBackground = true)
@Composable
private fun PreviewLogin_Empty() {
    TeamMaravillaAppTheme {
        LoginContent(
            uiState = LoginUiState(),
            onUsernameChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onLogin = {},
            onGoRegister = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewLogin_Loading() {
    TeamMaravillaAppTheme {
        LoginContent(
            uiState = LoginUiState(username = "cris", password = "1234", isLoading = true),
            onUsernameChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onLogin = {},
            onGoRegister = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewLogin_ReadyEnabled() {
    TeamMaravillaAppTheme {
        LoginContent(
            uiState = LoginUiState(username = "cris", password = "1234", rememberMe = true, isLoading = false),
            onUsernameChange = {},
            onPasswordChange = {},
            onRememberMeChange = {},
            onLogin = {},
            onGoRegister = {}
        )
    }
}