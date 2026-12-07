package com.example.teammaravillaapp.data.local.prefs.user

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.teammaravillaapp.data.local.prefs.datastore.userPrefsDataStore
import com.example.teammaravillaapp.data.session.AccountStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import org.json.JSONArray

/** Historial de listas por cuenta, almacenado en DataStore en orden de visita. */
@Singleton
class RecentListsPrefsStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val accounts: AccountStore
) {

    fun observeIds(): Flow<List<String>> =
        combine(accounts.owner, context.userPrefsDataStore.data) { owner, prefs ->
                val raw = prefs[stringPreferencesKey("KEY_RECENT_LIST_IDS_" + owner)].orEmpty()
                parseJsonArray(raw)
            }
            .distinctUntilChanged()

    suspend fun push(listId: String, max: Int = 20) {
        val owner = accounts.current() ?: return
        context.userPrefsDataStore.edit { prefs ->
            val current = parseJsonArray(prefs[stringPreferencesKey("KEY_RECENT_LIST_IDS_" + owner)].orEmpty())
                .filter { it != listId }
                .toMutableList()

            current.add(0, listId)
            prefs[stringPreferencesKey("KEY_RECENT_LIST_IDS_" + owner)] = toJsonArray(current.take(max))
        }
    }

    suspend fun remove(listId: String) {
        val owner = accounts.current() ?: return
        context.userPrefsDataStore.edit { prefs ->
            val current = parseJsonArray(prefs[stringPreferencesKey("KEY_RECENT_LIST_IDS_" + owner)].orEmpty())
                .filter { it != listId }
            prefs[stringPreferencesKey("KEY_RECENT_LIST_IDS_" + owner)] = toJsonArray(current)
        }
    }

    suspend fun clear() {
        val owner = accounts.current() ?: return
        context.userPrefsDataStore.edit { prefs ->
            prefs[stringPreferencesKey("KEY_RECENT_LIST_IDS_" + owner)] = "[]"
        }
    }

    private fun parseJsonArray(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) add(arr.getString(i))
            }.filter { it.isNotBlank() }
        }.getOrElse { emptyList() }
    }

    private fun toJsonArray(list: List<String>): String =
        JSONArray(list).toString()
}