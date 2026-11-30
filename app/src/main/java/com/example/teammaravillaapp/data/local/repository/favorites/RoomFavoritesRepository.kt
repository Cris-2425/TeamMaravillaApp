package com.example.teammaravillaapp.data.local.repository.favorites

import androidx.room.withTransaction
import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.example.teammaravillaapp.data.local.entity.FavoriteRecipeEntity
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomFavoritesRepository @Inject constructor(private val db: AppDatabase) {
    fun observeIds() = db.favoritesDao().observeIds().map { it.toSet() }
    suspend fun toggle(recipeId: Int) = db.withTransaction {
        val owner = requireNotNull(db.accountDao().current())
        val dao = db.favoritesDao()
        if (dao.isFavorite(recipeId)) dao.remove(recipeId) else dao.add(FavoriteRecipeEntity(recipeId, owner))
    }
}
