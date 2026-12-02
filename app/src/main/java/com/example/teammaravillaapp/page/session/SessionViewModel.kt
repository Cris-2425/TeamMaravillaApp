package com.example.teammaravillaapp.page.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.example.teammaravillaapp.data.repository.users.UsersRepository
import com.example.teammaravillaapp.data.session.SessionStore
import com.example.teammaravillaapp.data.sync.SyncEngine
import com.example.teammaravillaapp.data.sync.SyncResult
import com.example.teammaravillaapp.data.sync.SyncScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@HiltViewModel
class SessionViewModel @Inject constructor(store: SessionStore, users: UsersRepository,
    private val scheduler: SyncScheduler,
    db: AppDatabase,
    sync: SyncEngine) : ViewModel() {
    init { scheduler.start(); viewModelScope.launch { users.validateSession() } }
    @OptIn(ExperimentalCoroutinesApi::class)
    val syncMessage = store.session.flatMapLatest { session ->
        if (session == null) flowOf(null) else combine(db.syncDao().observe(session.userId), sync.status) { pending, status ->
            when {
                pending.any { it.error != null } -> {
                    val failed = pending.first { it.error != null }
                    val label = if (failed.kind == "LIST") db.syncDao().list(session.userId, failed.resourceId)?.name ?: "Lista eliminada"
                        else "Favorito ${failed.resourceId}"
                    "$label: no se pudo sincronizar (${failed.error}). Corrige los datos o reintenta."
                }
                session.usableToken() == null && pending.isNotEmpty() -> "Cambios guardados localmente. Vuelve a iniciar sesión para sincronizar."
                status == SyncResult.RETRY -> "Sin conexión con el servidor. Los cambios se conservan y se reintentarán."
                status == SyncResult.BLOCKED -> "No se pudo sincronizar. Revisa los datos y reintenta."
                pending.isNotEmpty() -> "Cambios guardados localmente: ${pending.size} pendientes de sincronizar."
                else -> null
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun retrySync() { viewModelScope.launch { scheduler.retry() } }
    val notice = combine(store.notice, sync.status) { message, status ->
        if (status == SyncResult.DONE && message?.startsWith("Sin conexión con el servidor.") == true) null else message
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val sessionState: StateFlow<SessionState> = combine(store.ready, store.session) { ready, session ->
        when {
            !ready -> SessionState.Loading
            session == null -> SessionState.LoggedOut
            else -> SessionState.LoggedIn(session.username, session.rememberMe, session.userId, session.usableToken() != null)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.Loading)
}
