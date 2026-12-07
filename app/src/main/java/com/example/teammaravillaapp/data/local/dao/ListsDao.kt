package com.example.teammaravillaapp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.teammaravillaapp.data.local.entity.ListEntity
import com.example.teammaravillaapp.data.local.entity.ListItemEntity
import com.example.teammaravillaapp.data.local.entity.ListWithItemsRoom
import kotlinx.coroutines.flow.Flow

/** Las consultas de listas y elementos se limitan a la cuenta activa. */
@Dao
interface ListsDao {

    /** La transacción mantiene consistente la relación entre lista y elementos. */
    @Transaction
    @Query("""SELECT * FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1) ORDER BY createdAt DESC""")
    fun observeAll(): Flow<List<ListWithItemsRoom>>

    @Transaction
    @Query("""SELECT * FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1) AND id = :id LIMIT 1""")
    suspend fun getById(id: String): ListWithItemsRoom?

    @Query("""SELECT COUNT(*) FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)
""")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(list: ListEntity)

    @Query("""DELETE FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)
""")
    suspend fun clear()

    @Query("""DELETE FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1) AND id = :id""")
    suspend fun deleteById(id: String)

    /** Elimina los elementos y la lista en una única transacción. */
    @Transaction
    suspend fun deleteListCascade(id: String) {
        deleteItemsForList(id)
        deleteById(id)
    }

    @Query("""SELECT * FROM list_items WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId ORDER BY position ASC""")
    fun observeItems(listId: String): Flow<List<ListItemEntity>>

    @Query("""SELECT * FROM list_items WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId ORDER BY position ASC""")
    suspend fun getItems(listId: String): List<ListItemEntity>

    @Query("""SELECT * FROM list_items WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId AND productId = :productId LIMIT 1""")
    suspend fun getItem(listId: String, productId: String): ListItemEntity?

    @Query("""SELECT position FROM list_items WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId AND productId = :productId""")
    suspend fun getItemPosition(listId: String, productId: String): Int?

    @Query("""DELETE FROM list_items WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId AND productId = :productId""")
    suspend fun deleteItem(listId: String, productId: String)

    /** Cierra el hueco dejado por un elemento eliminado. */
    @Query("""
        UPDATE list_items
        SET position = position - 1
        WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId AND position > :fromPosition
    """)
    suspend fun shiftPositionsAfter(listId: String, fromPosition: Int)

    @Query("""DELETE FROM list_items WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId""")
    suspend fun deleteItemsForList(listId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<ListItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: ListItemEntity)

    /** El cambio de estado se realiza en SQL para evitar una lectura y escritura separadas. */
    @Query("""
        UPDATE list_items
        SET checked = CASE checked WHEN 1 THEN 0 ELSE 1 END
        WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId AND productId = :productId
    """)
    suspend fun toggleChecked(listId: String, productId: String)

    @Query("""
        UPDATE list_items
        SET quantity = :quantity
        WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId AND productId = :productId
    """)
    suspend fun setQuantity(listId: String, productId: String, quantity: Int)

    @Query("""
        UPDATE list_items
        SET checked = :checked
        WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId
    """)
    suspend fun setAllChecked(listId: String, checked: Boolean)

    @Query("""
        DELETE FROM list_items
        WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId AND checked = 1
    """)
    suspend fun deleteChecked(listId: String)

    @Query("""
        SELECT
            listId AS listId,
            COALESCE(SUM(CASE WHEN checked = 1 THEN 1 ELSE 0 END), 0) AS checkedCount,
            COUNT(*) AS totalCount
        FROM list_items WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1))
        GROUP BY listId
    """)
    fun observeProgress(): Flow<List<ListProgressRow>>

    @Transaction
    suspend fun replaceItemsPreserveMeta(
        listId: String,
        productIds: List<String>,
        baseTime: Long
    ) {
        val existing = getItems(listId).associateBy { it.productId }
        val distinct = productIds.distinct()
        val rebuilt = distinct.mapIndexed { index, pid ->
            val old = existing[pid]
            ListItemEntity(
                listId = listId,
                productId = pid,
                addedAt = old?.addedAt ?: (baseTime + index),
                position = index,
                checked = old?.checked ?: false,
                quantity = old?.quantity ?: 1
            )
        }
        deleteItemsForList(listId)
        if (rebuilt.isNotEmpty()) upsertItems(rebuilt)
    }

    @Query("""UPDATE list_items SET quantity = quantity + 1 WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId AND productId = :productId""")
    suspend fun incQuantity(listId: String, productId: String)

    @Query("""
        UPDATE list_items 
        SET quantity = CASE WHEN quantity > 1 THEN quantity - 1 ELSE 1 END
        WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)) AND listId = :listId AND productId = :productId
    """)
    suspend fun decQuantityMin1(listId: String, productId: String)

    @Transaction
    @Query("""SELECT * FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1) ORDER BY createdAt DESC""")
    suspend fun getAllSnapshot(): List<ListWithItemsRoom>

    @Query("""DELETE FROM list_items WHERE listId IN (SELECT id FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1))
""")
    suspend fun clearItems()

    @Query("""DELETE FROM user_lists WHERE ownerId = (SELECT userId FROM active_account WHERE id = 1)
""")
    suspend fun clearLists()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLists(lists: List<ListEntity>)

    @Transaction
    suspend fun replaceAllFromRemote(
        lists: List<ListEntity>,
        items: List<ListItemEntity>
    ) {
        clearItems()
        clearLists()
        if (lists.isNotEmpty()) upsertLists(lists)
        if (items.isNotEmpty()) upsertItems(items)
    }
}

/** Resultado de la consulta de progreso; no es una tabla independiente. */
data class ListProgressRow(
    val listId: String,
    val checkedCount: Int,
    val totalCount: Int
)