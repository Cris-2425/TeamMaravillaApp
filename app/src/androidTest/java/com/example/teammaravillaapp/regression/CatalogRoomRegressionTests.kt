package com.example.teammaravillaapp.regression

import com.example.teammaravillaapp.data.local.repository.products.RoomProductRepository
import com.example.teammaravillaapp.data.remote.datasource.products.RemoteProductDataSource
import com.example.teammaravillaapp.data.repository.products.DefaultProductRepository
import com.example.teammaravillaapp.model.Product
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class CatalogRoomRegressionTests {
    @Test fun failedRefreshKeepsRoomAndSuccessPreservesStableIdAndDrawable() = runBlocking {
        RegressionFixture().use { f ->
            val local = RoomProductRepository(f.db.productDao())
            local.saveProducts(listOf(Product("stable-id","Original",imageRes=123)))
            var offline = true
            val remote = object : RemoteProductDataSource {
                override suspend fun fetchAll(): List<Product> {
                    if (offline) throw IOException("offline")
                    return listOf(Product("stable-id","Renamed",imageUrl=null))
                }
            }
            val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
            try {
                val repo = DefaultProductRepository(remote,local,scope)
                assertTrue(repo.refreshProducts().isFailure)
                assertEquals("Original",local.getProducts().single().name)
                offline = false
                assertTrue(repo.refreshProducts().isSuccess)
                val stored = local.getProducts().single()
                assertEquals("stable-id",stored.id)
                assertEquals("Renamed",stored.name)
                assertEquals(123,stored.imageRes)
            } finally { scope.cancel() }
        }
    }
}
