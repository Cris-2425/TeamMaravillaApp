package com.example.teammaravillaapp.data.repository.lists

import com.example.teammaravillaapp.data.local.entity.ListItemEntity
import com.example.teammaravillaapp.model.UserList
import kotlinx.coroutines.flow.Flow

interface ListsRepository {
    /** Une los productos en la transacción de la cuenta; devuelve false si la lista ya no existe. */
    suspend fun addProductIds(id: String, productIds: List<String>): Boolean

    fun observeLists(): Flow<List<UserList>>

    val lists: Flow<List<UserList>>
        get() = observeLists()

    suspend fun seedIfEmpty()

    suspend fun add(list: UserList): String

    suspend fun get(id: String): UserList?

    suspend fun updateProductIds(
        id: String,
        newProductIds: List<String>
    )

    fun observeItems(listId: String): Flow<List<ListItemEntity>>

    suspend fun getItem(
        listId: String,
        productId: String
    ): ListItemEntity?

    suspend fun addItem(
        listId: String,
        productId: String
    )

    suspend fun removeItem(
        listId: String,
        productId: String
    )

    suspend fun toggleChecked(
        listId: String,
        productId: String
    )

    suspend fun setQuantity(
        listId: String,
        productId: String,
        quantity: Int
    )

    suspend fun setAllChecked(
        listId: String,
        checked: Boolean
    )

    suspend fun clearChecked(listId: String)

    fun observeProgress(): Flow<Map<String, ListProgress>>

    suspend fun deleteById(id: String)

    suspend fun rename(
        id: String,
        newName: String
    )

    suspend fun incQuantity(
        listId: String,
        productId: String
    )

    suspend fun decQuantityMin1(
        listId: String,
        productId: String
    )

    suspend fun refreshLists(): Result<Unit>

    suspend fun forceSeed(): Result<Unit>
}

data class ListProgress(
    val checkedCount: Int,
    val totalCount: Int
)