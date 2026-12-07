package com.example.teammaravillaapp.data.sync

import androidx.room.withTransaction
import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.example.teammaravillaapp.data.local.entity.FavoriteRecipeEntity
import com.example.teammaravillaapp.data.local.entity.ListEntity
import com.example.teammaravillaapp.data.local.entity.ListItemEntity
import com.example.teammaravillaapp.data.session.SessionLease
import com.example.teammaravillaapp.data.session.SyncSession
import com.google.gson.Gson
import java.io.IOException
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

enum class SyncResult { IDLE, RUNNING, DONE, RETRY, AUTH_REQUIRED, BLOCKED, DEFERRED }
class StaleSync : IOException("Sesión de sincronización sustituida")

@Singleton
class SyncEngine @Inject constructor(private val db: AppDatabase,
    private val api: ShoppingSyncApi, private val sessions: SyncSession,
    private val favorites: FavoriteSyncApi) {
    private val mutex = Mutex()
    private val _status = MutableStateFlow(SyncResult.IDLE)
    val status = _status.asStateFlow()
    private val dao get() = db.syncDao()

    suspend fun synchronize(owner: String): SyncResult = mutex.withLock {
        sessions.awaitSession()
        val lease = sessions.capture(owner) ?: return@withLock SyncResult.AUTH_REQUIRED
        _status.value = SyncResult.RUNNING
        try {
            val result = try { run(lease) }
            catch (e: CancellationException) { throw e }
            catch (_: StaleSync) { SyncResult.AUTH_REQUIRED }
            catch (e: HttpException) {
                if (e.code() == 401) { sessions.reject(lease); SyncResult.AUTH_REQUIRED }
                else if (temporary(e.code())) SyncResult.RETRY else SyncResult.BLOCKED
            }
            catch (_: IOException) { if (sessions.accepts(lease)) SyncResult.RETRY else SyncResult.AUTH_REQUIRED }
            catch (_: IllegalArgumentException) { SyncResult.BLOCKED }
            _status.value = if (sessions.accepts(lease)) result else SyncResult.IDLE
            result
        } finally {
            // El mutex impide que otra ejecución publique su estado antes de liberar el bloqueo.
            if (_status.value == SyncResult.RUNNING) _status.value = SyncResult.IDLE
        }
    }

    private suspend fun run(lease: SessionLease): SyncResult {
        active(lease)
        for (op in dao.pending(lease.ownerId)) {
            active(lease)
            if (op.error != null) continue
            try {
                when (op.kind) {
                    "LIST" -> pushList(lease, op)
                    "FAVORITE" -> pushFavorite(lease, op)
                    else -> throw IllegalArgumentException("Tipo de operación no reconocido")
                }
                db.withTransaction {
                    active(lease)
                    // La edición durante HTTP obtiene otro sequence y no se elimina aquí.
                    dao.acknowledge(lease.ownerId, op.sequence)
                }
            } catch (e: HttpException) {
                if (e.code() == 401 || temporary(e.code())) throw e
                db.withTransaction { active(lease); dao.block(lease.ownerId, op.sequence, "HTTP_${e.code()}") }
            } catch (e: IllegalArgumentException) {
                db.withTransaction { active(lease); dao.block(lease.ownerId, op.sequence, "INVALID_LOCAL_DATA") }
            }
        }
        pullLists(lease)
        pullFavorites(lease)
        active(lease)
        return when {
            dao.pending(lease.ownerId).any { it.error != null } -> SyncResult.BLOCKED
            dao.pending(lease.ownerId).isNotEmpty() -> SyncResult.DEFERRED
            else -> SyncResult.DONE
        }
    }
    private suspend fun pushFavorite(lease: SessionLease, op: PendingChange) {
        val id = op.resourceId.toInt()
        require(id > 0)
        if (op.deleted) {
            try { remote(lease) { favorites.delete(lease, id) } }
            catch (e: HttpException) { if (e.code() != 404) throw e }
        } else remote(lease) { favorites.put(lease, id) }
    }
    private suspend fun pullFavorites(lease: SessionLease) {
        active(lease)
        if (dao.pending(lease.ownerId).any { it.kind == "FAVORITE" }) return
        val revision = dao.revision(lease.ownerId) ?: 0
        val ids = remote(lease) { favorites.all(lease).recipeIds }
        require(ids.all { it > 0 } && ids.distinct().size == ids.size)
        db.withTransaction {
            active(lease)
            if ((dao.revision(lease.ownerId) ?: 0) != revision || dao.pending(lease.ownerId).any { it.kind == "FAVORITE" }) return@withTransaction
            dao.clearFavorites(lease.ownerId)
            dao.saveFavorites(ids.map { FavoriteRecipeEntity(it, lease.ownerId) })
        }
    }
    private suspend fun pushList(lease: SessionLease, op: PendingChange) {
        require(UUID.fromString(op.resourceId).toString() == op.resourceId)
        if (op.deleted) {
            try { remote(lease) { api.delete(lease, op.resourceId) } }
            catch (e: HttpException) { if (e.code() != 404) throw e }
            return
        }
        val draft = if (op.payload != null) Gson().fromJson(op.payload, ListDraft::class.java)
            else db.withTransaction {
                active(lease)
                val row = requireNotNull(dao.list(lease.ownerId, op.resourceId))
                ListDraft(row.name, row.background, dao.items(lease.ownerId, op.resourceId).map {
                    ItemDraft(it.productId, it.quantity, it.checked, it.position)
                })
            }
        require(draft.name.isNotBlank() && draft.name.trim().length <= 120)
        require(draft.items.all { it.quantity >= 1 } && draft.items.map { it.productId }.distinct().size == draft.items.size)
        val found = try { remote(lease) { api.get(lease, op.resourceId) } }
            catch (e: HttpException) { if (e.code() != 404) throw e else null }
        if (found == null) {
            try { remote(lease) { api.create(lease, CreateListBody(op.resourceId, draft.name, draft.background)) } }
            catch (e: HttpException) {
                if (e.code() !in setOf(409, 404)) throw e
                // Respuesta de creación perdida o carrera: comprobar propiedad antes de continuar.
                remote(lease) { api.get(lease, op.resourceId) }
            }
        }
        remote(lease) { api.update(lease, op.resourceId, UpdateListBody(draft.name, draft.background)) }
        val server = remote(lease) { api.get(lease, op.resourceId) }
        val desired = draft.items.map { it.productId }.toSet()
        for (item in server.items.filter { it.productId !in desired }) {
            remote(lease) { api.deleteItem(lease, op.resourceId, item.productId) }
        }
        // Estados absolutos; repetir una respuesta perdida nunca vuelve a incrementar.
        for (item in draft.items.sortedBy { it.position }) {
            remote(lease) { api.putItem(lease, op.resourceId, item.productId, PutItemBody(item.quantity, item.checked)) }
        }
    }
    private suspend fun pullLists(lease: SessionLease) {
        active(lease)
        if (dao.pending(lease.ownerId).any { it.kind == "LIST" }) return
        val revision = dao.revision(lease.ownerId) ?: 0
        val remote = remote(lease) { api.all(lease) }
        require(remote.map { it.id }.distinct().size == remote.size)
        remote.forEach { require(UUID.fromString(it.id).toString() == it.id && it.name.isNotBlank()); Instant.parse(it.createdAt); Instant.parse(it.updatedAt) }
        db.withTransaction {
            active(lease)
            if ((dao.revision(lease.ownerId) ?: 0) != revision || dao.pending(lease.ownerId).any { it.kind == "LIST" }) return@withTransaction
            val local = dao.lists(lease.ownerId).associateBy { it.id }
            local.keys.filter { id -> remote.none { it.id == id } }.forEach { id ->
                dao.clearItems(lease.ownerId, id); dao.removeList(lease.ownerId, id)
            }
            remote.forEach { row ->
                // Nunca sobrescribir una lista heredada sin dueño ni una de otra cuenta.
                require(dao.exists(row.id) == 0 || dao.ownerOf(row.id) == lease.ownerId)
                val old = local[row.id]
                dao.saveList(ListEntity(row.id, row.name, row.background,
                    old?.createdAt ?: Instant.parse(row.createdAt).toEpochMilli(), lease.ownerId,
                    Instant.parse(row.updatedAt).toEpochMilli()))
                require(row.items.all { it.quantity >= 1 && it.productId.isNotBlank() })
                require(row.items.map { it.productId }.distinct().size == row.items.size)
                val previous = dao.items(lease.ownerId, row.id).associateBy { it.productId }
                // Mantener orden/fecha locales conocidos; importar los del servidor para items nuevos.
                val byId = row.items.associateBy { it.productId }
                val order = previous.values.sortedBy { it.position }.map { it.productId }.filter { it in byId } +
                    row.items.sortedBy { it.position }.map { it.productId }.filter { it !in previous }
                val items = order.mapIndexed { index, id ->
                    val item = byId.getValue(id)
                    ListItemEntity(row.id, id, previous[id]?.addedAt ?: Instant.parse(item.addedAt).toEpochMilli(),
                        index, item.checked, item.quantity)
                }
                dao.clearItems(lease.ownerId, row.id)
                dao.saveItems(items)
            }
        }
    }
    private suspend fun active(lease: SessionLease) {
        if (!sessions.accepts(lease) || db.accountDao().current() != lease.ownerId) throw StaleSync()
    }
    private suspend fun <T> remote(lease: SessionLease, block: suspend () -> T): T {
        active(lease)
        val result = block()
        active(lease)
        return result
    }
    companion object { fun temporary(code: Int) = code == 408 || code == 429 || code in 500..599 }
}
