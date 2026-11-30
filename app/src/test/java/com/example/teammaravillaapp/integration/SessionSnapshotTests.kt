package com.example.teammaravillaapp.integration

import com.example.teammaravillaapp.data.session.SessionSnapshot
import com.example.teammaravillaapp.data.remote.dto.*
import org.junit.Assert.*
import org.junit.Test
import java.util.Base64

class SessionSnapshotTests {
    private val id = "11111111-1111-4111-8111-111111111111"
    private fun response(subject: String = id, token: String? = null): AuthResponseDto {
        fun encode(s: String) = Base64.getUrlEncoder().withoutPadding().encodeToString(s.toByteArray())
        val jwt = token
            ?: (encode("{\"alg\":\"HS256\"}") + "." + encode("{\"sub\":\"$subject\",\"exp\":2000}") + ".synthetic-signature")
        return AuthResponseDto(jwt, "Bearer", 300, BackendUserDto(id, "cris", "c@example.com"))
    }
    @Test fun separatesUserIdFromTokenAndUsesEarlierDeadline() {
        val session = SessionSnapshot.from(response(), true, 1_000_000)
        assertEquals(id, session.userId)
        assertNotEquals(id, session.accessToken)
        assertEquals(1_300_000L, session.expiresAtMillis)
        assertFalse(session.toString().contains(session.accessToken!!))
    }
    @Test fun expiresAtBoundary() {
        val session = SessionSnapshot.from(response(), true, 1_000_000)
        assertNotNull(session.usableToken(1_299_999))
        assertNull(session.usableToken(1_300_000))
    }
    @Test fun legacyIdIsNotJwt() {
        assertThrows(IllegalArgumentException::class.java) { SessionSnapshot.from(response(token = id), true, 1_000_000) }
    }
    @Test fun tokenSubjectMustMatchResponseUser() {
        assertThrows(IllegalArgumentException::class.java) { SessionSnapshot.from(response(subject = "other"), true, 1_000_000) }
    }
}
