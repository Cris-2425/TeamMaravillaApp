package com.example.teammaravillaapp.integration

import com.example.teammaravillaapp.data.remote.api.AuthApi
import com.example.teammaravillaapp.data.remote.dto.*
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.HttpException
import retrofit2.converter.gson.GsonConverterFactory

class BackendContractTests {
    private var seen: Request? = null
    private fun api(json: String, code: Int = 200): AuthApi {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            seen = chain.request()
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("test")
                .body(json.toResponseBody()).build()
        }.build()
        return Retrofit.Builder().baseUrl("https://backend.invalid/").client(client)
            .addConverterFactory(GsonConverterFactory.create()).build().create(AuthApi::class.java)
    }
    @Test fun loginUsesRealContractAndPreservesPassword() = runBlocking {
        val response = api("""{"accessToken":"jwt","tokenType":"Bearer","expiresIn":900,"user":{"id":"uuid","username":"cris","email":"c@example.com"}}""")
            .login(LoginRequestDto("cris", " Password_12 "))
        assertEquals("/api/auth/login", seen!!.url.encodedPath)
        val body = Buffer().also { seen!!.body!!.writeTo(it) }.readUtf8()
        val fields = Gson().fromJson(body, Map::class.java)
        assertEquals(setOf("username", "password"), fields.keys)
        assertEquals(" Password_12 ", fields["password"])
        assertEquals("uuid", response.user.id)
        assertEquals("jwt", response.accessToken)
    }
    @Test fun registrationReturnsUserWithoutInventedToken() = runBlocking {
        val user = api("""{"id":"uuid","username":"cris","email":"c@example.com"}""", 201)
            .register(RegisterRequestDto("cris", "c@example.com", "Password_123"))
        assertEquals("/api/auth/register", seen!!.url.encodedPath)
        assertEquals("uuid", user.id)
        assertFalse(RegisterRequestDto("cris", "c@example.com", "secret").toString().contains("secret"))
    }
    @Test fun meUsesGetAndHttpErrorsRemainErrors() = runBlocking {
        api("""{"id":"uuid","username":"cris","email":"c@example.com"}""").me()
        assertEquals("GET", seen!!.method)
        assertEquals("/api/auth/me", seen!!.url.encodedPath)
        try { api("{}", 401).me(); fail("Expected 401") } catch (e: HttpException) { assertEquals(401, e.code()) }
    }
}
