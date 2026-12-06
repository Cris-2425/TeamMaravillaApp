package com.example.teammaravillaapp.data.repository.favorites

import com.example.teammaravillaapp.data.local.repository.favorites.RoomFavoritesRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultFavoritesRepository @Inject constructor(private val local: RoomFavoritesRepository) : FavoritesRepository {
    override val favoriteIds = local.observeIds()
    override suspend fun toggle(recipeId: Int) = local.toggle(recipeId)
}
