package com.example.teammaravillaapp.regression

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.example.teammaravillaapp.data.local.repository.lists.RoomListsRepository
import com.example.teammaravillaapp.data.local.prefs.user.RecentListsPrefs
import com.example.teammaravillaapp.data.local.prefs.user.RecentListsPrefsStore
import com.example.teammaravillaapp.data.repository.lists.DefaultListsRepository
import com.example.teammaravillaapp.data.repository.products.ProductRepository
import com.example.teammaravillaapp.data.session.AccountStore
import com.example.teammaravillaapp.data.session.SessionLease
import com.example.teammaravillaapp.data.session.SyncSession
import com.example.teammaravillaapp.data.sync.SyncEngine
import com.example.teammaravillaapp.data.sync.ShoppingSyncApi
import com.example.teammaravillaapp.data.sync.FavoriteSyncApi
import com.example.teammaravillaapp.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import java.lang.reflect.Proxy
import java.util.UUID

internal class RegressionFixture : AutoCloseable {
    val context: Context = ApplicationProvider.getApplicationContext()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    val accounts = AccountStore(db)
    val owner = UUID.randomUUID().toString()
    val local = RoomListsRepository(db)
    private val session = object : SyncSession {
        override fun capture(owner: String): SessionLease? = null
        override fun accepts(lease: SessionLease) = false
        override suspend fun reject(lease: SessionLease) = Unit
    }
    private inline fun <reified T> unusedApi(): T = Proxy.newProxyInstance(
        T::class.java.classLoader, arrayOf(T::class.java)
    ) { _, _, _ -> error("This test must not make HTTP requests") } as T
    val lists = DefaultListsRepository(local, accounts,
        SyncEngine(db, unusedApi<ShoppingSyncApi>(), session, unusedApi<FavoriteSyncApi>()))
    val recent = RecentListsPrefs(RecentListsPrefsStore(context, accounts))
    override fun close() = db.close()
}

internal class TestProducts : ProductRepository {
    val rows = MutableStateFlow<List<Product>>(emptyList())
    var refresh: suspend () -> Result<Unit> = { Result.success(Unit) }
    override fun observeProducts() = rows
    override suspend fun getLocalProducts() = rows.value
    override suspend fun refreshProducts() = refresh()
    override suspend fun upsert(product: Product) { rows.value = rows.value.filter { it.id != product.id } + product }
    override suspend fun deleteById(id: String) { rows.value = rows.value.filter { it.id != id } }
    override suspend fun saveProducts(products: List<Product>) { rows.value = products }
    override suspend fun seedIfEmpty() = Unit
    override suspend fun forceSeed() = Result.success(Unit)
}
