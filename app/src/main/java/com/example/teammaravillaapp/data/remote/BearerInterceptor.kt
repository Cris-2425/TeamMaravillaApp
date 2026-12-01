package com.example.teammaravillaapp.data.remote

import com.example.teammaravillaapp.BuildConfig
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.io.IOException
import javax.inject.Inject

interface BearerSession {
    suspend fun accessToken(): String?
    suspend fun rejected(token: String)
}

class BearerInterceptor @Inject constructor(private val sessions: BearerSession) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val base = BuildConfig.BASE_URL.toHttpUrl()
        require(request.url.scheme == base.scheme && request.url.host == base.host && request.url.port == base.port) {
            "Destino HTTP no permitido"
        }
        val public = request.url.encodedPath in setOf("/api/auth/login", "/api/auth/register")
        val lease = request.tag(com.example.teammaravillaapp.data.session.SessionLease::class.java)
        if (lease != null && (sessions as? com.example.teammaravillaapp.data.session.SyncSession)?.accepts(lease) != true) {
            throw IOException("La sesión de esta operación ya no está activa")
        }
        // Nunca sustituir el token vinculado por el de una cuenta que acaba de entrar.
        val token = if (public) null else lease?.token ?: runBlocking { sessions.accessToken() }
        if (!public && token == null) throw IOException("Inicia sesión para actualizar los datos remotos")
        val builder = request.newBuilder().removeHeader("Authorization")
        if (token != null) builder.header("Authorization", "Bearer $token")
        val response = chain.proceed(builder.build())
        if (response.code == 401 && token != null) runBlocking {
            if (lease != null) (sessions as com.example.teammaravillaapp.data.session.SyncSession).reject(lease)
            else sessions.rejected(token)
        }
        return response
    }
}
