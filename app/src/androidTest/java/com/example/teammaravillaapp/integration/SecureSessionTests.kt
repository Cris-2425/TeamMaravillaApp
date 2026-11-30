package com.example.teammaravillaapp.integration

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.example.teammaravillaapp.data.session.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SecureSessionTests {
    // DataStore de pruebas separado: no cerrar ni sobrescribir la sesión de desarrollo.
    private val context: Context = object : android.content.ContextWrapper(ApplicationProvider.getApplicationContext<Context>()) {
        override fun getApplicationContext(): Context = this
        override fun getFilesDir() = java.io.File(super.getFilesDir(), "session-test-storage").apply { mkdirs() }
    }
    @Test fun rememberedSessionRestoresFromEncryptedStorage() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val firstScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val secondScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val first = SessionStore(context, SessionCipher(), AccountStore(db), firstScope)
            first.awaitReady(); first.clearSession()
            val expected = SessionSnapshot("11111111-1111-4111-8111-111111111111", "cris", "c@example.com", "persisted-synthetic-token", System.currentTimeMillis()+600000, true)
            first.save(expected)
            firstScope.coroutineContext[Job]!!.cancelAndJoin()
            val bytes = java.io.File(context.filesDir, "datastore/backend_session.preferences_pb").readBytes()
            assertFalse(String(bytes, Charsets.ISO_8859_1).contains("persisted-synthetic-token"))
            val restored = SessionStore(context, SessionCipher(), AccountStore(db), secondScope)
            restored.awaitReady()
            assertEquals(expected.userId, restored.session.value!!.userId)
            assertEquals(expected.accessToken, restored.accessToken())
            restored.clearSession()
        } finally { firstScope.cancel(); secondScope.cancel(); db.close() }
    }
    @Test fun keystoreEncryptsAndRejectsTampering() {
        val cipher = SessionCipher()
        val encrypted = cipher.encrypt("synthetic-token")
        assertFalse(encrypted.contains("synthetic-token"))
        assertEquals("synthetic-token", cipher.decrypt(encrypted))
        val bytes = java.util.Base64.getDecoder().decode(encrypted)
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte()
        assertThrows(Exception::class.java) { cipher.decrypt(java.util.Base64.getEncoder().encodeToString(bytes)) }
    }
    @Test fun repositoryRegistersWithoutSessionAndLogsInWithDistinctToken() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = SessionStore(context, SessionCipher(), AccountStore(db), scope)
            store.awaitReady(); store.clearSession()
            val id = "11111111-1111-4111-8111-111111111111"
            val user = com.example.teammaravillaapp.data.remote.dto.BackendUserDto(id, "cris", "c@example.com")
            fun encode(s: String) = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(s.toByteArray())
            val token = encode("{}") + "." + encode("{\"sub\":\"$id\",\"exp\":${System.currentTimeMillis()/1000+600}}") + ".synthetic"
            val remote = object : com.example.teammaravillaapp.data.remote.datasource.users.RemoteAuthDataSource {
                override suspend fun login(name: String, password: String): com.example.teammaravillaapp.data.remote.dto.AuthResponseDto {
                    assertEquals("cris", name); assertEquals(" Password_123 ", password)
                    return com.example.teammaravillaapp.data.remote.dto.AuthResponseDto(token, "Bearer", 600, user)
                }
                override suspend fun register(name: String, email: String, password: String): com.example.teammaravillaapp.data.remote.dto.BackendUserDto {
                    assertEquals("cris", name); assertEquals("c@example.com", email)
                    assertEquals(" Password_123 ", password)
                    return user
                }
                override suspend fun me() = user
            }
            val repo = com.example.teammaravillaapp.data.repository.users.DefaultUsersRepository(store, remote)
            assertTrue(repo.register(" CRIS ", " C@EXAMPLE.COM ", " Password_123 ", false))
            assertNull(store.session.value)
            assertTrue(repo.login(" CRIS ", " Password_123 ", false))
            assertEquals(id, store.session.value!!.userId)
            assertEquals(token, store.accessToken())
            repo.logout()
        } finally { scope.cancel(); db.close() }
    }
    @Test fun stale401DoesNotInvalidateNewLoginAndLogoutKeepsData() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val store = SessionStore(context, SessionCipher(), AccountStore(db), scope)
            store.awaitReady()
            val session = SessionSnapshot("11111111-1111-4111-8111-111111111111", "cris", "c@example.com", "new-synthetic-token", System.currentTimeMillis()+600000, false)
            store.save(session)
            store.invalidateIfCurrent("old-token")
            assertEquals("new-synthetic-token", store.accessToken())
            store.invalidateIfCurrent("new-synthetic-token")
            assertNull(store.accessToken())
            assertEquals(session.userId, AccountStore(db).current())
            assertNotNull(store.session.value) // modo local, no identidad de otra cuenta
            store.clearSession()
            assertNull(AccountStore(db).current())
            assertNull(store.session.value)
        } finally { scope.cancel(); db.close() }
    }
}
