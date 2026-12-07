package com.example.teammaravillaapp.page.listdetail.usecase

import com.example.teammaravillaapp.R
import com.example.teammaravillaapp.data.repository.products.ProductRepository
import com.example.teammaravillaapp.di.IoDispatcher
import com.example.teammaravillaapp.ui.events.UiResult
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/** Refresco remoto con respaldo en Room; si no hay catálogo local, intenta cargar los datos iniciales. */
class RefreshCatalogUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    @param:IoDispatcher private val io: CoroutineDispatcher
) {

    suspend fun executeBestEffort(): UiResult<Unit> = withContext(io) {

        val refresh = productRepository.refreshProducts()

        if (refresh.isSuccess) {
            return@withContext UiResult.Success(Unit)
        }

        val cached = runCatching { productRepository.observeProducts().first() }
            .getOrDefault(emptyList())

        if (cached.isNotEmpty()) {
            return@withContext UiResult.Success(Unit)
        }

        val seeded = productRepository.forceSeed().isSuccess

        UiResult.Error(
            messageResId = if (seeded) R.string.snackbar_catalog_seeded
            else R.string.snackbar_catalog_failed,
            cause = refresh.exceptionOrNull()
        )
    }
}