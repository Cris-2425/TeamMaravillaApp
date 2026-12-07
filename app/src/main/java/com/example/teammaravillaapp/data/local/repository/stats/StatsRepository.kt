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

@Singleton
class StatsRepository @Inject constructor(
    private val db: AppDatabase
) {
    private val dao get() = db.statsDao()

    fun observeStats() = db.invalidationTracker.createFlow(
        "user_lists", "list_items", "products", "recipes", "favorite_recipes", "active_account"
    ).map { loadStats() }.distinctUntilChanged().flowOn(Dispatchers.IO)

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