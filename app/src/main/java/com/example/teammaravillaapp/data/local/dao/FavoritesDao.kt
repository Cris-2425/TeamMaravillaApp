package com.example.teammaravillaapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.teammaravillaapp.data.local.entity.FavoriteRecipeEntity
import kotlinx.coroutines.flow.Flow

/** Las consultas de favoritos se limitan a la cuenta activa. */
@Dao
interface FavoritesDao {

    @Query("""SELECT recipeId FROM favorite_recipes WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)
""")
    fun observeIds(): Flow<List<Int>>

    /** IGNORE permite repetir la inserción sin duplicar favoritos. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(entity: FavoriteRecipeEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addAll(items: List<FavoriteRecipeEntity>)

    @Query("""DELETE FROM favorite_recipes WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1) AND recipeId = :recipeId""")
    suspend fun remove(recipeId: Int)

    @Query("""SELECT EXISTS(SELECT 1 FROM favorite_recipes WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1) AND recipeId = :recipeId)""")
    suspend fun isFavorite(recipeId: Int): Boolean

    @Query("""DELETE FROM favorite_recipes WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)
""")
    suspend fun clearAll()

    @Query("""SELECT recipeId FROM favorite_recipes WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)
""")
    suspend fun getAllIdsOnce(): List<Int>

    /** Reemplazo atómico de los favoritos de la cuenta activa. */
    @Transaction
    suspend fun replaceAll(items: List<FavoriteRecipeEntity>) {
        clearAll()
        if (items.isNotEmpty()) addAll(items)
    }
}