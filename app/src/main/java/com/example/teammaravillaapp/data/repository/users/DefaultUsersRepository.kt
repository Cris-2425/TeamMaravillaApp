package com.example.teammaravillaapp.data.repository.users

import com.example.teammaravillaapp.data.remote.datasource.users.RemoteAuthDataSource
import com.example.teammaravillaapp.data.session.SessionStore
import com.example.teammaravillaapp.data.session.SessionSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.io.IOException
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultUsersRepository @Inject constructor(private val sessionStore: SessionStore,
    private val remoteAuth: RemoteAuthDataSource) : UsersRepository {
    private val mutex = Mutex()
    override suspend fun login(username: String, password: String, rememberMe: Boolean): Boolean = mutex.withLock {
        validate(username, password, false)
        val response = remote { remoteAuth.login(AuthValidation.username(username), password) }
        val snapshot = try { SessionSnapshot.from(response, rememberMe) } catch (_: Exception) { throw AuthFailure(AuthProblem.SERVER) }
        try { sessionStore.save(snapshot) } catch (e: CancellationException) { throw e } catch (_: Exception) { throw AuthFailure(AuthProblem.STORAGE) }
        true
    }
    override suspend fun register(username: String, email: String, password: String, rememberMe: Boolean): Boolean = mutex.withLock {
        validate(username, password, true)
        if (!AuthValidation.validEmail(email)) throw AuthFailure(AuthProblem.VALIDATION)
        remote { remoteAuth.register(AuthValidation.username(username), email.trim().lowercase(Locale.ROOT), password) }
        // Register devuelve usuario, NO token. Se pide login explícito tras crear la cuenta.
        true
    }
    override suspend fun logout() = mutex.withLock { sessionStore.clearSession() }
    override suspend fun validateSession() {
        sessionStore.awaitReady()
        val snapshot = sessionStore.session.value ?: return
        if (snapshot.usableToken() == null) return
        try {
            val user = remoteAuth.me()
            if (user.id != snapshot.userId) snapshot.accessToken?.let { sessionStore.invalidateIfCurrent(it) }
        } catch (e: CancellationException) { throw e
        } catch (e: HttpException) {
            if (e.code() == 401) snapshot.accessToken?.let { sessionStore.invalidateIfCurrent(it) }
            else sessionStore.connectionFailed()
        } catch (_: IOException) { sessionStore.connectionFailed()
        } catch (_: Exception) { sessionStore.connectionFailed() }
    }
    private fun validate(username: String, password: String, register: Boolean) {
        if (!AuthValidation.validUsername(username) || !AuthValidation.validPassword(password, register)) throw AuthFailure(AuthProblem.VALIDATION)
    }
    private suspend fun <T> remote(block: suspend () -> T): T = try { block() }
    catch (e: CancellationException) { throw e }
    catch (e: HttpException) { throw AuthFailure(when(e.code()) {
        400 -> AuthProblem.VALIDATION
        401 -> AuthProblem.CREDENTIALS
        409 -> AuthProblem.DUPLICATE
        else -> AuthProblem.SERVER
    }) }
    catch (_: IOException) { throw AuthFailure(AuthProblem.NETWORK) }
}
