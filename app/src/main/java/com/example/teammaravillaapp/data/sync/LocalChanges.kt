package com.example.teammaravillaapp.data.sync

import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.google.gson.Gson

object LocalChanges {
    suspend fun list(db: AppDatabase, owner: String, id: String) {
        val dao = db.syncDao()
        val list = dao.list(owner, id)
        val draft = list?.let { ListDraft(it.name, it.background, dao.items(owner, id).map { item ->
            ItemDraft(item.productId, item.quantity, item.checked, item.position)
        }) }
        dao.enqueue(PendingChange(ownerId=owner, kind="LIST", resourceId=id,
            deleted=list == null, payload=draft?.let { Gson().toJson(it) }))
        changed(db, owner)
    }
    suspend fun favorite(db: AppDatabase, owner: String, id: Int, present: Boolean) {
        db.syncDao().enqueue(PendingChange(ownerId=owner, kind="FAVORITE", resourceId=id.toString(), deleted=!present))
        changed(db, owner)
    }
    private suspend fun changed(db: AppDatabase, owner: String) {
        db.syncDao().clock(SyncClock(owner))
        db.syncDao().tick(owner)
    }
}
