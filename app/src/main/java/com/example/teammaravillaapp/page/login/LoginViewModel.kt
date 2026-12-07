package com.example.teammaravillaapp.page.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.data.repository.users.AuthFailure
import com.example.teammaravillaapp.data.repository.users.AuthProblem
import com.example.teammaravillaapp.data.repository.users.UsersRepository
import com.example.teammaravillaapp.ui.events.UiEvent
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val usersRepository: UsersRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    fun onEmailChange(v: String) = _uiState.update { it.copy(username = v) }

    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v) }

    fun onRememberMeChange(v: Boolean) = _uiState.update { it.copy(rememberMe = v) }

    fun onLoginClick(onLoggedIn: () -> Unit) {
        val st = _uiState.value
        if (st.isLoading) return
        if (st.username.isBlank() || st.password.isBlank()) {
            _events.tryEmit(UiEvent.ShowSnackbar(R.string.login_error_required_fields))
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = runCatching {
                usersRepository.login(st.username, st.password, st.rememberMe)
            }

            _uiState.update { it.copy(isLoading = false, password = "") }

            result.onSuccess { ok ->
                if (ok) onLoggedIn()
                else _events.tryEmit(UiEvent.ShowSnackbar(R.string.login_error_invalid_credentials))
            }.onFailure {
                if (it is CancellationException) throw it
                val message = when ((it as? AuthFailure)?.problem) {
                    AuthProblem.VALIDATION -> R.string.backend_auth_validation
                    AuthProblem.CREDENTIALS -> R.string.login_error_invalid_credentials
                    AuthProblem.DUPLICATE -> R.string.backend_auth_duplicate
                    AuthProblem.NETWORK -> R.string.login_error_network
                    AuthProblem.STORAGE -> R.string.backend_auth_storage
                    else -> R.string.backend_auth_server
                }
                _events.tryEmit(UiEvent.ShowSnackbar(message))
            }
        }
    }
}