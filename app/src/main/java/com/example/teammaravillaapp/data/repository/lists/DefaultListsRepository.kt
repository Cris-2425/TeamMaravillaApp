package com.example.teammaravillaapp.data.repository.lists

import com.example.teammaravillaapp.data.local.repository.lists.RoomListsRepository
import com.example.teammaravillaapp.data.session.AccountStore
import com.example.teammaravillaapp.data.sync.SyncEngine
import com.example.teammaravillaapp.data.sync.SyncResult
import com.example.teammaravillaapp.model.UserList
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultListsRepository @Inject constructor(
    private val local: RoomListsRepository,
    private val accounts: AccountStore,
    private val sync: SyncEngine
) : ListsRepository {
    override suspend fun addProductIds(id: String, productIds: List<String>) = local.addProductIds(id, productIds)
    override fun observeLists() = local.observeLists()
    override suspend fun seedIfEmpty() = Unit
    override suspend fun add(list: UserList) = local.add(list)
    override suspend fun get(id: String) = local.get(id)
    override suspend fun updateProductIds(id: String, newProductIds: List<String>) = local.updateProductIds(id, newProductIds)
    override fun observeItems(listId: String) = local.observeItems(listId)
    override suspend fun getItem(listId: String, productId: String) = local.getItem(listId, productId)
    override suspend fun addItem(listId: String, productId: String) = local.addItem(listId, productId)
    override suspend fun removeItem(listId: String, productId: String) = local.removeItem(listId, productId)
    override suspend fun toggleChecked(listId: String, productId: String) = local.toggleChecked(listId, productId)
    override suspend fun setQuantity(listId: String, productId: String, quantity: Int) = local.setQuantity(listId, productId, quantity)
    override suspend fun setAllChecked(listId: String, checked: Boolean) = local.setAllChecked(listId, checked)
    override suspend fun clearChecked(listId: String) = local.clearChecked(listId)
    override fun observeProgress() = local.observeProgress()
    override suspend fun deleteById(id: String) = local.deleteById(id)
    override suspend fun rename(id: String, newName: String) = local.rename(id, newName)
    override suspend fun incQuantity(listId: String, productId: String) = local.incQuantity(listId, productId)
    override suspend fun decQuantityMin1(listId: String, productId: String) = local.decQuantityMin1(listId, productId)
    override suspend fun refreshLists(): Result<Unit> {
        val owner = accounts.current() ?: return Result.failure(IllegalStateException("Inicia sesión"))
        return when (sync.synchronize(owner)) {
            SyncResult.DONE -> Result.success(Unit)
            else -> Result.failure(IllegalStateException("Cambios guardados localmente; sincronización pendiente"))
        }
    }
    override suspend fun forceSeed(): Result<Unit> = Result.success(Unit)
}
