package com.example.teammaravillaapp.sync

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.teammaravillaapp.data.local.db.*
import com.example.teammaravillaapp.data.local.repository.lists.RoomListsRepository
import com.example.teammaravillaapp.data.local.repository.favorites.RoomFavoritesRepository
import com.example.teammaravillaapp.data.session.*
import com.example.teammaravillaapp.data.sync.*
import com.example.teammaravillaapp.model.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.launch
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class OfflineSyncTests {
    private val context: Context=ApplicationProvider.getApplicationContext()
    private val a="11111111-1111-4111-8111-111111111111"
    private val b="22222222-2222-4222-8222-222222222222"
    private class Session(owner: String) : SyncSession {
        var lease: SessionLease?=SessionLease(owner,"synthetic",1)
        override fun capture(owner: String)=lease?.takeIf { it.ownerId==owner }
        override fun accepts(lease: SessionLease)=this.lease==lease
        override suspend fun reject(lease: SessionLease) { if (accepts(lease)) this.lease=null }
    }
    private fun http(code: Int)=HttpException(Response.error<Unit>(code,"{}".toResponseBody()))
    private inner class Server {
        val rows=mutableMapOf<Pair<String,String>,ShoppingListDto>()
        val stars=mutableMapOf<String,MutableSet<Int>>()
        var offline=false
        var loseCreate=false
        var losePut=false
        var conflictOnce=false
        var badProduct=false
        var creates=0
        var before: (suspend (String)->Unit)?=null
        private val date="2026-01-01T00:00:00Z"
        suspend fun check(action: String) { if(offline) throw IOException("offline"); before?.invoke(action) }
        val lists=object: ShoppingSyncApi {
            override suspend fun all(lease:SessionLease):List<ShoppingListDto> { check("all");return rows.filterKeys {it.first==lease.ownerId}.values.toList() }
            override suspend fun get(lease:SessionLease,id:String):ShoppingListDto { check("get");return rows[lease.ownerId to id]?:throw http(404) }
            override suspend fun create(lease:SessionLease,body:CreateListBody):ShoppingListDto {
                check("create"); creates++
                val key=lease.ownerId to body.id
                if(rows.containsKey(key)) throw http(409)
                val row=ShoppingListDto(body.id,body.name,body.background,emptyList(),date,date);rows[key]=row
                if(loseCreate) {loseCreate=false;throw IOException("response lost")}
                if(conflictOnce) {conflictOnce=false;throw http(409)}
                return row
            }
            override suspend fun update(lease:SessionLease,id:String,body:UpdateListBody):ShoppingListDto {
                check("update"); val key=lease.ownerId to id
                return (rows[key]?:throw http(404)).copy(name=body.name,background=body.background).also {rows[key]=it}
            }
            override suspend fun delete(lease:SessionLease,id:String) {check("delete");rows.remove(lease.ownerId to id)?:throw http(404)}
            override suspend fun putItem(lease:SessionLease,id:String,productId:String,body:PutItemBody):ShoppingItemDto {
                check("putItem");if(badProduct) throw http(404)
                val key=lease.ownerId to id;val row=rows[key]?:throw http(404)
                val previous=row.items.find {it.productId==productId}
                val item=ShoppingItemDto(productId,body.quantity,body.checked,previous?.position?:row.items.size,date)
                rows[key]=row.copy(items=row.items.filter {it.productId!=productId}+item)
                if(losePut) {losePut=false;throw IOException("response lost")}
                return item
            }
            override suspend fun deleteItem(lease:SessionLease,id:String,productId:String) {
                check("deleteItem");val key=lease.ownerId to id;val row=rows[key]?:throw http(404)
                rows[key]=row.copy(items=row.items.filter {it.productId!=productId})
            }
        }
        val favorites=object:FavoriteSyncApi {
            override suspend fun all(lease:SessionLease):FavoriteIdsDto { check("favorites");return FavoriteIdsDto(stars[lease.ownerId]?.toList()?:emptyList()) }
            override suspend fun put(lease:SessionLease,id:Int) {check("favoritePut");stars.getOrPut(lease.ownerId){mutableSetOf()}.add(id)}
            override suspend fun delete(lease:SessionLease,id:Int) {check("favoriteDelete");stars[lease.ownerId]?.remove(id);Unit}
        }
    }
    private inner class Fixture(val db:AppDatabase, val server: Server = Server()) {
        val session=Session(a);val accounts=AccountStore(db)
        val lists=RoomListsRepository(db);val favorites=RoomFavoritesRepository(db)
        val engine=SyncEngine(db,server.lists,session,server.favorites)
        suspend fun create()=lists.add(UserList(name="Compra",background=ListBackground.FONDO1,productIds=emptyList()))
        suspend fun sync()=engine.synchronize(a)
    }
    private fun test(block:suspend Fixture.()->Unit)=runBlocking {
        val db=Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).build()
        try {val f=Fixture(db);f.accounts.activate(a);f.block()} finally {db.close()}
    }
    @Test fun onlineCreateRenameAndDeleteKeepStableUuid()=test {
        val id=create();assertEquals(SyncResult.DONE,sync());assertTrue(server.rows.containsKey(a to id))
        lists.rename(id,"Otra");sync();assertEquals("Otra",server.rows[a to id]!!.name)
        lists.deleteById(id);sync();assertTrue(server.rows.isEmpty());assertTrue(db.syncDao().pending(a).isEmpty())
    }
    @Test fun offlineChangesPersistThenSendAbsoluteItemStates()=test {
        server.offline=true;val id=create();lists.addItem(id,"leche");lists.incQuantity(id,"leche");lists.toggleChecked(id,"leche")
        assertEquals(SyncResult.RETRY,sync());assertEquals(1,db.syncDao().pending(a).size)
        server.offline=false;assertEquals(SyncResult.DONE,sync())
        val item=server.rows[a to id]!!.items.single();assertEquals(2,item.quantity);assertTrue(item.checked)
        assertEquals(1,db.statsDao().countCheckedItems())
    }
    @Test fun lostCreationResponseAndConflictDoNotDuplicateLists()=test {
        val id=create();server.loseCreate=true;assertEquals(SyncResult.RETRY,sync())
        sync();assertEquals(1,server.rows.size);assertEquals(1,server.creates)
        val other=create();server.conflictOnce=true;sync();assertTrue(server.rows.containsKey(a to other));assertTrue(server.rows.containsKey(a to id))
    }
    @Test fun lostItemResponseDoesNotIncrementAgain()=test {
        val id=create();lists.addItem(id,"leche");lists.setQuantity(id,"leche",7);server.losePut=true
        assertEquals(SyncResult.RETRY,sync());sync();assertEquals(7,server.rows[a to id]!!.items.single().quantity)
    }
    @Test fun offlineItemAndListDeletesRemainTombstonesUntilConfirmed()=test {
        val id=create();lists.addItem(id,"leche");sync();server.offline=true
        lists.removeItem(id,"leche");assertEquals(SyncResult.RETRY,sync());server.offline=false;sync();assertTrue(server.rows[a to id]!!.items.isEmpty())
        server.offline=true;lists.deleteById(id);assertTrue(db.syncDao().pending(a).single().deleted)
        assertEquals(SyncResult.RETRY,sync());server.offline=false;sync();assertTrue(server.rows.isEmpty())
    }
    @Test fun createThenDeleteOfflineDoesNotLeaveDependentItems()=test {
        val id=create();lists.addItem(id,"leche");lists.deleteById(id)
        sync();assertTrue(server.rows.isEmpty());assertTrue(db.syncDao().pending(a).isEmpty());assertEquals(0,db.statsDao().countItems())
    }
    @Test fun favoriteRemovalDoesNotReappearFromRemoteUnion()=test {
        favorites.toggle(1);sync();server.offline=true;favorites.toggle(1)
        assertEquals(SyncResult.RETRY,sync());assertTrue(favorites.observeIds().first().isEmpty())
        server.offline=false;sync();assertTrue(server.stars[a]!!.isEmpty());assertTrue(favorites.observeIds().first().isEmpty())
    }
    @Test fun expiredSessionRetainsQueueAndSameAccountCanResume()=test {
        create();session.lease=null;assertEquals(SyncResult.AUTH_REQUIRED,sync());assertEquals(1,db.syncDao().pending(a).size)
        session.lease=SessionLease(a,"renewed-by-login",2);assertEquals(SyncResult.DONE,sync())
    }
    @Test fun accountChangeDuringHttpKeepsOldQueueAndNeverWritesNewAccount()=test {
        val id=create();server.before={ action->if(action=="update") {accounts.activate(b);session.lease=SessionLease(b,"B",2)} }
        assertEquals(SyncResult.AUTH_REQUIRED,sync());assertEquals(1,db.syncDao().pending(a).size)
        assertNull(lists.get(id));assertTrue(db.syncDao().pending(b).isEmpty());assertFalse(server.rows.keys.any {it.first==b})
    }
    @Test fun lateDownloadCannotEraseEditsMadeDuringRequest()=test {
        val id=create();sync();server.before={ action->if(action=="all") {server.before=null;lists.rename(id,"Edición durante descarga")} }
        sync();assertEquals("Edición durante descarga",lists.get(id)!!.name);assertEquals(1,db.syncDao().pending(a).size)
        sync();assertEquals("Edición durante descarga",server.rows[a to id]!!.name)
    }
    @Test fun replacingOperationWhileUploadingPreservesNewRevision()=test {
        val id=create();server.before={ action->if(action=="update") {server.before=null;lists.rename(id,"Nueva revisión")} }
        sync();assertEquals(1,db.syncDao().pending(a).size);sync();assertEquals("Nueva revisión",server.rows[a to id]!!.name)
    }
    @Test fun permanentErrorBlocksUntilDataIsCorrected()=test {
        val id=create();lists.addItem(id,"missing");server.badProduct=true
        assertEquals(SyncResult.BLOCKED,sync());assertEquals("HTTP_404",db.syncDao().pending(a).single().error)
        server.badProduct=false;lists.removeItem(id,"missing");assertEquals(SyncResult.DONE,sync())
    }
    @Test fun markAllClearCheckedAndReplaceSetAreCapturedAtomically()=test {
        val id=create();lists.updateProductIds(id,listOf("leche","pan"));lists.setAllChecked(id,true);sync()
        assertTrue(server.rows[a to id]!!.items.all {it.checked})
        lists.clearChecked(id);sync();assertTrue(server.rows[a to id]!!.items.isEmpty())
        lists.updateProductIds(id,listOf("pan"));lists.decQuantityMin1(id,"pan");sync();assertEquals(1,server.rows[a to id]!!.items.single().quantity)
    }
    @Test fun twoAccountsSynchronizeOnlyTheirOwnQueue()=test {
        val idA=create();favorites.toggle(1)
        accounts.activate(b);session.lease=SessionLease(b,"B",2)
        val idB=create();favorites.toggle(2)
        assertEquals(SyncResult.DONE,engine.synchronize(b))
        assertFalse(server.rows.containsKey(a to idA));assertTrue(server.rows.containsKey(b to idB))
        assertEquals(setOf(2),favorites.observeIds().first());assertEquals(2,db.syncDao().pending(a).size)
        accounts.activate(a);session.lease=SessionLease(a,"A-again",3);sync()
        assertTrue(server.rows.containsKey(a to idA));assertEquals(setOf(1),favorites.observeIds().first())
    }
    @Test fun lateFavoritesResponseCannotReachNewAccount()=test {
        server.stars[a]=mutableSetOf(1)
        server.before={ action->if(action=="favorites") {accounts.activate(b);session.lease=SessionLease(b,"B",2)} }
        assertEquals(SyncResult.AUTH_REQUIRED,sync());assertTrue(favorites.observeIds().first().isEmpty())
        assertTrue(db.syncDao().favorites(b).isEmpty())
    }
    @Test fun migration12QueuesOwnedDataAndLeavesLegacyUnassigned()=runBlocking {
        val name="offline-sync-migration-test.db";context.deleteDatabase(name)
        val file=context.getDatabasePath(name);file.parentFile!!.mkdirs()
        android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(file,null).use { old ->
            old.execSQL("CREATE TABLE active_account (id INTEGER NOT NULL PRIMARY KEY, userId TEXT)")
            old.execSQL("CREATE TABLE products (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, category TEXT NOT NULL, imageUrl TEXT, imageRes INTEGER)")
            old.execSQL("CREATE TABLE user_lists (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, background TEXT NOT NULL, createdAt INTEGER NOT NULL, ownerId TEXT)")
            old.execSQL("CREATE TABLE list_items (listId TEXT NOT NULL, productId TEXT NOT NULL, addedAt INTEGER NOT NULL, position INTEGER NOT NULL, checked INTEGER NOT NULL, quantity INTEGER NOT NULL, PRIMARY KEY(listId,productId))")
            old.execSQL("CREATE TABLE favorite_recipes (recipeId INTEGER NOT NULL, ownerId TEXT NOT NULL, PRIMARY KEY(ownerId,recipeId))")
            old.execSQL("CREATE TABLE recipes (id INTEGER NOT NULL PRIMARY KEY, title TEXT NOT NULL, imageRes INTEGER, instructions TEXT NOT NULL, imageUrl TEXT)")
            old.execSQL("CREATE TABLE recipe_ingredients (recipeId INTEGER NOT NULL, productId TEXT NOT NULL, quantity REAL, unit TEXT, position INTEGER NOT NULL, PRIMARY KEY(recipeId,productId))")
            old.execSQL("CREATE INDEX index_recipe_ingredients_recipeId ON recipe_ingredients(recipeId)")
            old.execSQL("CREATE INDEX index_recipe_ingredients_productId ON recipe_ingredients(productId)")
            old.execSQL("INSERT INTO user_lists VALUES ('owned','Propia','FONDO1',1,?)", arrayOf(a))
            old.execSQL("INSERT INTO user_lists VALUES ('legacy','Antigua','FONDO1',1,NULL)")
            old.execSQL("INSERT INTO favorite_recipes VALUES (1,?)", arrayOf(a))
            old.execSQL("INSERT INTO favorite_recipes VALUES (2,'')")
            old.version=11
        }
        val db=Room.databaseBuilder(context,AppDatabase::class.java,name).addMigrations(RoomMigrations.MIGRATION_11_12).build()
        try {
            assertEquals(2,db.syncDao().pending(a).size)
            assertTrue(db.syncDao().pending("").isEmpty())
            assertEquals(1,db.accountDao().legacyLists());assertEquals(1,db.accountDao().legacyFavorites())
        } finally {db.close();context.deleteDatabase(name)}
    }
    @Test fun unauthorizedSuspendsWithoutDroppingPendingData()=test {
        create();server.before={throw http(401)}
        assertEquals(SyncResult.AUTH_REQUIRED,sync());assertNull(session.lease);assertEquals(1,db.syncDao().pending(a).size)
        server.before=null;session.lease=SessionLease(a,"reauthenticated",2)
        assertEquals(SyncResult.DONE,sync())
    }
    @Test fun validationErrorIsNotRetriedUntilExplicitlyEnabled()=test {
        create();var attempts=0
        server.before={action->if(action=="update") {attempts++;throw http(400)} }
        assertEquals(SyncResult.BLOCKED,sync());assertEquals(SyncResult.BLOCKED,sync());assertEquals(1,attempts)
        server.before=null;db.syncDao().retry(a);assertEquals(SyncResult.DONE,sync())
    }
    @Test fun pendingSurvivesDatabaseCloseAndReopen()=runBlocking {
        val name="offline-sync-reopen-test.db";context.deleteDatabase(name)
        var db=Room.databaseBuilder(context,AppDatabase::class.java,name).build()
        try {
            AccountStore(db).activate(a);val id=RoomListsRepository(db).add(UserList(name="Persistente",background=ListBackground.FONDO1,productIds=emptyList()))
            db.close();db=Room.databaseBuilder(context,AppDatabase::class.java,name).build()
            assertEquals(id,db.syncDao().pending(a).single().resourceId)
            val f=Fixture(db);assertEquals(SyncResult.DONE,f.sync());assertTrue(f.server.rows.containsKey(a to id))
        } finally {db.close();context.deleteDatabase(name)}
    }

    @Test fun cancellingSyncResetsStatusAndKeepsPendingOperation() = test {
        create()
        val entered = CompletableDeferred<Unit>()
        server.before = { entered.complete(Unit); awaitCancellation() }
        val job = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.currentCoroutineContext()).launch { sync() }
        entered.await()
        assertEquals(SyncResult.RUNNING, engine.status.value)
        job.cancelAndJoin()
        assertEquals(SyncResult.IDLE, engine.status.value)
        assertTrue(db.syncDao().pending(a).isNotEmpty())
        server.before = null
        assertEquals(SyncResult.DONE, sync())
    }

    @Test fun cancellationOfOldAccountCannotOverwriteLaterExecutionState() = test {
        create()
        val entered = CompletableDeferred<Unit>()
        server.before = { entered.complete(Unit); awaitCancellation() }
        val job = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.currentCoroutineContext()).launch { sync() }
        entered.await()
        accounts.activate(b); session.lease = SessionLease(b,"new",2)
        job.cancelAndJoin(); server.before = null
        assertEquals(SyncResult.DONE, engine.synchronize(b))
        assertEquals(SyncResult.DONE, engine.status.value)
        assertTrue(db.syncDao().pending(a).isNotEmpty())
    }

    // Characterization, not a guarantee of conflict resolution between installations.
    @Test fun twoInstallationsDemonstrateSnapshotOverwriteLimitation() = test {
        val id = create(); sync()
        val secondDb = Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).build()
        try {
            val second = Fixture(secondDb, server); second.accounts.activate(a); second.sync()
            lists.addItem(id,"pan"); sync()
            second.lists.addItem(id,"leche_entera"); second.sync()
            assertEquals(listOf("leche_entera"),server.rows[a to id]!!.items.map { it.productId })
        } finally { secondDb.close() }
    }

    @Test fun twoInstallationsDemonstrateRecreationAfterRemoteDeletion() = test {
        val id = create(); sync()
        val secondDb = Room.inMemoryDatabaseBuilder(context,AppDatabase::class.java).build()
        try {
            val second = Fixture(secondDb, server); second.accounts.activate(a); second.sync()
            lists.deleteById(id); sync()
            second.lists.rename(id,"Offline edit"); second.sync()
            assertEquals("Offline edit",server.rows[a to id]!!.name)
        } finally { secondDb.close() }
    }
}
