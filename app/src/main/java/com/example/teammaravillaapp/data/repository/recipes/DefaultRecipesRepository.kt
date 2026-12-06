package com.example.teammaravillaapp.data.repository.recipes

import com.example.teammaravillaapp.data.local.repository.recipes.RoomRecipesRepository
import com.example.teammaravillaapp.data.remote.datasource.recipes.RemoteRecipesDataSource
import com.example.teammaravillaapp.data.repository.products.ProductRepository
import com.example.teammaravillaapp.di.ApplicationScope
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class DefaultRecipesRepository @Inject constructor(private val remote: RemoteRecipesDataSource,
    private val local: RoomRecipesRepository, private val products: ProductRepository,
    @param:ApplicationScope private val scope: CoroutineScope) : RecipesRepository {
    private val mutex = Mutex()
    private var lastRefresh = 0L
    override val recipes = local.observeAll().onStart { scope.launch { refresh() } }
    override fun observeRecipe(id: Int) = local.observeById(id).onStart { scope.launch { refresh(id) } }
    override fun observeIngredientLines(recipeId: Int) = local.observeIngredientLines(recipeId)
    override suspend fun getRecipe(id: Int) = local.getById(id)
    override suspend fun seedIfEmpty() { local.seedIfEmpty(); refresh() }
    private suspend fun refresh(id: Int? = null) {
        try {
            mutex.withLock {
                if (id == null && System.currentTimeMillis() - lastRefresh < 30_000) return
                val dtos = if (id == null) remote.fetchAll() else listOf(remote.fetchById(id))
                var ids = products.getLocalProducts().map { it.id }.toSet()
                if (dtos.any { recipe -> recipe.productIds.any { it !in ids } }) {
                    products.refreshProducts().getOrThrow()
                    ids = products.getLocalProducts().map { it.id }.toSet()
                }
                require(dtos.all { recipe -> recipe.productIds.all { it in ids } })
                local.saveRemote(dtos)
                if (id == null) lastRefresh = System.currentTimeMillis()
            }
        } catch (e: CancellationException) { throw e } catch (_: Exception) {
        }
    }
}
