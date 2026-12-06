package com.example.teammaravillaapp.data.sync

import androidx.room.*
import com.example.teammaravillaapp.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SyncDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun enqueue(change: PendingChange): Long
    @Query("SELECT * FROM pending_changes WHERE ownerId=:owner ORDER BY sequence") suspend fun pending(owner: String): List<PendingChange>
    @Query("SELECT * FROM pending_changes WHERE ownerId=:owner ORDER BY sequence") fun observe(owner: String): Flow<List<PendingChange>>
    @Query("DELETE FROM pending_changes WHERE sequence=:sequence AND ownerId=:owner") suspend fun acknowledge(owner: String, sequence: Long)
    @Query("UPDATE pending_changes SET error=:error WHERE sequence=:sequence AND ownerId=:owner") suspend fun block(owner: String, sequence: Long, error: String)
    @Query("UPDATE pending_changes SET error=NULL WHERE ownerId=:owner") suspend fun retry(owner: String)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun clock(clock: SyncClock)
    @Query("UPDATE sync_clock SET revision=revision+1 WHERE ownerId=:owner") suspend fun tick(owner: String)
    @Query("SELECT revision FROM sync_clock WHERE ownerId=:owner") suspend fun revision(owner: String): Long?
    @Query("SELECT revision FROM sync_clock WHERE ownerId=:owner") fun observeRevision(owner: String): Flow<Long?>
    @Query("SELECT * FROM user_lists WHERE ownerId=:owner") suspend fun lists(owner: String): List<ListEntity>
    @Query("SELECT * FROM user_lists WHERE ownerId=:owner AND id=:id") suspend fun list(owner: String, id: String): ListEntity?
    @Query("SELECT * FROM list_items WHERE listId=:id AND listId IN (SELECT id FROM user_lists WHERE ownerId=:owner) ORDER BY position, productId") suspend fun items(owner: String, id: String): List<ListItemEntity>
    @Query("SELECT recipeId FROM favorite_recipes WHERE ownerId=:owner") suspend fun favorites(owner: String): List<Int>
    @Query("DELETE FROM list_items WHERE listId=:id AND listId IN (SELECT id FROM user_lists WHERE ownerId=:owner)") suspend fun clearItems(owner: String, id: String)
    @Query("DELETE FROM user_lists WHERE ownerId=:owner AND id=:id") suspend fun removeList(owner: String, id: String)
    @Query("DELETE FROM favorite_recipes WHERE ownerId=:owner") suspend fun clearFavorites(owner: String)
    @Upsert suspend fun saveList(list: ListEntity)
    @Upsert suspend fun saveItems(items: List<ListItemEntity>)
    @Upsert suspend fun saveFavorites(favorites: List<FavoriteRecipeEntity>)
    @Query("SELECT ownerId FROM user_lists WHERE id=:id") suspend fun ownerOf(id: String): String?
    @Query("SELECT COUNT(*) FROM user_lists WHERE id=:id") suspend fun exists(id: String): Int
}
