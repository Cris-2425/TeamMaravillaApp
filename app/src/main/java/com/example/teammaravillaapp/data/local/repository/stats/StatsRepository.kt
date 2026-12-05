package com.example.teammaravillaapp.data.local.repository.stats

import androidx.room.withTransaction
import com.example.teammaravillaapp.data.local.db.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import com.example.teammaravillaapp.page.stats.TopProductStat
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositorio encargado de recopilar estadísticas de la aplicación.
 *
 * Combina información de listas, productos, recetas y favoritos usando el DAO de estadísticas.
 * Devuelve un snapshot de estadísticas listo para presentar en UI.
 *
 * Ejemplo de uso:
 * ```
 * @Inject lateinit var statsRepository: StatsRepository
 *
 * val snapshot = statsRepository.loadStats()
 * ```
 */
@Singleton
class StatsRepository @Inject constructor(
    private val db: AppDatabase
) {
    private val dao get() = db.statsDao()

    fun observeStats() = db.invalidationTracker.createFlow(
        "user_lists", "list_items", "products", "recipes", "favorite_recipes", "active_account"
    ).map { loadStats() }.distinctUntilChanged().flowOn(Dispatchers.IO)

    /**
     * Carga un snapshot completo de estadísticas.
     *
     * Calcula métricas generales, métricas de los últimos 7 días y top productos.
     *
     * @return [StatsSnapshot] con todos los datos agregados.
     */
    suspend fun loadStats(): StatsSnapshot = db.withTransaction {
        val now = System.currentTimeMillis()
        val weekAgo = now - 7L * 24 * 60 * 60 * 1000

        StatsSnapshot(
            lists = dao.countLists(),
            products = dao.countProducts(),
            recipes = dao.countRecipes(),
            favorites = dao.countFavorites(),
            totalItems = dao.countItems(),
            checkedItems = dao.countCheckedItems(),
            listsLast7Days = dao.countListsSince(weekAgo),
            itemsLast7Days = dao.countItemsSince(weekAgo),
            topProducts = dao.topProducts().map {
                TopProductStat(it.name, it.times)
            }
        )
    }
}