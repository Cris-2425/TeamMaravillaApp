package com.example.teammaravillaapp.sync

import com.example.teammaravillaapp.BuildConfig
import com.example.teammaravillaapp.data.remote.BearerInterceptor
import com.example.teammaravillaapp.data.session.*
import com.example.teammaravillaapp.data.sync.*
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

class SyncHttpTests {
    private val lease = SessionLease("A", "synthetic-A", 1)
    private class Session(var active: SessionLease?) : BoundBearerSession {
        override suspend fun accessToken() = active?.token
        override suspend fun rejected(token: String) { if (active?.token == token) active=null }
        override fun capture(owner: String) = active?.takeIf { it.ownerId == owner }
        override fun accepts(lease: SessionLease) = active == lease
        override suspend fun reject(lease: SessionLease) { if (accepts(lease)) active=null }
    }
    private val session = Session(lease)
    private var seen: Request? = null
    private val json = """{"id":"list","name":"Compra","background":"FONDO1","items":[],"createdAt":"2026-01-01T00:00:00Z","updatedAt":"2026-01-01T00:00:00Z"}"""
    private fun retrofit(body: String = json, code: Int = 200): Retrofit {
        val client = OkHttpClient.Builder().addInterceptor(BearerInterceptor(session)).addInterceptor { chain ->
            seen=chain.request()
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("test")
                .body(body.toResponseBody()).build()
        }.build()
        return Retrofit.Builder().baseUrl(BuildConfig.BASE_URL).client(client).addConverterFactory(GsonConverterFactory.create()).build()
    }
    private fun body(): Map<*, *> = Gson().fromJson(Buffer().also { seen!!.body!!.writeTo(it) }.readUtf8(), Map::class.java)
    @Test fun createSendsUuidButNeverOwnerOrTokenInBody() = runBlocking {
        retrofit().create(ShoppingSyncApi::class.java).create(lease,CreateListBody("stable-uuid","Compra","FONDO1"))
        assertEquals("POST",seen!!.method); assertEquals("/api/lists",seen!!.url.encodedPath)
        assertEquals(setOf("id","name","background"),body().keys)
        assertEquals("stable-uuid",body()["id"])
        assertEquals("Bearer synthetic-A",seen!!.header("Authorization"))
    }
    @Test fun itemUsesAbsoluteQuantityAndCheckedOnly() = runBlocking {
        retrofit("""{"productId":"leche","quantity":4,"checked":true,"position":2,"addedAt":"2026-01-01T00:00:00Z"}""")
            .create(ShoppingSyncApi::class.java).putItem(lease,"list","leche",PutItemBody(4,true))
        assertEquals("PUT",seen!!.method); assertEquals("/api/lists/list/items/leche",seen!!.url.encodedPath)
        assertEquals(setOf("quantity","checked"),body().keys); assertEquals(4.0,body()["quantity"])
    }
    @Test fun listReadsAndUpdateUseRealRoutes() = runBlocking {
        val api=retrofit().create(ShoppingSyncApi::class.java)
        api.get(lease,"list"); assertEquals("GET",seen!!.method)
        api.update(lease,"list",UpdateListBody("Otra","FONDO2"))
        assertEquals("PUT",seen!!.method); assertEquals(setOf("name","background"),body().keys)
    }
    @Test fun deletionsUseDeleteWithoutBody() = runBlocking {
        val api=retrofit("",204).create(ShoppingSyncApi::class.java)
        api.deleteItem(lease,"list","leche"); assertEquals("/api/lists/list/items/leche",seen!!.url.encodedPath)
        api.delete(lease,"list"); assertEquals("DELETE",seen!!.method); assertNull(seen!!.body)
    }
    @Test fun favoritesUseRecipeIdsEnvelopeAndIdempotentVerbs() = runBlocking {
        assertEquals(listOf(1,4),retrofit("""{"recipeIds":[1,4]}""").create(FavoriteSyncApi::class.java).all(lease).recipeIds)
        val api=retrofit("",204).create(FavoriteSyncApi::class.java)
        api.put(lease,4); assertEquals("PUT",seen!!.method)
        api.delete(lease,4); assertEquals("DELETE",seen!!.method); assertEquals("/api/favorites/4",seen!!.url.encodedPath)
    }
    @Test fun switchedAccountCannotSendOldOperationWithNewToken() = runBlocking {
        val api=retrofit().create(ShoppingSyncApi::class.java)
        session.active=SessionLease("B","synthetic-B",2)
        try { api.get(lease,"list"); fail("Expected rejected lease") } catch (_: IOException) { }
        assertNull(seen)
    }
    @Test fun logoutAndSameAccountReauthenticationInvalidateOldLease() = runBlocking {
        val api=retrofit().create(ShoppingSyncApi::class.java)
        session.active=lease.copy(epoch=2)
        try { api.get(lease,"list"); fail("Expected rejected epoch") } catch (_: IOException) { }
        session.active=null
        try { api.get(lease,"list"); fail("Expected logout rejection") } catch (_: IOException) { }
        assertNull(seen)
    }
    @Test fun leaseNeverPrintsCredential() { assertFalse(lease.toString().contains(lease.token)) }
    @Test fun onlyTransientHttpErrorsAreRetriedAutomatically() {
        listOf(408,429,500,502,503,504).forEach { assertTrue(SyncEngine.temporary(it)) }
        listOf(400,401,403,404,409,422).forEach { assertFalse(SyncEngine.temporary(it)) }
    }
}
