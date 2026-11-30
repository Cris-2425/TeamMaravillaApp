package com.example.teammaravillaapp.page.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teammaravillaapp.data.session.SessionStore
import com.example.teammaravillaapp.data.repository.users.UsersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionViewModel @Inject constructor(store: SessionStore, users: UsersRepository) : ViewModel() {
    init { viewModelScope.launch { users.validateSession() } }
    val notice = store.notice
    val sessionState: StateFlow<SessionState> = combine(store.ready, store.session) { ready, session ->
        when {
            !ready -> SessionState.Loading
            session == null -> SessionState.LoggedOut
            else -> SessionState.LoggedIn(session.username, session.rememberMe, session.userId, session.usableToken() != null)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)
}
