package com.example.teammaravillaapp.data.local.prefs.user

import android.content.Context
import android.net.Uri
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.teammaravillaapp.data.local.db.AppDatabase
import com.example.teammaravillaapp.data.local.prefs.datastore.userPrefsDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/** Referencias locales de los tiques asociados a cada lista. */
@Singleton
class ReceiptsPrefs @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val db: AppDatabase
) {

    private fun keyFor(owner: String, listId: String) = stringPreferencesKey("receipt_uri_${owner}_$listId")

    suspend fun saveReceiptUri(listId: String, uri: Uri, owner: String) {
        check(db.accountDao().current() == owner && db.syncDao().list(owner, listId) != null)
        context.userPrefsDataStore.edit { prefs ->
            prefs[keyFor(owner, listId)] = uri.toString()
        }
    }

    suspend fun clearReceiptUri(listId: String, owner: String) {
        check(db.accountDao().current() == owner)
        context.userPrefsDataStore.edit { prefs ->
            check(db.accountDao().current() == owner)
            prefs.remove(keyFor(owner, listId))
        }
    }
}
