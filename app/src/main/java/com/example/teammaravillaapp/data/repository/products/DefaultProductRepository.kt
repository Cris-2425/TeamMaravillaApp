package com.example.teammaravillaapp.data.repository.products

import com.example.teammaravillaapp.data.local.repository.products.RoomProductRepository
import com.example.teammaravillaapp.data.remote.datasource.products.RemoteProductDataSource
import com.example.teammaravillaapp.data.seed.ProductData
import com.example.teammaravillaapp.di.ApplicationScope
import com.example.teammaravillaapp.model.Product
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** El catálogo se lee desde Room; el repositorio actualiza los datos desde la API. */
@Singleton
class DefaultProductRepository @Inject constructor(
    private val remote: RemoteProductDataSource,
    private val local: RoomProductRepository,
    @param:ApplicationScope private val appScope: CoroutineScope
) : ProductRepository {

    /** Impide refrescos remotos simultáneos. */
    private val refreshMutex = Mutex()

    @Volatile
    private var lastRefreshMs: Long = 0L

    /** Limita las peticiones automáticas cuando se inician varios observadores. */
    private val refreshMinIntervalMs: Long = 30_000L

    override fun observeProducts(): Flow<List<Product>> =
        local.observeProducts()
            .onStart {
                appScope.launch { refreshIfStale() }
            }

    override suspend fun getLocalProducts(): List<Product> =
        local.getProducts()

    override suspend fun refreshProducts(): Result<Unit> =
        runCatching { refreshMutex.withLock { forceRefresh() } }.onFailure { if (it is CancellationException) throw it }

    /** Actualiza solo Room. */
    override suspend fun upsert(product: Product) {
        local.upsert(product)
        lastRefreshMs = System.currentTimeMillis()
    }

    override suspend fun deleteById(id: String) {
        local.delete(id)
        lastRefreshMs = System.currentTimeMillis()
    }

    override suspend fun saveProducts(products: List<Product>) {
        local.saveProducts(products)
        lastRefreshMs = System.currentTimeMillis()
    }

    override suspend fun seedIfEmpty() {
        local.seedIfEmpty()
        runCatching { refreshIfStale() }.onFailure { if (it is CancellationException) throw it }
    }

    /** Comprueba la caducidad antes y después de adquirir el mutex. */
    private suspend fun refreshIfStale() {
        val now = System.currentTimeMillis()
        if (now - lastRefreshMs < refreshMinIntervalMs) return

        refreshMutex.withLock {
            val nowLocked = System.currentTimeMillis()
            if (nowLocked - lastRefreshMs < refreshMinIntervalMs) return
            runCatching { forceRefresh() }.onFailure { if (it is CancellationException) throw it }
        }
    }

    /** Combina el catálogo remoto con los recursos gráficos locales. */
    private suspend fun forceRefresh() {
        val remoteList = remote.fetchAll()

        local.saveProducts(remoteList)
        lastRefreshMs = System.currentTimeMillis()
    }

    override suspend fun forceSeed(): Result<Unit> = runCatching {
        val seed = ProductData.allProducts
        local.saveProducts(seed)
        lastRefreshMs = System.currentTimeMillis()
    }
}