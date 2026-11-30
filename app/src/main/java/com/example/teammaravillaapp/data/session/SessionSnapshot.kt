package com.example.teammaravillaapp.data.session

import com.example.teammaravillaapp.data.remote.dto.AuthResponseDto
import com.google.gson.JsonParser
import java.util.Base64
import java.util.UUID

// La lectura del payload solo planifica caducidad; la firma la valida Spring Boot.
data class SessionSnapshot(val userId: String, val username: String, val email: String,
    val accessToken: String?, val expiresAtMillis: Long, val rememberMe: Boolean) {
    fun usableToken(now: Long = System.currentTimeMillis()): String? = accessToken?.takeIf { now < expiresAtMillis }
    override fun toString() = "SessionSnapshot[REDACTED]"
    companion object {
        fun from(response: AuthResponseDto, remember: Boolean, now: Long = System.currentTimeMillis()): SessionSnapshot {
            require(response.tokenType.equals("Bearer", ignoreCase = true) && response.expiresIn > 0)
            val id = UUID.fromString(response.user.id).toString()
            require(id == response.user.id)
            val parts = response.accessToken.split('.')
            require(parts.size == 3 && parts.all { it.isNotBlank() })
            val payload = JsonParser.parseString(String(Base64.getUrlDecoder().decode(parts[1]), Charsets.UTF_8)).asJsonObject
            require(payload.get("sub").asString == id)
            val expiration = Math.multiplyExact(payload.get("exp").asLong, 1000L)
            val deadline = minOf(expiration, Math.addExact(now, Math.multiplyExact(response.expiresIn, 1000L)))
            require(deadline > now)
            return SessionSnapshot(id, response.user.username, response.user.email, response.accessToken, deadline, remember)
        }
    }
}
