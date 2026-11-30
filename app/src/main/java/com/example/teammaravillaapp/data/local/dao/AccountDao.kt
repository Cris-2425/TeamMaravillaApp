package com.example.teammaravillaapp.data.local.dao

import androidx.room.*
import com.example.teammaravillaapp.data.local.entity.ActiveAccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT userId FROM active_account WHERE id = 1")
    suspend fun current(): String?
    @Query("SELECT userId FROM active_account WHERE id = 1")
    fun observe(): Flow<String?>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun set(account: ActiveAccountEntity)
    @Query("SELECT COUNT(*) FROM user_lists WHERE ownerId IS NULL")
    suspend fun legacyLists(): Int
    @Query("SELECT COUNT(*) FROM favorite_recipes WHERE ownerId = ''")
    suspend fun legacyFavorites(): Int
}
