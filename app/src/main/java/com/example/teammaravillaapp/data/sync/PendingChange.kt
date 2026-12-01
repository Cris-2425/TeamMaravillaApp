package com.example.teammaravillaapp.data.sync

import androidx.room.*

@Entity(tableName = "pending_changes", indices = [Index(value = ["ownerId", "kind", "resourceId"], unique = true)])
data class PendingChange(@PrimaryKey(autoGenerate = true) val sequence: Long = 0,
    val ownerId: String, val kind: String, val resourceId: String,
    val deleted: Boolean, val payload: String? = null, val error: String? = null)

@Entity(tableName = "sync_clock")
data class SyncClock(@PrimaryKey val ownerId: String, val revision: Long = 0)

data class ListDraft(val name: String, val background: String, val items: List<ItemDraft>)
data class ItemDraft(val productId: String, val quantity: Int, val checked: Boolean, val position: Int)
