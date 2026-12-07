package com.example.teammaravillaapp.page.register

import com.example.teammaravillaapp.data.repository.users.AuthValidation

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val rememberMe: Boolean = true,
    val isLoading: Boolean = false
) {
    val isRegisterEnabled: Boolean
        get() = username.isNotBlank() && email.isNotBlank() && AuthValidation.validPassword(password, true) && !isLoading
}
