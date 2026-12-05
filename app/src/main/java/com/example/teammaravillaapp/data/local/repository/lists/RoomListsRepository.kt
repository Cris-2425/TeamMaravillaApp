package com.example.teammaravillaapp.data.local.repository.lists

import androidx.room.withTransaction
import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.example.teammaravillaapp.data.local.entity.*
import com.example.teammaravillaapp.data.local.mapper.toDomain
import com.example.teammaravillaapp.data.repository.lists.ListProgress
import com.example.teammaravillaapp.data.sync.LocalChanges
import com.example.teammaravillaapp.model.UserList
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.map

@Singleton
class RoomListsRepository @Inject constructor(private val db: AppDatabase) {
    private val dao get() = db.listsDao()
    private suspend fun <T> owned(block: suspend (String) -> T): T = db.withTransaction {
        val owner = requireNotNull(db.accountDao().current()) { "Inicia sesión para usar listas" }
        block(owner)
    }
    fun observeLists() = dao.observeAll().map { rows -> rows.map { it.toDomain() } }
    fun observeItems(listId: String) = dao.observeItems(listId)
    suspend fun get(id: String) = dao.getById(id)?.toDomain()
    suspend fun getItem(listId: String, productId: String) = dao.getItem(listId, productId)
    suspend fun seedIfEmpty() = Unit
    suspend fun add(list: UserList): String = owned { owner ->
        require(list.name.isNotBlank() && list.name.trim().length <= 120) { "Nombre: entre 1 y 120 caracteres" }
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        dao.upsert(ListEntity(id, list.name, list.background.name, now, owner))
        dao.replaceItemsPreserveMeta(id, list.productIds, now)
        LocalChanges.list(db, owner, id)
        id
    }
    private suspend fun change(id: String, block: suspend () -> Unit) = owned { owner ->
        if (dao.getById(id) != null) {
            block()
            dao.getById(id)?.let { dao.upsert(it.list.copy(updatedAt = System.currentTimeMillis())) }
            LocalChanges.list(db, owner, id)
        }
    }
    suspend fun addProductIds(id: String, productIds: List<String>): Boolean = owned { owner ->
        val row = dao.getById(id) ?: return@owned false
        val existing = dao.getItems(id)
        val missing = productIds.distinct().filter { candidate -> existing.none { it.productId == candidate } }
        if (missing.isNotEmpty()) {
            val now = System.currentTimeMillis()
            val lastPosition = existing.maxOfOrNull { it.position } ?: -1
            check(lastPosition.toLong() + missing.size <= Int.MAX_VALUE)
            missing.forEachIndexed { index, productId ->
                dao.upsertItem(ListItemEntity(id, productId, now, lastPosition + index + 1))
            }
            dao.upsert(row.list.copy(updatedAt = now))
            LocalChanges.list(db, owner, id)
        }
        true
    }
    suspend fun updateProductIds(id: String, productIds: List<String>) = change(id) {
        dao.replaceItemsPreserveMeta(id, productIds, System.currentTimeMillis())
    }
    suspend fun deleteById(id: String) = change(id) { dao.deleteListCascade(id) }
    suspend fun rename(id: String, name: String) = change(id) {
        require(name.isNotBlank() && name.trim().length <= 120) { "Nombre: entre 1 y 120 caracteres" }
        dao.getById(id)?.let { dao.upsert(it.list.copy(name = name.trim())) }
    }
    suspend fun addItem(listId: String, productId: String) = change(listId) {
        val existing = dao.getItems(listId)
        if (existing.none { it.productId == productId }) {
            dao.upsertItem(ListItemEntity(listId, productId, System.currentTimeMillis(),
                (existing.maxOfOrNull { it.position } ?: -1) + 1))
        }
    }
    suspend fun removeItem(listId: String, productId: String) = change(listId) { dao.deleteItem(listId, productId) }
    suspend fun toggleChecked(listId: String, productId: String) = change(listId) { dao.toggleChecked(listId, productId) }
    suspend fun setQuantity(listId: String, productId: String, quantity: Int) = change(listId) { dao.setQuantity(listId, productId, quantity.coerceAtLeast(1)) }
    suspend fun setAllChecked(listId: String, checked: Boolean) = change(listId) { dao.setAllChecked(listId, checked) }
    suspend fun clearChecked(listId: String) = change(listId) { dao.deleteChecked(listId) }
    suspend fun incQuantity(listId: String, productId: String) = change(listId) { dao.incQuantity(listId, productId) }
    suspend fun decQuantityMin1(listId: String, productId: String) = change(listId) { dao.decQuantityMin1(listId, productId) }
    fun observeProgress() = dao.observeProgress().map { rows -> rows.associate { it.listId to ListProgress(it.checkedCount, it.totalCount) } }
}
