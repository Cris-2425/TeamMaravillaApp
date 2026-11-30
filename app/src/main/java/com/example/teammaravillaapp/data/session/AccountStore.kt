package com.example.teammaravillaapp.data.session

import androidx.room.withTransaction
import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.example.teammaravillaapp.data.local.entity.ActiveAccountEntity
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountStore @Inject constructor(private val db: AppDatabase) {
    val owner = db.accountDao().observe().distinctUntilChanged()
    suspend fun current(): String? = db.accountDao().current()
    suspend fun activate(userId: String?) = db.withTransaction {
        db.accountDao().set(ActiveAccountEntity(userId = userId))
    }
    suspend fun hasLegacyData(): Boolean = db.accountDao().legacyLists() > 0 || db.accountDao().legacyFavorites() > 0
}
