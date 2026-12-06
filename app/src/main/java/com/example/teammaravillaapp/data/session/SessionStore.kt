package com.example.teammaravillaapp.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.teammaravillaapp.di.ApplicationScope
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private val Context.backendSession by preferencesDataStore(name = "backend_session")
private val Context.legacySession by preferencesDataStore(name = "session_prefs")

@Singleton
class SessionStore @Inject constructor(@param:ApplicationContext private val context: Context,
    private val cipher: SessionCipher, private val accounts: AccountStore,
    @param:ApplicationScope private val scope: CoroutineScope) : BoundBearerSession {
    private val epoch = java.util.concurrent.atomic.AtomicLong()
    override suspend fun awaitSession() = awaitReady()

    override fun capture(owner: String): SessionLease? {
        val version = epoch.get()
        val value = session.value ?: return null
        if (!ready.value || value.userId != owner) return null
        val token = value.usableToken() ?: return null
        return SessionLease(owner, token, version).takeIf { accepts(it) }
    }
    override fun accepts(lease: SessionLease): Boolean = ready.value && epoch.get() == lease.epoch &&
        session.value?.let { it.userId == lease.ownerId && it.usableToken() == lease.token } == true
    override suspend fun reject(lease: SessionLease) {
        invalidateIfCurrent(lease.token, lease.epoch)
    }
    private val mutex = Mutex()
    private val savedKey = stringPreferencesKey("encrypted_session")
    private val _session = MutableStateFlow<SessionSnapshot?>(null)
    val session = _session.asStateFlow()
    private val _ready = MutableStateFlow(false)
    val ready = _ready.asStateFlow()
    private val _notice = MutableStateFlow<String?>(null)
    val notice = _notice.asStateFlow()
    private var expiryJob: Job? = null

    init {
        scope.launch {
            mutex.withLock {
                try {
                    accounts.activate(null)
                    // Solo sesión antigua: no borra listas, favoritos ni preferencias personales.
                    context.legacySession.edit { it.clear() }
                    val encrypted = context.backendSession.data.first()[savedKey]
                    if (encrypted != null) {
                        val restored = Gson().fromJson(cipher.decrypt(encrypted), SessionSnapshot::class.java)
                        require(restored.rememberMe && UUID.fromString(restored.userId).toString() == restored.userId)
                        val safe = if (restored.usableToken() == null) restored.copy(accessToken = null) else restored
                        accounts.activate(safe.userId)
                        _session.value = safe
                        scheduleExpiry(safe)
                    }
                    if (accounts.hasLegacyData()) _notice.value = "Los datos antiguos sin propietario se conservan apartados; no se han asignado a esta cuenta."
                } catch (e: CancellationException) { throw e
                } catch (_: Exception) {
                    _notice.value = "No se pudo recuperar la sesión. Inicia sesión de nuevo; los datos locales se conservan."
                    _session.value = null
                } finally { _ready.value = true }
            }
        }
    }
    override suspend fun accessToken(): String? {
        awaitReady()
        val value = session.value ?: return null
        val token = value.usableToken()
        if (token == null) value.accessToken?.let { invalidateIfCurrent(it) }
        return token
    }
    override suspend fun rejected(token: String) = invalidateIfCurrent(token)
    suspend fun awaitReady() { ready.first { it } }
    suspend fun save(value: SessionSnapshot) {
        awaitReady()
        mutex.withLock {
            epoch.incrementAndGet()
            persist(value)
            accounts.activate(value.userId)
            _session.value = value
            scheduleExpiry(value)
        }
    }
    suspend fun clearSession() {
        awaitReady()
        mutex.withLock {
            epoch.incrementAndGet()
            expiryJob?.cancel()
            // Ocultar UI antes de cambiar el propietario; si falla IO no restaurar acceso en memoria.
            _session.value = null
            accounts.activate(null)
            context.backendSession.edit { it.clear() }
        }
    }
    suspend fun invalidateIfCurrent(token: String, expectedEpoch: Long? = null) {
        mutex.withLock {
            if (expectedEpoch != null && expectedEpoch != epoch.get()) return
            val current = _session.value ?: return
            if (current.accessToken != token) return
            epoch.incrementAndGet()
            val offline = current.copy(accessToken = null)
            _session.value = offline
            try { persist(offline) } catch (e: CancellationException) { throw e } catch (_: Exception) { }
        }
    }
    fun connectionFailed() { _notice.value = "Sin conexión con el servidor. Puedes seguir consultando tus datos locales." }
    private suspend fun persist(value: SessionSnapshot) {
        val encrypted = if (value.rememberMe) cipher.encrypt(Gson().toJson(value)) else null
        context.backendSession.edit { prefs ->
            prefs.clear()
            if (encrypted != null) prefs[savedKey] = encrypted
        }
    }
    private fun scheduleExpiry(value: SessionSnapshot) {
        expiryJob?.cancel()
        val token = value.accessToken ?: return
        expiryJob = scope.launch {
            delay((value.expiresAtMillis - System.currentTimeMillis()).coerceAtLeast(0))
            invalidateIfCurrent(token)
        }
    }
}
