package com.example.teammaravillaapp.page.login

import com.example.teammaravillaapp.data.repository.users.AuthValidation

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val rememberMe: Boolean = true,
    val isLoading: Boolean = false
) {
    val isLoginButtonEnabled: Boolean
        get() = username.isNotBlank() && AuthValidation.validPassword(password, false) && !isLoading
}
