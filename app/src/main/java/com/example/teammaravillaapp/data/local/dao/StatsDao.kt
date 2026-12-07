package com.example.teammaravillaapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query

@Dao
interface StatsDao {
    @Query("""SELECT COUNT(*) FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)
""")
    suspend fun countLists(): Int

    @Query("""SELECT COUNT(*) FROM products""")
    suspend fun countProducts(): Int

    @Query("""SELECT COUNT(*) FROM recipes""")
    suspend fun countRecipes(): Int

    @Query("""SELECT COUNT(*) FROM favorite_recipes WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)
""")
    suspend fun countFavorites(): Int

    @Query("""SELECT COUNT(*) FROM list_items WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1))
""")
    suspend fun countItems(): Int

    @Query("""SELECT COUNT(*) FROM list_items WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND checked = 1""")
    suspend fun countCheckedItems(): Int

    @Query("""
        SELECT COUNT(*) FROM user_lists
        WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1) AND createdAt >= :from
    """)
    suspend fun countListsSince(from: Long): Int

    @Query("""
        SELECT COUNT(*) FROM list_items
        WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND addedAt >= :from
    """)
    suspend fun countItemsSince(from: Long): Int

    @Query("""
        SELECT p.name AS name, COUNT(li.productId) AS times
        FROM list_items li
        JOIN products p ON p.id = li.productId WHERE li.listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1))
        GROUP BY li.productId
        ORDER BY times DESC, p.name ASC, li.productId ASC
        LIMIT 5
    """)
    suspend fun topProducts(): List<TopProductRow>
}

data class TopProductRow(
    val name: String,
    val times: Int
)