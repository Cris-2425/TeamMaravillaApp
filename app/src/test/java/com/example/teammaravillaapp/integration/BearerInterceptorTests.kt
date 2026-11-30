package com.example.teammaravillaapp.integration

import com.example.teammaravillaapp.BuildConfig
import com.example.teammaravillaapp.data.remote.*
import okhttp3.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class BearerInterceptorTests {
    private class Session(var value: String? = "synthetic-test-token") : BearerSession {
        var rejected: String? = null
        override suspend fun accessToken() = value
        override suspend fun rejected(token: String) { rejected = token }
    }
    private val session = Session()
    private var seen: Request? = null
    private fun client(code: Int = 200, failure: Boolean = false) = OkHttpClient.Builder()
        .addInterceptor(BearerInterceptor(session)).addInterceptor { chain ->
            seen = chain.request()
            if (failure) throw IOException("offline")
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("test")
                .body("{}".toResponseBody()).build()
        }.build()
    private fun request(path: String) = Request.Builder().url(BuildConfig.BASE_URL + path).build()
    @Test fun sendsBearerOnlyToProtectedBackendPath() {
        client().newCall(request("api/products")).execute().close()
        assertEquals("Bearer synthetic-test-token", seen?.header("Authorization"))
    }
    @Test fun loginAndRegisterNeverReceiveBearer() {
        for (path in listOf("api/auth/login", "api/auth/register")) {
            client().newCall(request(path).newBuilder().header("Authorization", "must-be-removed").build()).execute().close()
            assertNull(seen?.header("Authorization"))
        }
    }
    @Test fun missingTokenDoesNotMakeProtectedRequest() {
        session.value = null
        assertThrows(IOException::class.java) { client().newCall(request("api/auth/me")).execute() }
        assertNull(seen)
    }
    @Test fun unauthorizedRejectsExactlyTheTokenUsed() {
        client(401).newCall(request("api/auth/me")).execute().close()
        assertEquals("synthetic-test-token", session.rejected)
    }
    @Test fun networkFailureDoesNotRejectSession() {
        assertThrows(IOException::class.java) { client(failure = true).newCall(request("api/products")).execute() }
        assertNull(session.rejected)
    }
    @Test fun serverFailureDoesNotRejectSession() {
        client(500).newCall(request("api/products")).execute().close()
        assertNull(session.rejected)
    }
    @Test fun otherOriginNeverReceivesToken() {
        assertThrows(IllegalArgumentException::class.java) {
            client().newCall(Request.Builder().url("https://other.invalid/api/products").build()).execute()
        }
        assertNull(seen)
    }
}
