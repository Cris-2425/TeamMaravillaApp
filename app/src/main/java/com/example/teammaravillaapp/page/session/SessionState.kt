package com.example.teammaravillaapp.page.session


sealed interface SessionState {

    data object Loading : SessionState

    data object LoggedOut : SessionState

    data class LoggedIn(
        val username: String?,
        val canAutoLogin: Boolean,
        val userId: String,
        val networkAuthenticated: Boolean
    ) : SessionState
}